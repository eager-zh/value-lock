package com.github.valuelock.alternatives;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.github.valuelock.ValueLockFactory;

/**
 *	A {@link WeakHashMap}-based implementation of locking-by-value strategy.
 *
 * <p/>
 * Adopted from an answer given by 
 * <a href="https://stackoverflow.com/users/704335/timmos">Timmos</a>
 * to Stack Overflow question 
 * <a href="https://stackoverflow.com/questions/12450402/java-synchronizing-based-on-a-parameter-named-mutex-lock">
 * Java synchronizing based on a parameter (named mutex/lock)</a>.
 * 
 *  <p/>
 *  Initial version has been refactored to implement {@link ValueLockFactory} interface,
 *  also a static field, which may prevent the usage of multiple instances of the class,
 *  has been converted to non-static.
 */
public final class ParameterLock<T> implements ValueLockFactory<T> {

    /** Holds a WeakKeyLockPair for each parameter. The mapping may be deleted upon garbage collection
     * if the canonical key is not strongly referenced anymore (by the threads using the Lock). */
    private final Map<T, WeakKeyLockPair<T>> locks = new WeakHashMap<>();
    
	private static class LockImpl implements Lock {
		
		private final Lock lock = new ReentrantLock();

		@Override
		public void lock() {
			lock.lock();
		}

		@Override
		public void lockInterruptibly() throws InterruptedException {
			lock.lockInterruptibly();
		}

		@Override
		public boolean tryLock() {
			return lock.tryLock();
		}

		@Override
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			return lock.tryLock(time, unit);
		}

		@Override
		public void unlock() {
			lock.unlock();
		}

		@Override
		public Condition newCondition() {
			return lock.newCondition();
		}

	}

    private static final class WeakKeyLockPair<U> {
        /** The weakly-referenced parameter. If it were strongly referenced, the entries of
         * the lock Map would never be garbage collected, causing a memory leak. */
        private final Reference<U> param;
        /** The actual lock object on which threads will synchronize. */
        private final LockImpl lock;

        private WeakKeyLockPair (U param, LockImpl lock) {
            this.param = new WeakReference<>(param);
            this.lock = lock;
        }
    }

    @Override
    public Lock getLock (T param) {
        T canonical = null;
        LockImpl lock = null;

        synchronized (locks) {
            WeakKeyLockPair<T> pair = locks.get(param);            
            if (pair != null) {                
                canonical = pair.param.get(); // could return null!
            }
            if (canonical == null) { // no such entry or the reference was cleared in the meantime                
                canonical = param; // the first thread (the current thread) delivers the new canonical key
                pair = new WeakKeyLockPair<>(canonical, new LockImpl());
                locks.put(canonical, pair);
            }
        }

        // the canonical key is strongly referenced now...
        lock = locks.get(canonical).lock; // ...so this is guaranteed not to return null
        // ... but the key must be kept strongly referenced after this method returns,
        // so wrap it in the Lock implementation, which a thread of course needs
        // to be able to synchronize. This enforces a thread to have a strong reference
        // to the key, while it isn't aware of it (as this method declares to return a 
        // Lock rather than a ParameterLock).
        return lock;               
    }
    

 }