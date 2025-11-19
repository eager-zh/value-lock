/**
 * MultithreadedTC-based tests of
 * {@link com.github.valuelock.ReentrantReadWriteValueLock
 * ReentrantReadWriteValueLock}, in particular, a {@code lockInterruptibly}
 * method of {@link com.github.valuelock.ReadValueLock
 * ReadValueLock},
 * {@link com.github.valuelock.OptimisticValueLock
 * OptimisticValueLock}, and
 * {@link com.github.valuelock.WriteValueLock
 * WriteValueLock}.
 * 
 * <p/>
 * The tests do not use {@code try-finally} blocks as no code inside of these
 * blocks is supposed to cause an exception, that could be treated anyhow else
 * but a complete test failure, however the users are strongly encouraged to use
 * them in the applications of the lock.
 * 
 */
package com.github.valuelock.test.tc.rw.interrupt;