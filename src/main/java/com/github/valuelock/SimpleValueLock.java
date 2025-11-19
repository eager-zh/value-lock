package com.github.valuelock;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A minimalist, non-reentrant implementation of <i>locking by value</i>
 * strategy, a lightweight version of {@link ReentrantValueLock}. if a thread
 * attempts to lock with this class a value already locked by this thread, it
 * hangs. For that reason, no internal counter of locks or thread which locked
 * the value is stored into class' internal structures. Also, in contrary to
 * {@link ReentrantValueLock}, the concept of thread ownership is not supported
 * and therefore there is no duplication of {@link Condition} wait set.
 * Therefore, this class is a little bit more memory-efficient and fast than
 * {@link ReentrantValueLock}.
 * <p/>
 * Unlike {@link ReentrantValueLock}, it does not provide an implementation of
 * {@link Lock} interface, although its namesake methods, which accept a value
 * to lock on, strive to follow {@link Lock} contract.
 * <p/>
 * Unlocking of not locked value by any thread leads to
 * {@link IllegalMonitorStateException}.
 */
public class SimpleValueLock<T> {

	/**
	 * A lock that generates the per-value Condition objects and guards the
	 * Value-to-Condition Map
	 */
	private Lock lock = new ReentrantLock();

	/**
	 * Value-to-Condition Map, holds the locked value and correspondent Condition
	 * objects. Concurrent implementation of {@link Map} is unnecessary, because the
	 * access to it is <i>guarded-by</i> {@link #lock} field.
	 */
	private Map<T, Condition> conditions = new HashMap<>();

	/**
	 * Locks a value uninterruptibly. Equivalent to
	 * {@link Condition#awaitUninterruptibly()}.
	 * 
	 * @param t - value to lock.
	 */
	public void lock(T t) {
		lock.lock();
		try {
			while (conditions.containsKey(t)) {
				conditions.get(t).awaitUninterruptibly();
			}
			conditions.put(t, lock.newCondition());
		} finally {
			lock.unlock();
		}
	}

	/**
	 * Locks a value interruptibly. Equivalent to {@link Condition#await()}.
	 * 
	 * @param t - value to lock.
	 * @throws InterruptedException if the current thread is interrupted (and
	 *         interruption of thread suspension is supported)
	 */
	public void lockInterruptibly(T t) throws InterruptedException {
		lock.lock();
		try {
			while (conditions.containsKey(t)) {
				conditions.get(t).await();
			}
			conditions.put(t, lock.newCondition());
		} finally {
			lock.unlock();
		}
	}

	/**
	 * Unlocks a value.
	 * 
	 * @param t - value to unlock.
	 * @throws IllegalMonitorStateException if the value hasn't been locked
	 */
	public void unlock(T t) {
		lock.lock();
		try {
			Condition condition = conditions.get(t);
			if (condition == null) {
				throw new IllegalMonitorStateException();
			}
			conditions.remove(t);
			// the usage of signalAll() instead of signal() is important,
			// because the Condition instance the other competing threads are waiting on,
			// will be removed by the a succeeded thread in unlock method,
			// and the unsuccessful threads must obtain another Condition to wait on,
			// therefore all of them should be signaled.
			condition.signalAll();
		} finally {
			lock.unlock();
		}
	}

	/**
	 * Tries to lock a value. If cannot be locked immediately, the current thread
	 * will wait until it is signalled or interrupted or the specified waiting time
	 * elapses. Equivalent to {@link Condition#await(long, TimeUnit)}.
	 * 
	 * @param t    - value to lock.
	 * @param time the maximum time to wait
	 * @param unit the time unit of the {@code time} argument
	 * @return {@code false} if the waiting time detectably elapsed before return
	 *         from the method, else {@code true}
	 * @throws InterruptedException if the current thread is interrupted (and
	 *         interruption of thread suspension is supported)
	 */
	public boolean tryLock(T t, long time, TimeUnit unit) throws InterruptedException {
		final long deadline = System.nanoTime() + unit.toNanos(time);
		lock.lock();
		try {
			while (conditions.containsKey(t)) {
				time = deadline - System.nanoTime();
				if (time < 0 || !conditions.get(t).await(time, TimeUnit.NANOSECONDS)) {
					return false;
				}
			}
			conditions.put(t, lock.newCondition());
			return true;
		} finally {
			lock.unlock();
		}
	}

	/**
	 * Tries to lock a value. Returns immediately.
	 * 
	 * @param t - value to lock.
	 * @return {@code true} if lock acquired, otherwise false.
	 */
	public boolean tryLock(T t) throws InterruptedException {
		lock.lock();
		try {
			if (conditions.containsKey(t)) {
				return false;
			}
			conditions.put(t, lock.newCondition());
			return true;
		} finally {
			lock.unlock();
		}
	}

	/**
	 * For statistics and debug purposes only. Consistency is not guaranteed.
	 * 
	 * @return all locked values
	 */
	public Set<T> getLockedValues() {
		return Collections.unmodifiableSet(conditions.keySet());
	}

}
