package com.github.valuelock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 
 * A Read-Write-Optimistic extension of {@link ReentrantValueLock}. Most of the
 * concepts, namely thread ownership, reentrance, compliance with {@link Lock}
 * contract, and of course <i>locking by value</i> itself, implemented in
 * {@link ReentrantValueLock}, are implemented in this class in a similar
 * fashion. By other hand, this class mimics to some extent a behavior of
 * {@link java.util.concurrent.locks.StampedLock StampedLock}, where such
 * behavior is applicable to <i>locking by value</i> concept. Similarly, this
 * class suffers from the same deficiencies as {@link ReentrantValueLock},
 * namely duplication of
 * {@link Condition}/{@link java.util.concurrent.locks.AbstractQueuedSynchronizer
 * AbstractQueuedSynchronizer} wait set in class' internal structures and a
 * dependency on the performance of {@link Map} implementation.
 * 
 * <p/>
 * Unlike its prototype {@link java.util.concurrent.locks.StampedLock
 * StampedLock}, this class provides full set of transitions (upgrading and
 * downgrading) between the all three types of locks: Read, Write and
 * Optimistic, while downgrading also wakes up threads in the correspondent wait
 * set, so that they might try to acquire the lock.
 * 
 * </p>
 * To acquire a lock on certain value, a user should call one of three methods,
 * {@link #writeLock}, {@link #readLock}, or {@link #optimisticLock}, receive
 * one of the implementations of {@link Lock} interface, and then call one of
 * its lock methods.
 * 
 * </p>
 * The simple extensions of {@link Lock} interface, correspondent to the three
 * types of locks: {@link WriteValueLock}, {@link ReadValueLock}, and
 * {@link OptimisticValueLock}, provide the upgrading/downgrading capabilities,
 * while {@link OptimisticValueLock} also provides, as expected, the validation.
 * 
 * <p/>
 * As in the case of {@link ReentrantValueLock}, distinct Java objects could be
 * returned by {@link #writeLock}, {@link #readLock}, or {@link #optimisticLock}
 * methods per single value, that should not discourage the user: as in the case
 * of {@link ReentrantValueLock}, the locking happens per value-per thread, not
 * per {@link Lock} instance.
 * 
 * <p/>
 * <strong>Implementation details.</strong>
 * <p/>
 * In contrary to {@link ReentrantValueLock}, which does not have to store more
 * than one thread per value, this class, due to the logic of Read and
 * Optimistic locks, has to accommodate a concept of joint ownership, when
 * multiple threads are associated with a single value: multiple threads might
 * own a Read lock on a value, a thread might acquire a Write lock while one or
 * more other threads acquired Optimistic locks on the same value. This
 * requirement forces {@link LockState} structure to keep a set of
 * {@link ThreadState}s, one per thread with correspondent acquisition counters.
 * In any other respect the implementation is very similar to the one of
 * {@link ReentrantValueLock} and uses the same concepts, in particular,
 * awaiting on one of the {@link Condition#await} methods.
 * 
 * @see ReentrantValueLock
 * @see Lock
 * @see java.util.concurrent.locks.StampedLock StampedLock
 * @see Condition
 *
 * @param <T> type of value
 */
public class ReentrantReadWriteValueLock<T> implements ReadWriteValueLockFactory<T> {

	/**
	 * Denotes type of locking: Read, Write or Optimistic.
	 */
	public enum LockType {
		READ, WRITE, OPTIMISTIC
	}

	@FunctionalInterface
	private interface LockStateRegistrar {

		/**
		 * Analyzes {@link LockState#threads} of a given {@code state} and determines
		 * whether the lock for a given {@code thread} could be acquired "internally",
		 * manipulating {@link LockState} data, without awaiting on given
		 * {@code state}'s {@link LockState#condition}.
		 * 
		 * <p/>
		 * Internal acquisition is possible in the following cases:
		 * <ul>
		 * <li>the value does not have any "owning" threads;</li>
		 * <li>a given {@code thread} already "owns" a lock, and only the acquisition
		 * count should incremented;</li>
		 * <li>a given {@code thread} attempts to acquire a Read or Optimistic lock
		 * while other owning threads acquired Read or Optimistic locks;</li>
		 * <li>a given {@code thread} attempts to acquire a Write lock while other
		 * owning threads acquired Optimistic locks only.
		 * </ul>
		 * 
		 * <p/>
		 * If it possible to acquire a lock internally, then the method registers a
		 * given {@code thread} in {@link LockState#threads} of a given {@code state},
		 * and returns {@code true}.
		 * 
		 * <p/>
		 * Like in the case of
		 * {@link LockStateAwaiter#acquire(Thread, LockState, LockStateRegistrar)}
		 * during the invocation of this method "global outer lock" is held, therefore
		 * the execution must be fast and there is no requirement for it to be
		 * thread-safe, for that exact reason {@link LockState} and {@link ThreadState}
		 * are not thread-safe.
		 * 
		 * @param thread a thread a lock has to be acquired for
		 * @param state  state of a value to analyze and to lock on
		 * @return {@code true} lock acquired internally, {@link LockStateAwaiter}
		 *         should not attempt actual locking, otherwise {@code false}
		 */
		public boolean acquireInternally(Thread thread, LockState state);

	}

	@FunctionalInterface
	private interface LockStateAwaiter {

		/**
		 * Attempts to acquire a lock for a given {@code thread}. First, an attempt
		 * should be made to acquire a lock "internally", invoking
		 * {@link LockStateRegistrar#acquireInternally} method of a given
		 * {@code registrar} instance. If that methods returns {@code true}, then this
		 * methods also returns {@code true}, otherwise this method may elect, depending
		 * on a logic of particular {@link Lock} method involved, to await on
		 * {@link LockState#condition} of a given {@code state}.
		 * 
		 * <p/>
		 * If awaiting on {@link LockState#condition} succeeded, then this method should
		 * call {@link LockStateRegistrar#acquireInternally} method again to register
		 * the acquisition in {@link LockState#threads} of a given {@code state}.
		 * 
		 * <p/>
		 * Like in the case of {@link LockStateRegistrar#acquireInternally} method,
		 * during the invocation of this method "global outer lock" is held, therefore
		 * the execution must be fast, (except, of course, the point of execution, where
		 * current thread awaits on one of the {@link Condition#await} methods, when
		 * "global outer lock" is released) and there is no requirement for it to be
		 * thread-safe, for that exact reason {@link LockState} and {@link ThreadState}
		 * classes are not thread-safe.
		 * 
		 * @param thread    a thread a lock has to be acquired for
		 * @param state     state of a value to lock on
		 * @param registrar an instance of {@link LockStateRegistrar}
		 * @return {@code true} if the acquisition was successful, otherwise
		 *         {@code false}
		 * @throws InterruptedException in a case of blocking calls
		 */
		public boolean acquire(Thread thread, LockState state, LockStateRegistrar registrar)
				throws InterruptedException;

	}

	/**
	 * Describes the state of the thread which acquired a lock. Not thread-safe.
	 * Guarded by "global outer lock".
	 */
	private static class ThreadState {

		private final Thread thread;

		/**
		 * Number of successful acquisitions
		 */
		private int count;

		private final LockType type;

		private boolean invalidated;

		public ThreadState(Thread thread, LockType type) {
			this.thread = thread;
			this.type = type;
			count = 1;
		}

		public ThreadState clone(LockType type) {
			ThreadState threadState = new ThreadState(thread, type);
			threadState.count = count;
			return threadState;
		}

		public void incrementCount() {
			count++;
		}

		/**
		 * @return {@code true} if count reached zero after decrementing, otherwise
		 *         {@code false}
		 */
		public boolean decrementCount() {
			return --count == 0;
		}

		public boolean isWriter() {
			return type == LockType.WRITE;
		}

		public boolean isReader() {
			return type == LockType.READ;
		}

		public boolean isOptimist() {
			return type == LockType.OPTIMISTIC;
		}

		public void invalidate() {
			invalidated = true;
		}

		public boolean isInvalidated() {
			return invalidated;
		}

		public boolean isSameThread(Thread thread) {
			return this.thread == thread;
		}

		public LockType getLockType() {
			return type;
		}

		@Override
		public String toString() {
			return type + " by " + thread.getName() + " " + count + " times " + (invalidated ? "invalidated" : "");
		}

	}

	/**
	 * Describes the locks acquired for a certain value. Not thread-safe. Guarded by
	 * "global outer lock".
	 */
	private static class LockState {

		private final Condition condition;

		/**
		 * Number of threads waiting on the {@link LockState#condition}; as such threads
		 * haven't yet acquired a lock, they are not registered in
		 * {@link LockState#threads}. If this number is zero, then the instance of this
		 * class could be removed from {@link ReentrantReadWriteValueLock#lockStates}
		 * map.
		 */
		private int waitCount;

		/**
		 * List of the threads which acquired the lock.
		 * <p/>
		 * Order: Writer, Readers, Optimists
		 * <p/>
		 * Possible states:
		 * <ul>
		 * <li>Arbitrary number (0...n) of readers, followed by arbitrary number (0...n)
		 * of optimists;
		 * <li>Writer, followed by arbitrary number (0...n) of optimists all of them
		 * invalidated.
		 * </ul>
		 */
		private final LinkedList<ThreadState> threads = new LinkedList<>();

		public LockState(Condition condition) {
			this.condition = condition;
		}

		/**
		 * Registers a Write lock for {@code thread}.
		 * 
		 * @param thread thread attempting to acquire Write lock
		 * @return {@code true} if lock was successfully acquired/registered, otherwise
		 *         {@code false}
		 */
		public boolean writeLock(Thread thread) {
			if (!threads.isEmpty()) {
				ThreadState top = threads.get(0);
				if (top.isSameThread(thread)) { // this thread locked - increment count and return
					top.incrementCount();
					return true;
				} else if (top.isWriter()) { // another thread write-locked
					return false;
				}

				for (ThreadState nextThread : threads) {
					if (nextThread.isReader()) { // if there is any read lock - quit and report inability to lock
						return false;
					} else if (nextThread.isOptimist()) { // if there is any optimistic lock - invalidate it and proceed
						nextThread.invalidate();
					}
				}
			}
			threads.addFirst(new ThreadState(thread, LockType.WRITE));
			return true;
		}

		/**
		 * Registers a Read lock for {@code thread}.
		 * 
		 * @param thread thread attempting to acquire Read lock
		 * @return {@code true} if lock was successfully acquired/registered, otherwise
		 *         {@code false}
		 */
		public boolean readLock(Thread thread) {
			return readLock(thread, false);
		}

		/**
		 * Registers a Optimistic lock for {@code thread}.
		 * 
		 * @param thread thread attempting to acquire Optimistic lock
		 * @return {@code true} if lock was successfully acquired/registered, otherwise
		 *         {@code false}
		 */
		public boolean optmisticLock(Thread thread) {
			return readLock(thread, true);
		}

		private boolean readLock(Thread thread, boolean optimistically) {
			ThreadState state = null;
			if (!threads.isEmpty()) {
				if (threads.getFirst().isWriter()) { // if there is write lock - quit and report inability to lock
					return false;
				}
				state = findThread(thread, LockType.READ);
			}
			if (state == null) { // if lock hasn't been previously acquired, add it
				if (optimistically) {
					threads.addLast(new ThreadState(thread, LockType.OPTIMISTIC));
				} else {
					threads.addLast(new ThreadState(thread, LockType.READ));
				}
			} else {// otherwise increment lock count
				if (optimistically && state.isInvalidated()) {
					throw new IllegalMonitorStateException("Optimistic lock has been invalidated");
				}
				state.incrementCount();
			}
			return true;
		}

		/**
		 * Searches a {@code thread} which acquired a lock of {@code lockType} in the
		 * {@link #threads} collection.
		 * 
		 * @param thread
		 * @param type   might be {@code  null}, in this case lock type is not checked
		 * @return {@code null} if not found or, if {@code lockTyp} is not {@code null},
		 *         the lock type it acquired a lock differs from {@code lockType}
		 *         argument
		 */
		private ThreadState findThread(Thread thread, LockType lockType) {
			for (ThreadState state : threads) {
				if (state.isSameThread(thread) && (lockType == null || lockType == state.getLockType()))
					return state;
			}
			return null;
		}

		/**
		 * Checks if Optimistic lock, acquired by {@thread}, was invalidated
		 * 
		 * @param thread
		 * @return {@code false) if lock, acquired by {@thread} was invalidated,
		 *         otherwise {@code true}
		 */
		public boolean validate(Thread thread) {
			ThreadState state = findThread(thread, LockType.OPTIMISTIC);
			if (state == null) {
				throw new IllegalMonitorStateException("Lock is not aquired");
			}
			return !state.isInvalidated();

		}

		/**
		 * Releases/unregisters a lock of type {@code lockType}, acquired by
		 * {@code thread}.
		 * 
		 * @param thread
		 * @return {@code true} if the lock acquired by {@code thread} is completely
		 *         removed, {@code false} if count of locks acquired by {@code thread}
		 *         is greater than zero
		 */
		public boolean unlock(Thread thread, LockType lockType) {
			ThreadState state = findThread(thread, null);
			if (state == null) {
				throw new IllegalMonitorStateException("Lock is not aquired");
			}
			if (state.type != lockType) {
				throw new IllegalMonitorStateException("Lock was acquired for a lock type " + state.getLockType()
						+ ", but released by a lock type " + lockType);
			}
			if (state.decrementCount()) {
				threads.remove(state);
				return true;
			} else {
				return false;
			}
		}

		/**
		 * Upgrade from Optimistic to Read
		 * 
		 * @param thread
		 * @return {@code true} if the upgrade was successful, otherwise {@code false}
		 */
		public boolean upgradeToRead(Thread thread) {
			ThreadState state = findThread(thread, LockType.OPTIMISTIC);
			if (state == null) {
				throw new IllegalMonitorStateException("Lock is not aquired");
			}
			if (state.isInvalidated()) {
				return false;
			}
			if (!threads.isEmpty() && threads.getFirst().isWriter()) {
				return false;
			}
			threads.remove(state);
			threads.addFirst(state.clone(LockType.READ));
			return true;
		}

		/**
		 * Upgrade to Write from either Optimistic or Read
		 * 
		 * @param thread
		 * @return {@code true} if the upgrade was successful, otherwise {@code false}
		 */
		public boolean upgradeToWrite(Thread thread, LockType currentType) {
			ThreadState state = findThread(thread, currentType);
			if (state == null) {
				throw new IllegalMonitorStateException("Lock is not aquired");
			}
			if (state.isInvalidated() && state.isOptimist()) {
				return false;
			}

			if (!threads.isEmpty()) {
				final ThreadState first = threads.getFirst();
				if (first != state && !first.isOptimist()) {
					// prohibit to upgrade if there is at least one non-optimist
					return false;
				}
				for (ThreadState nextThread : threads) { // invalidate all optimists
					nextThread.invalidate();
				}
			}
			threads.remove(state);
			threads.addFirst(state.clone(LockType.WRITE));
			return true;
		}

		/**
		 * Downgrade from Write to Read.
		 * 
		 * @param thread
		 */
		public void downgradeToRead(Thread thread) {
			downgrade(thread, LockType.WRITE, LockType.READ);
		}

		/**
		 * Downgrade to Optimistic from either Write or Read.
		 * 
		 * @param thread
		 */
		public void downgradeToOptmistic(Thread thread, LockType currentType) {
			downgrade(thread, currentType, LockType.OPTIMISTIC);
		}

		private void downgrade(Thread thread, LockType currentType, LockType targetType) {
			ThreadState state = findThread(thread, currentType);
			if (state == null) {
				throw new IllegalMonitorStateException("Lock is not aquired");
			}
			threads.remove(state);
			if (targetType == LockType.OPTIMISTIC) {
				threads.addLast(state.clone(targetType));
			} else {
				threads.addFirst(state.clone(targetType));
			}
		}

		public Condition getCondition() {
			return condition;
		}

		public int incrementWaitCount() {
			return ++waitCount;
		}

		public int decrementWaitCount() {
			return --waitCount;
		}

		public boolean hasWaiters() {
			return waitCount > 0;
		}

		public boolean hasLockers() {
			return !threads.isEmpty();
		}

		@Override
		public String toString() {
			return threads + ", " + waitCount + " times";
		}

	}

	/**
	 * Implements all three extensions of {@link Lock} interface, one per
	 * {@link LockType}. Upgrading and downgrading do not lead to a creation of
	 * another Java object, this is a consequence of a fact that the locking happens
	 * per-value, per-thread, not per {@link Lock} instance.
	 */
	private class ValueLock implements WriteValueLock<T>, ReadValueLock<T>, OptimisticValueLock<T> {

		private LockType lockType;

		private final T value;

		public ValueLock(LockType lockType, T value) {
			this.lockType = lockType;
			this.value = value;
		}

		// upgrade/downgrade

		@Override
		public ReadValueLock<T> upgradeToRead() {
			if (lockType != LockType.OPTIMISTIC) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (!state.upgradeToRead(Thread.currentThread()))
					return null;
				setLockType(LockType.READ);
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public WriteValueLock<T> upgradeToWrite() {
			if (lockType != LockType.OPTIMISTIC) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (!state.upgradeToWrite(Thread.currentThread(), lockType))
					return null;
				setLockType(LockType.WRITE);
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public WriteValueLock<T> upgrade() {
			if (lockType != LockType.READ) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (!state.upgradeToWrite(Thread.currentThread(), lockType))
					return null;
				setLockType(LockType.WRITE);
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public OptimisticValueLock<T> downgrade() {
			if (lockType != LockType.READ) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					throw new IllegalMonitorStateException("Lock for value " + value + " is not acquired");
				}
				state.downgradeToOptmistic(Thread.currentThread(), lockType);
				setLockType(LockType.OPTIMISTIC);
				state.getCondition().signalAll();
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public ReadValueLock<T> downgradeToRead() {
			if (lockType != LockType.WRITE) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					throw new IllegalMonitorStateException("Lock for value " + value + " is not acquired");
				}
				state.downgradeToRead(Thread.currentThread());
				setLockType(LockType.READ);
				state.getCondition().signalAll();
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public OptimisticValueLock<T> downgradeToOptimistic() {
			if (lockType != LockType.WRITE) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					throw new IllegalMonitorStateException("Lock for value " + value + " is not acquired");
				}
				state.downgradeToOptmistic(Thread.currentThread(), lockType);
				setLockType(LockType.OPTIMISTIC);
				state.getCondition().signalAll();
			} finally {
				lock.unlock();
			}
			return this;
		}

		@Override
		public boolean validate() {
			if (lockType != LockType.OPTIMISTIC) {
				throw new UnsupportedOperationException("This method is unsupported for " + lockType + " lock type");
			}
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					throw new IllegalMonitorStateException("Lock for value " + value + " is not acquired");
				}
				return state.validate(Thread.currentThread());
			} finally {
				lock.unlock();
			}
		}

		private void setLockType(LockType lockType) {
			lock.lock();
			try {
				this.lockType = lockType;
			} finally {
				lock.unlock();
			}
		}

		// locking/unlocking

		private boolean lock(LockStateAwaiter awaiter) throws InterruptedException {
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					state = new LockState(lock.newCondition());
					lockStates.put(value, state);
				}
				state.incrementWaitCount();
				boolean locked;
				try {
					if (lockType == LockType.READ)
						locked = awaiter.acquire(Thread.currentThread(), state, (t, s) -> s.readLock(t));
					else if (lockType == LockType.WRITE)
						locked = awaiter.acquire(Thread.currentThread(), state, (t, s) -> s.writeLock(t));
					else if (lockType == LockType.OPTIMISTIC)
						locked = awaiter.acquire(Thread.currentThread(), state, (t, s) -> s.optmisticLock(t));
					else
						throw new NoSuchFieldError("Unsupported Lock Type " + lockType);
				} finally {
					state.decrementWaitCount();
				}
				return locked;
			} finally {
				lock.unlock();
			}
		}

		@Override
		public void lock() {
			try {
				lock((t, state, registrar) -> {
					while (!registrar.acquireInternally(t, state)) {
						state.getCondition().awaitUninterruptibly();
					}
					return true;
				});
			} catch (InterruptedException e) {
				throw new IllegalStateException("Unexpected Interrupted Exception", e);
			}
		}

		@Override
		public void lockInterruptibly() throws InterruptedException {
			lock((t, state, registrar) -> {
				while (!registrar.acquireInternally(t, state)) {
					state.getCondition().await();
				}
				return true;
			});
		}

		@Override
		public boolean tryLock() {
			try {
				return lock((t, state, registrar) -> {
					return registrar.acquireInternally(t, state);
				});
			} catch (InterruptedException e) {
				throw new IllegalStateException("Unexpected Interrupted Exception", e);
			}
		}

		@Override
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			return lock((t, state, registrar) -> {
				final long deadline = System.nanoTime() + unit.toNanos(time);
				while (!registrar.acquireInternally(t, state)) {
					long waitTime = deadline - System.nanoTime();
					if (waitTime < 0 || !state.getCondition().await(waitTime, TimeUnit.NANOSECONDS)) {
						return false;
					}
				}
				return true;
			});
		}

		@Override
		public void unlock() {
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null) {
					throw new IllegalMonitorStateException("Lock for value " + value + " is not acquired");
				}
				if (state.unlock(Thread.currentThread(), lockType)) {
					if (!state.hasLockers() && !state.hasWaiters())
						lockStates.remove(value);
					state.getCondition().signalAll(); // signal even if there is no waiters
				}
			} finally {
				lock.unlock();
			}
		}

		@Override
		public Condition newCondition() {
			throw new UnsupportedOperationException();
		}

	}

	/**
	 * Global lock in a sense that it is acquired any time there is a
	 * lock/unlock/upgrade/downgrade request for any {@link LockType} for any value.
	 * Value-related {@link Condition} instances are created by calling this field's
	 * {@link Lock#newCondition()} method.
	 */
	private final Lock lock = new ReentrantLock();

	/**
	 * Value-to-{@link LockState} map. Any time a value gets locked with any
	 * {@link LockType}, a correspondent, value-specific {@link LockState} instance
	 * is stored or changed in the map. Multiple threads, co-acquiring (when
	 * applicable) the same value, will be stored in {@link LockState} instance.
	 * Concurrent implementation of {@link Map} is unnecessary as the map is
	 * <i>guarded-by</i> "global lock" {@link #lock}.
	 */
	private final Map<T, LockState> lockStates = new HashMap<>();

	/**
	 * Creates {@link ReadValueLock} for a given {@code value}. Distinct instances
	 * could be returned for the same value, this is a consequence of a fact that
	 * the locking happens per-value-per-thread, not per {@link Lock} instance.
	 */
	@Override
	public ReadValueLock<T> readLock(T value) {
		return new ValueLock(LockType.READ, value);
	}

	/**
	 * Creates {@link WriteValueLock} for a given {@code value}. Distinct instances
	 * could be returned for the same value, this is a consequence of a fact that
	 * the locking happens per-value-per-thread , not per {@link Lock} instance.
	 */
	@Override
	public WriteValueLock<T> writeLock(T value) {
		return new ValueLock(LockType.WRITE, value);
	}

	/**
	 * Creates {@link OptimisticValueLock} for a given {@code value}. Distinct
	 * instances could be returned for the same value, this is a consequence of a
	 * fact that the locking happens per value and per thread, not per {@link Lock}
	 * instance.
	 */
	@Override
	public OptimisticValueLock<T> optimisticLock(T value) {
		return new ValueLock(LockType.OPTIMISTIC, value);
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #readLock},
	 * {@link #writeLock}, and {@link #optimisticLock} methods.
	 * 
	 * @return values locked by this {@link ReentrantReadWriteValueLock}.
	 */
	public List<T> getLockedValues() {
		lock.lock();
		try {
			return new ArrayList<>(lockStates.keySet());
		} finally {
			lock.unlock();
		}
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #readLock},
	 * {@link #writeLock}, and {@link #optimisticLock} methods.
	 * 
	 * @return threads which owns a given {@link value}.
	 */
	public List<Thread> getOwners(T value) {
		lock.lock();
		try {
			LockState state = lockStates.get(value);
			if (state != null) {
				List<Thread> owners = new ArrayList<>(state.threads.size());
				for (ThreadState thread : state.threads) {
					owners.add(thread.thread);
				}
				return Collections.unmodifiableList(owners);
			} else {
				return Collections.emptyList();
			}
		} finally {
			lock.unlock();
		}
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #readLock},
	 * {@link #writeLock}, and {@link #optimisticLock} methods.
	 * 
	 * @return {@link LockType} a given thread {@code t} acquired for a given
	 *         {@code value}; {@code null} if the thread does not acquire such lock.
	 */
	public LockType getLockType(T value, Thread t) {
		lock.lock();
		try {
			LockState state = lockStates.get(value);
			if (state != null) {
				for (ThreadState thread : state.threads) {
					if (thread.thread == t) {
						return thread.getLockType();
					}
				}
			}
			return null;
		} finally {
			lock.unlock();
		}
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #readLock},
	 * {@link #writeLock}, and {@link #optimisticLock} methods.
	 * 
	 * @return hold count a given thread {@code t} acquired for a given
	 *         {@code value}; {@code 0} if the thread does not acquire such lock.
	 */
	public int getHoldCount(T value, Thread t) {
		lock.lock();
		try {
			LockState state = lockStates.get(value);
			if (state != null) {
				for (ThreadState thread : state.threads) {
					if (thread.thread == t) {
						return thread.count;
					}
				}
			}
			return 0;
		} finally {
			lock.unlock();
		}
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #readLock},
	 * {@link #writeLock}, and {@link #optimisticLock} methods.
	 * 
	 * @return {@code true} if a given thread {@code t} acquired for a given
	 *         {@code value} any type of lock; otherwise {@code false}.
	 */
	public boolean isHeldByCurrentThread(T value) {
		return getHoldCount(value, Thread.currentThread()) > 0;
	}

	@Override
	public String toString() {
		return lock + " [" + lockStates + "]";
	}

}
