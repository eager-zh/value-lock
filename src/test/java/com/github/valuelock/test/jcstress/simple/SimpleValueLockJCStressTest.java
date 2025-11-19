package com.github.valuelock.test.jcstress.simple;

import com.github.valuelock.SimpleValueLock;
import com.github.valuelock.test.jcstress.infra.LockJCStressTest;

public class SimpleValueLockJCStressTest extends LockJCStressTest {

	protected final SimpleValueLock<String> lock = new SimpleValueLock<>();
	
}
