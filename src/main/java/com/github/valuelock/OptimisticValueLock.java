package com.github.valuelock;

import java.util.concurrent.locks.Lock;

/**
 * Value {@link Lock} that implements Optimistic strategy:
 * <ul>
 * <li>This kind of lock can be shared with arbitrary number of
 * {@link ReadValueLock}s and other Optimistic locks.</li>
 * <li>Optimistic lock cannot be acquired if {@link WriteValueLock} is acquired.
 * <li>Holding a Optimistic lock does not prevent {@link WriteValueLock} to be
 * acquired for the same value, in that case the Optimistic lock becomes
 * invalidated, see {@link #validate()} method.
 * </ul>
 * 
 * Additionally the Optimistic lock can be upgraded to {@link ReadValueLock} or
 * {@link WriteValueLock}.
 * 
 * @see ReadValueLock
 * @see WriteValueLock
 * @see ReadWriteValueLockFactory
 * @see ReentrantReadWriteValueLock
 * 
 * @param <T> type of value
 * 
 */
public interface OptimisticValueLock<T> extends Lock {

	/**
	 * Upgrades from Optimistic lock to {@link ReadValueLock}.
	 * 
	 * @return {@link ReadValueLock} instance or {@code null} if upgrading is
	 *         impossible
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Optimistic
	 */
	ReadValueLock<T> upgradeToRead();

	/**
	 * Upgrades from Optimistic lock to Write
	 * 
	 * @return {@link WriteValueLock} instance or {@code null} if upgrading is
	 *         impossible
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Optimistic
	 */
	WriteValueLock<T> upgradeToWrite();

	/**
	 * Informs whether the Optimistic lock was invalidated, i.e. a
	 * {@link WriteValueLock} acquired after the Optimistic lock acquired.
	 * 
	 * @return {@code false} if the Optimistic lock was invalidated, otherwise
	 *         {@code true}
	 */
	boolean validate();

}
