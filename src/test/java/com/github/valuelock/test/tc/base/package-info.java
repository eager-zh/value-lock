/**
 * MultithreadedTC-based tests of 
 * {@link com.github.valuelock.ReentrantValueLock ReentrantValueLock}.
 * 
 * <p/> The tests do not use {@code try-finally} blocks 
 * as no code inside of these blocks is supposed to cause an exception,
 * that could be treated anyhow else but a complete test failure,
 * however the users are strongly encouraged to use them in the applications of the lock.
 */
package com.github.valuelock.test.tc.base;