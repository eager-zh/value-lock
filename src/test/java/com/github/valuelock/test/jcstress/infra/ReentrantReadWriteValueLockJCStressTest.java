package com.github.valuelock.test.jcstress.infra;

import com.github.valuelock.ReentrantReadWriteValueLock;

/**
 * A JUnit wrapper around JCStress test, which deals with
 * {@link ReentrantReadWriteValueLock}s.
 */
public abstract class ReentrantReadWriteValueLockJCStressTest extends LockJCStressTest {

	protected final ReentrantReadWriteValueLock<String> valueLock = new ReentrantReadWriteValueLock<>();

}
