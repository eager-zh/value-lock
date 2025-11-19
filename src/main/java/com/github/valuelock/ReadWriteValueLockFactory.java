package com.github.valuelock;

/**
 * A factory that produces Read, Write, and Optimistic value locks for a certain {@code value} of type T.
 *
 * @see OptimisticValueLock
 * @see WriteValueLock
 * @see ReadValueLock
 * @see ReentrantReadWriteValueLock
 * 
 * @param <T> type of value
 */
public interface ReadWriteValueLockFactory<T> {

	/**
	 * @param value
	 * @return {@link ReadValueLock} instance for a given {@code value}
	 */
	ReadValueLock<T> readLock(T value);

	/**
	 * @param value
	 * @return {@link WriteValueLock} instance for a given {@code value}
	 */
	WriteValueLock<T> writeLock(T value);

	/**
	 * @param value
	 * @return {@link OptimisticValueLock} instance for a given {@code value}
	 */
	OptimisticValueLock<T> optimisticLock(T value);

}
