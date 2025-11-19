/**
 * Interfaces and classes providing a framework for <i>locking by value</i>.
 * The central class is {@link ReentrantValueLock}. 
 * It provides the basic <i>locking by value</i> functionality.
 * Its method {@link ReentrantValueLock#getLock} returns for a given value an implementation of 
 * {@link java.util.concurrent.locks.Lock}, which behavior is equivalent 
 * to its implementation in {@link java.util.concurrent.locks.ReentrantLock} in terms of 
 * basic locking logic, reentrancy, and thread ownership.
 * 
 * <p/>{@link ReentrantReadWriteValueLock} implements Read/Write/Optimistic strategies, 
 * applying the ideas of {@link java.util.concurrent.locks.StampedLock}
 * to  <i>locking by value</i> domain.
 * Its methods {@link ReentrantReadWriteValueLock#writeLock writeLock}, 
 * {@link ReentrantReadWriteValueLock#readLock readLock}, and 
 * {@link ReentrantReadWriteValueLock#optimisticLock optimisticLock} return for a given value 
 * the implementations of the correspondent subinterfaces of {@link java.util.concurrent.locks.Lock}:
 * {@link WriteValueLock}, {@link ReadValueLock}, and {@link OptimisticValueLock}. 
 * These subinterfaces declare the contracts for Read/Write/Optimistic locks upgrading and downgrading, 
 * in addition {@link OptimisticValueLock} provides a way 
 * for Optimistic locks {@linkplain OptimisticValueLock#validate() validation}. 
 * 
 * <p/>Finally, {@link SimpleValueLock} provides a lightweight version of {@link ReentrantValueLock}, 
 * which does not support the concepts of reentrancy, and thread ownership; it does not implement or provide 
 * an implementation of {@link java.util.concurrent.locks.Lock Lock} interface.
 * Relieved of that kind of obligations 
 * {@link ReentrantValueLock} has, {@link SimpleValueLock} offers a little bit more efficient memory usage.
 *
 */
package com.github.valuelock;