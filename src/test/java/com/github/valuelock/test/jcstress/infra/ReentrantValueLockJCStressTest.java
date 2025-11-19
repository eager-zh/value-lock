package com.github.valuelock.test.jcstress.infra;

import com.github.valuelock.ReentrantValueLock;
import com.github.valuelock.ValueLockFactory;

/**
 * A JUnit wrapper around JCStress test, which deals with
 * {@link ReentrantValueLock}s.
 */
public abstract class ReentrantValueLockJCStressTest extends LockJCStressTest {

	protected final ValueLockFactory<String> valueLock = new ReentrantValueLock<>(); 

}
