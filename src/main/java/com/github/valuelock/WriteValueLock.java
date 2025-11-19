package com.github.valuelock;

import java.util.concurrent.locks.Lock;

/**
 * Value {@link Lock} that implements Write strategy:
 * <ul>
 * <li>This kind of lock cannot be shared with other Write locks or
 * {@link ReadValueLock}s.</li>
 * <li>{@link OptimisticValueLock} cannot be acquired after Write lock is
 * acquired.
 * <li>Write lock can be acquired after {@link OptimisticValueLock} is acquired,
 * in that case the Optimistic lock becomes invalidated, see
 * {@link OptimisticValueLock#validate()} method.
 * </ul>
 * 
 * Additionally the Write lock can be downgraded to {@link ReadValueLock} or
 * {@link OptimisticValueLock}.
 * 
 * @see ReadValueLock
 * @see WriteValueLock
 * @see OptimisticValueLock
 * @see ReentrantReadWriteValueLock
 * 
 * @param <T> type of value
 * 
 */
public interface WriteValueLock<T> extends Lock {

	/**
	 * Downgrades from Write lock to {@link ReadValueLock}.
	 * 
	 * @return {@link ReadValueLock} instance
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Write lock
	 */
	ReadValueLock<T> downgradeToRead();

	/**
	 * Downgrades from Write to Optimistic
	 * 
	 * @return {@link OptimisticValueLock} instance
	 * @throws IllegalMonitorStateException if current thread does not hold a lock
	 *         on this value or current lock is not Write lock
	 */
	OptimisticValueLock<T> downgradeToOptimistic();

}
