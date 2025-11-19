package com.github.valuelock.alternatives;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.github.valuelock.ValueLockFactory;

/**
 * Adopted from an answer given by 
 * <a href="https://stackoverflow.com/users/435605/alikelzin-kilaka">AlikElzin-kilaka</a>
 * to Stack Overflow question 
 * <a href="https://stackoverflow.com/questions/133988/synchronizing-on-string-objects-in-java">
 * Synchronizing on String objects in Java</a>.
 * 
 *  <p/>
 *  Initial version has been refactored to implement {@link ValueLockFactory} interface,
 *  also a static field, which may prevent the usage of multiple instances of the class,
 *  has been converted to non-static.
 */
public class DynamicKeyLock<K> implements ValueLockFactory<K> {
	
	private final ConcurrentHashMap<Object, LockAndCounter> locksMap = new ConcurrentHashMap<>();
	
	private static class LockAndCounter {
		private final Lock lock = new ReentrantLock();
		private final AtomicInteger counter = new AtomicInteger(0);
	}
	
	@Override
	public Lock getLock(K key) {
		return new LockImpl<>(key);
	}
	
	private class LockImpl<T> implements Lock {

		private final T key;

		public LockImpl(T lockKey) {
			this.key = lockKey;
		}
		
		private LockAndCounter getLock() {
			return locksMap.compute(key, (key, lockAndCounterInner) -> {
				if (lockAndCounterInner == null) {
					lockAndCounterInner = new LockAndCounter();
				}
				lockAndCounterInner.counter.incrementAndGet();
				return lockAndCounterInner;
			});
		}
		
		private void cleanupLock(LockAndCounter lockAndCounterOuter) {
			if (lockAndCounterOuter.counter.decrementAndGet() == 0) {
				locksMap.compute(key, (key, lockAndCounterInner) -> {
					if (lockAndCounterInner == null || lockAndCounterInner.counter.get() == 0) {
						return null;
					}
					return lockAndCounterInner;
				});
			}
		}
		
		@Override
		public void lock() {
			LockAndCounter lockAndCounter = getLock();

			lockAndCounter.lock.lock();
		}
		
		@Override
		public void unlock() {
			LockAndCounter lockAndCounter = locksMap.get(key);
			lockAndCounter.lock.unlock();

			cleanupLock(lockAndCounter);
		}

		@Override
		public void lockInterruptibly() throws InterruptedException {
			LockAndCounter lockAndCounter = getLock();

			try {
				lockAndCounter.lock.lockInterruptibly();
			} catch (InterruptedException e) {
				cleanupLock(lockAndCounter);
				throw e;
			}
		}

		@Override
		public boolean tryLock() {
			LockAndCounter lockAndCounter = getLock();

			boolean acquired = lockAndCounter.lock.tryLock();

			if (!acquired) {
				cleanupLock(lockAndCounter);
			}

			return acquired;
		}

		@Override
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			LockAndCounter lockAndCounter = getLock();

			boolean acquired;
			try {
				acquired = lockAndCounter.lock.tryLock(time, unit);
			} catch (InterruptedException e) {
				cleanupLock(lockAndCounter);
				throw e;
			}

			if (!acquired) {
				cleanupLock(lockAndCounter);
			}

			return acquired;
		}

		@Override
		public Condition newCondition() {
			LockAndCounter lockAndCounter = locksMap.get(key);

			return lockAndCounter.lock.newCondition();
		}

	}

}