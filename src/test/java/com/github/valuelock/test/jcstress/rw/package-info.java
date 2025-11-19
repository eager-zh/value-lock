/**
 * JCStress-based JUnit-wrapped tests of
 * {@link com.github.valuelock.ReentrantReadWriteValueLock
 * ReentrantReadWriteValueLock}, in particular, a {@code lock} method of
 * {@link com.github.valuelock.ReadValueLock
 * ReadValueLock},
 * {@link com.github.valuelock.OptimisticValueLock
 * OptimisticValueLock}, and
 * {@link com.github.valuelock.WriteValueLock
 * WriteValueLock}.
 * 
 * <p/>{@code try-finally} blocks are unnecessary in most if not all cases,
 * as no code inside of these blocks is supposed to cause an exception,
 * that could be treated anyhow else but a complete test failure, 
 * but included to enforce best coding practices.
 */
package com.github.valuelock.test.jcstress.rw;