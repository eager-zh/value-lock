package com.github.valuelock;

import java.util.concurrent.locks.Lock;

/**
 * Value {@link Lock} that implements Read strategy:
 * <ul>
 * <li>This kind of lock can be shared with arbitrary number of other Read locks
 * and {@link OptimisticValueLock}s.</li>
 * <li>Read lock cannot be acquired if a {@link WriteValueLock} is acquired.
 * </ul>
 * 
 * Additionally the Read lock can be upgraded to {@link WriteValueLock} and
 * downgraded to {@link OptimisticValueLock}.
 * 
 * @see OptimisticValueLock
 * @see WriteValueLock
 * @see ReadWriteValueLockFactory
 * @see ReentrantReadWriteValueLock
 * 
 * @param <T> type of value
 * 
 */
public interface ReadValueLock<T> extends Lock {

	/**
	 * Upgrades from Read lock to {@link WriteValueLock}.
	 * 
	 * @return {@link WriteValueLock} instance or {@code null} if upgrading is
	 *         impossible
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Read
	 */
	WriteValueLock<T> upgrade();

	/**
	 * Downgrades from Read lock to Optimistic
	 * 
	 * @return {@link OptimisticValueLock} instance
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Read
	 */
	OptimisticValueLock<T> downgrade();

}
