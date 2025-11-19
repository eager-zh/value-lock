package com.github.valuelock.alternatives;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

import com.github.valuelock.ValueLockFactory;

/**
 * Ad-hoc, intrinsic synchronization-based implementation of locking-by-value strategy.
 * 
 * <br/>
 * It implements {@link ValueLockFactory} interface, but not reentrant,
 * and the author does not see a way to make it reentrant. 
 * 
 * <br/>
 * Included to illustrate the simplicity of ad-hoc approach as well as its limitations.
 * 
 */
public class IntrinsicSimpleValueLock<T> implements ValueLockFactory<T> { 
	
	private static final int NANO_FACTOR = 1_000_000;

	private static class Mutex {
		private volatile boolean notified;
		private final Thread owner;
		
		public Mutex() {
			this.owner = Thread.currentThread(); 
		}
	}
	
	private class ValueLock implements Lock {
		
		private final T t;
		
		public ValueLock(T t) {
			this.t = t;
		}

		/**
		 * Locks a value uninterruptibly. Equivalent to {@link Condition#awaitUninterruptibly()}.
		 * @param t - value to lock. 
		 */
		public void lock(){
			while (true) {
				final Mutex mutex = mutexes.putIfAbsent(t, new Mutex());
				if (mutex == null)
					break;
				synchronized (mutex) {
					while (!mutex.notified) {
						try {
							mutex.wait();
						} catch (InterruptedException e) {
						}
					}
				}
			}
		}
		
		/**
		 * Unlocks a value.
		 * @param t - value to unlock. 
		 * @throws IllegalMonitorStateException if the value hasn't been locked
		 */
		public void unlock(){
			final Mutex mutex = mutexes.remove(t); 
			if (mutex != null) {
				synchronized (mutex) {
					mutex.notified = true;
					mutex.notifyAll();
				}
			} else 
				throw new IllegalMonitorStateException("The value was not locked");
		}
		
		/**
		 * Tries to lock a value. Returns immediately.
		 * @param t - value to lock. 
		 * @return {@code true} if lock acquired, otherwise false.
	     */
		public boolean tryLock() {
			return mutexes.putIfAbsent(t, new Mutex()) == null;
		}

		/**
		 * Locks a value interruptibly. Equivalent to {@link Condition#await()}.
		 * @param t - value to lock. 
		 * @throws InterruptedException if the current thread is interrupted
	     *         (and interruption of thread suspension is supported)
		 */
		public void lockInterruptibly() throws InterruptedException{
			while (true) {
				final Mutex mutex = mutexes.putIfAbsent(t, new Mutex());
				if (mutex == null)
					break;
				synchronized (mutex) {
					while (!mutex.notified) {
						mutex.wait();
					}
				}
			}
		}
		
		/**
		 * Tries to lock a value. If cannot be locked immediately, the current thread
		 * will wait until it is signaled or interrupted or the specified waiting time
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
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			final long deadline = System.nanoTime() + unit.toNanos(time);
			while (true) {
				final Mutex mutex = mutexes.putIfAbsent(t, new Mutex());
				if (mutex == null)
					break;
				synchronized (mutex) {
					while (!mutex.notified) {
						time = deadline - System.nanoTime();
						if(time <= 0)
							return false;
						mutex.wait(time/NANO_FACTOR, (int)(time - (time/NANO_FACTOR)*NANO_FACTOR));
					}
				}
			}
			return true;
		}

		@Override
		public Condition newCondition() {
			throw new UnsupportedOperationException();
		}

		
	}

	private final ConcurrentMap<T, Mutex> mutexes  = new ConcurrentHashMap<>(); 
	
	@Override
	public Lock getLock(T t) {
		return new ValueLock(t);
	}
	
	public Set<T> getLockedValues() {
		return Collections.unmodifiableSet(mutexes.keySet());
	}
	
	public int getHoldCount(String value, Thread thread) {
		return getOwner(value) == thread ? 1 : 0;
	}

	public Thread getOwner(String value) {
		final Mutex mutex = mutexes.get(value);
		return mutex == null ? null : mutex.owner;
	}

	public boolean isHeldByCurrentThread(String value) {
		return getOwner(value) == Thread.currentThread();
	}

	public int getHoldCount(String value) {
		return getHoldCount(value, Thread.currentThread());
	}

}
