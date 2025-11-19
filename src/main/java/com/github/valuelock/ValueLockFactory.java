package com.github.valuelock;

import java.util.concurrent.locks.Lock;

/**
 * A factory that produces {@link Lock} for a certain {@code value} of type T.
 *
 * @see ReentrantValueLock
 * 
 * @param <T> type of value
 */
public interface ValueLockFactory<T> {

	/**
	 * Obtains a value-specific {@link Lock} instance. 
	 * Because an implementation is supposed to <i>lock by
	 * value</i>, not by {@link Lock} <i>instance</i>, like in the case of
	 * {@link ReentrantLock}, it may  return different instances for the same {@code value}.
	 * 
	 * @param value value to lock on
	 * @return value-specific {@link Lock} instance
	 */
	Lock getLock(T value);

}
