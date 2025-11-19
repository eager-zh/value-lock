/**
 * JCStress-based JUnit-wrapped tests of
 * {@link com.github.valuelock.ReentrantReadWriteValueLock
 * ReentrantReadWriteValueLock}, in particular, a timed {@code tryLock} method of
 * {@link com.github.valuelock.ReadValueLock
 * ReadValueLock},
 * {@link com.github.valuelock.OptimisticValueLock
 * OptimisticValueLock}, and
 * {@link com.github.valuelock.WriteValueLock
 * WriteValueLock}.
 * 
 * @see com.github.valuelock.test.jcstress.base
 */
package com.github.valuelock.test.jcstress.rw.timedtry;