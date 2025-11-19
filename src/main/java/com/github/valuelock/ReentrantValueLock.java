package com.github.valuelock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A synchronization primitive provides <i>locking by value</i>.
 * 
 * <p/>
 * <strong>Locking by Value.</strong>
 * 
 * <p/>
 * To understand the problem of <i>locking by value</i>, let's look at the Java
 * <a href=
 * "https://docs.oracle.com/javase/tutorial/essential/concurrency/locksync.html">intrinsic
 * lock also known as monitor lock</a>. Suppose two threads are about to acquire
 * monitors on two distinct Java objects:
 * 
 * <pre>
 * {@code}
 * Account account1 = ...
 * synchronized (account1){
 * 	...
 * }
 * </pre>
 * 
 * and
 * 
 * <pre>
 * {@code}
 * Account account2 = ...
 * synchronized (account2){
 * 	...
 * }
 * </pre>
 * 
 * Because the two Java objects, {@code account1} and {@code account2}, are
 * unrelated to each other from the standpoint of the Java intrinsic lock:
 * 
 * <pre>
 * {@code}
 * boolean sameObject = account2 == account1; // renders false
 * </pre>
 * 
 * both threads, quite naturally, could acquire the locks simultaneously. Now,
 * suppose that the fact that {@code account1} <i>equals</i> to
 * {@code account2}:
 * 
 * <pre>
 * {@code}
 * boolean objectsEqual = account2.equals(account1); // renders true
 * </pre>
 * 
 * is important to the logic of the program and it is desirable to exclude the
 * simultaneous access to the critical sections in this case. Java intrinsic
 * lock does not offer a simple answer, and so does not the rich set of
 * synchronization primitives, introduced in Java 1.5 and later: various locks,
 * semaphores, barriers etc.
 * 
 * <p/>
 * <i>Locking by value</i> provides a solution for this problem: if two threads
 * attempt to acquire a lock on two identical <i>from the standpoint of
 * Object.equals method</i> instances, then <i>Locking by value</i> treats the
 * situation as an acquisition of a single lock and the threads are forced to
 * enter the critical sections consecutively, one by one.
 * 
 * <p/>
 * <strong>ReentrantValueLock.</strong>
 * 
 * <p/>
 * The key {@link #getLock} method returns for a given value an implementation
 * of {@link Lock} interface, which is intended to be semantically equivalent to
 * {@link ReentrantLock} implementation of this interface, in terms of
 * reentrancy and thread ownership. In particular,
 * <ul>
 * <li>if a thread attempts to lock a value already locked by this thread, the
 * hold counter increments;</li>
 * <li>if a thread attempts to lock a value which is locked by another thread,
 * it will be blocked;</li>
 * <li>if a thread attempts to unlock a value which is not locked by this
 * thread, an exception is thrown;</li>
 * <li>{@link Lock#unlock()} called from a thread which holds a value will
 * decrement the hold counter. The lock will be released if the counter reaches
 * zero.</li>
 * </ul>
 * 
 * <p/>
 * <strong>Implementation details.</strong>
 * 
 * <p/>
 * A "global lock", an instance of {@link ReentrantLock}, is used to create a
 * {@link Condition} object, unique per each distinct value. These
 * {@link Condition} objects are stored in value-to-Condition map
 * {@link #lockStates}, which is <i>guarded-by</i> the "global lock". Any time
 * there is a request to acquire or release a lock for a certain value, the
 * correspondent {@link Condition} object gets retrieved from the
 * {@link #lockStates} map, and the waiting, if necessary, is executed against
 * that {@link Condition} object using methods {@link Condition#await()
 * await()}, {@link Condition#awaitUninterruptibly() awaitUninterruptibly()},
 * and timed {@link Condition#await(long, TimeUnit) await(long, TimeUnit)}
 * methods; correspondingly, releasing a lock is dispatched to
 * {@link Condition#signalAll() signalAll()} method.
 * 
 * <p/>
 * It is important to understand that despite the fact that "global lock"'s
 * {@link Lock#lock() lock} method is called at the very beginning of the class'
 * lock methods and the correspondent {@link Lock#unlock() unlock} method is
 * called at the very end of them, the global lock is actually released when and
 * if any {@link Condition}'s awaiting methods get invoked. This is, per design
 * of {@link Lock}, equivalent to the behavior of {@link Object#wait()} method
 * inside of {@code synchronized} block in a case of intrinsic locking. As a
 * result, multiple threads can await on distinct {@link Condition} objects and
 * be notified independently on distinct values.
 * 
 * <p/>
 * <strong>Sample Usage.</strong>
 * 
 * <p/>
 * A web application registers users with their names in a database. The user
 * data might arrive simultaneously from various web and mobile clients, and
 * even from a web service that registers the users. No user name's duplication
 * is allowed while some relatively lengthy back end actions, possibly database
 * operations, have to be done upon registering. A solution, based upon locking
 * by value, might look like follows:
 * 
 * <pre>
 * {@code}
 * final ReentrantValueLock&lt;String> usernames = new ReentrantValueLock<>();
 * 
 * void registerUser(User user){
 *	final Lock lock = usernames.getLock(user.getUsername());
 *	lock.lock();
 *	try {
 *		// execute some potentially time-consuming actions
 *	} finally {
 *		lock.unlock();
 *	}	
 * }
 * </pre>
 * 
 * @see Lock
 * @see ReentrantLock
 * @see Condition
 * @see java.util.concurrent.locks.AbstractQueuedSynchronizer
 *      AbstractQueuedSynchronizer
 * 
 * @param <T> type of value
 */ 
public class ReentrantValueLock<T> implements ValueLockFactory<T> {

	/**
	 * Holds a state of a lock for a particular value for a particular thread that
	 * owns a value lock.
	 * <p/>
	 * Not thread-safe. It is supposed to be synchronized by "global lock".
	 */
	private static class LockState {

		/**
		 * A {@link Condition}, <i>bound</i> to "global lock"
		 * {@link ReentrantValueLock#lock} due to {@link Lock#newCondition()}
		 * invocation, and to a particular value by
		 * {@link ReentrantValueLock#lockStates} Map.
		 */
		private final Condition condition;

		/**
		 * A thread that owns a value lock
		 */
		private final Thread owner;

		/**
		 * Amount of acquisitions of the value lock
		 */
		private int count = 1;

		public LockState(Condition condition, Thread owner) {
			this.condition = condition;
			this.owner = owner;
		}

		public boolean isOwner(Thread thread) {
			return owner == thread;
		}

		public void incrementCount() {
			count++;
		}

		public boolean decrementCountAndTest() {
			return --count > 0;
		}

	}

	/**
	 * A "global lock". Its {@link Lock#newCondition()} is used to create a
	 * value-specific {@link Condition} instance and it <i>guards</i>
	 * {@link #lockStates} map. It is supposed to be held for very short time,
	 * mainly, when a correspondent {@link LockState} gets retrieved or removed from
	 * or stored to {@link #lockStates} map.
	 */
	private final Lock lock = new ReentrantLock();

	/**
	 * A value-to-{@link #lockStates} map. There is no need to have a concurrent
	 * implementation of {@link Map}, because all the operations on it is
	 * <i>guarded-by</i> "outer lock" {@link #lock}.
	 */
	private final Map<T, LockState> lockStates = new HashMap<>();

	@FunctionalInterface
	private interface LockStateAssessorWaiter<U> {

		/**
		 * Assesses the state of a given {@code lockStates} value-to-{@link LockState}
		 * map in respect of a given {@code value}, and, if necessary, awaits on the
		 * associated {@link LockState#condition}. The action must be fast and it may be
		 * not thread-safe because the execution is <i>guarded-by</i> "global lock"
		 * {@link ReentrantValueLock#lock lock}. Just as a reminder, awaiting on the
		 * associated {@link LockState#condition} releases this lock.
		 * 
		 * @return {@code true} if the assessing/awaiting was successful, and the caller
		 *         may lock the value, otherwise {@code false}
		 * @throws InterruptedException in a case of awaiting on associated
		 *         {@link Condition}
		 */
		public boolean assessAndAwait(Map<U, LockState> lockStates, U value) throws InterruptedException;
	}

	// diagnostics and debugging

	/**
	 * For diagnostic and debug purposes only, not for synchronization.
	 * 
	 * @param t value
	 * @return amount of locks the current thread acquired for given value
	 *         {@code t}. {@code 0} if current thread does not own a lock on value
	 *         {@code t}.
	 */
	public int getHoldCount(T t) {
		LockState lockState = lockStates.get(t);
		return lockState == null ? 0 : (lockState.owner == Thread.currentThread() ? lockState.count : 0);
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. Returns the
	 * thread that currently owns this lock for a given {@code value}, or
	 * {@code null} if given {@code value} is not owned.
	 *
	 * @param t value
	 * @return the owner, or {@code null} if given {@code value} is not owned
	 */
	public Thread getOwner(T t) {
		LockState lockState = lockStates.get(t);
		return lockState == null ? null : lockState.owner;
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization.
	 * 
	 * @param t     value
	 * @param owner thread that acquired a lock on value {@code t}
	 * @return amount of locks the thread {@code owner} acquired for value
	 *         {@code t}. {@code 0} if thread {@code owner} does not own a lock on
	 *         value {@code t}.
	 */
	public int getHoldCount(T t, Thread owner) {
		LockState lockState = lockStates.get(t);
		return lockState == null ? 0 : (lockState.owner == owner ? lockState.count : 0);
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization.
	 * 
	 * @param t value
	 * @return {@code true} if a given value {@code t} is acquired by current
	 *         thread, otherwise {@code false}
	 */
	public boolean isHeldByCurrentThread(T t) {
		return getHoldCount(t) > 0;
	}

	/**
	 * For diagnostic and debug purposes only, not for synchronization. The method
	 * acquires "global lock" {@link #lock}, what may slow down concurrent
	 * operations on {@link Lock} instances, returned by {@link #getLock} method.
	 * 
	 * @return all locked values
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
	 * An implementation of {@link Lock} interface in respect of specific
	 * {@link #value}. The implementation strives to be as close to
	 * {@link ReentrantLock} implementation as possible.
	 */
	private class ValueLock implements Lock {

		private final T value;

		public ValueLock(T value) {
			this.value = value;
		}

		/**
		 * Equivalent to {@link ReentrantLock#lock()}.
		 * 
		 * </p>
		 * {@inheritDoc}
		 */
		@Override
		public void lock() {
			try {
				lock((ls, v) -> {
					while (ls.containsKey(v)) {
						ls.get(v).condition.awaitUninterruptibly();
					}
					return true;
				});
			} catch (InterruptedException e) {
				throw new IllegalStateException("Unexpected Interrupted Exception", e);
			}
		}

		/**
		 * Equivalent to {@link ReentrantLock#lockInterruptibly()}.
		 * 
		 * </p>
		 * {@inheritDoc}
		 */
		@Override
		public void lockInterruptibly() throws InterruptedException {
			lock((ls, v) -> {
				while (ls.containsKey(v)) {
					ls.get(v).condition.await();
				}
				return true;
			});
		}

		/**
		 * Equivalent to {@link ReentrantLock#tryLock()}.
		 * 
		 * </p>
		 * {@inheritDoc}
		 */
		@Override
		public boolean tryLock() {
			try {
				return lock((ls, v) -> {
					return !ls.containsKey(v);
				});
			} catch (InterruptedException e) {
				throw new IllegalStateException("Unexpected Interrupted Exception", e);
			}
		}

		/**
		 * Equivalent to {@link ReentrantLock#tryLock(long, TimeUnit)}.
		 * 
		 * </p>
		 * {@inheritDoc}
		 */
		@Override
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			return lock((ls, v) -> {
				final long deadline = System.nanoTime() + unit.toNanos(time);
				while (ls.containsKey(v)) {
					long waitTime = deadline - System.nanoTime();
					if (waitTime < 0 || !ls.get(v).condition.await(waitTime, TimeUnit.NANOSECONDS)) {
						return false;
					}
				}
				return true;
			});
		}

		/**
		 * Equivalent to {@link ReentrantLock#unlock()}.
		 * 
		 * </p>
		 * {@inheritDoc}
		 * 
		 * @throws IllegalMonitorStateException if the current thread does not own this
		 *         lock
		 */
		@Override
		public void unlock() {
			lock.lock();
			try {
				LockState state = lockStates.get(value);
				if (state == null)
					throw new IllegalMonitorStateException("Value " + value + " not locked");
				Thread thread = Thread.currentThread();
				if (!state.isOwner(thread))
					throw new IllegalMonitorStateException("Value " + value + " locked by another thread");
				if (!state.decrementCountAndTest()) {
					lockStates.remove(value);
					state.condition.signalAll();
				}
			} finally {
				lock.unlock();
			}
		}

		/**
		 * Inspects {@link ReentrantValueLock#lockStates}, determines if invocation of
		 * {@code awaiter} is necessary or possible, and, if yes, invokes it for
		 * awaiting.
		 * 
		 * <p/>
		 * This method is synchronized by "global outer lock". It means that calls from
		 * other threads, related to this or other values, will be blocked during its
		 * execution; therefore all operations in the method, including
		 * {@link LockStateAssessorWaiter#assessAndAwait()} implementation, should be as
		 * fast as possible.
		 * 
		 * @param awaiter
		 * @return {@code true} if lock acquired, otherwise {@code false}
		 * @throws InterruptedException
		 */
		private boolean lock(LockStateAssessorWaiter<T> awaiter) throws InterruptedException {
			lock.lock();
			try {
				Thread thread = Thread.currentThread();
				LockState state = lockStates.get(value);
				if (state != null) {// is the value already held?
					if (state.isOwner(thread)) {
						// current thread already holds a lock on this value, awaiting is not needed
						state.incrementCount();
						return true;
					}
				}

				// await if the value is held by another thread
				if (state != null && !awaiter.assessAndAwait(lockStates, value)) {
					return false;// awaiting failed
				}

				// either awaiting succeeded or the value wasn't locked -
				// put new LockState for current thread into the lockStates or replace there
				// existing one
				lockStates.put(value, new LockState(lock.newCondition(), thread));
				return true;
			} finally {
				lock.unlock();
			}
		}

		/**
		 * Not supported.
		 */
		@Override
		public Condition newCondition() {
			throw new UnsupportedOperationException();
		}

	}

	/**
	 * {@inheritDoc}
	 * </p>
	 * Although new instance will be returned every time for the equal given values,
	 * the subsequent calls of the {@link Lock} methods, made against
	 * these distinct instances, will operate on the same value.
	 * 
	 * @param value value to lock on
	 * @return value-specific {@link Lock}
	 */
	@Override
	public Lock getLock(T value) {
		return new ValueLock(value);
	}

}
