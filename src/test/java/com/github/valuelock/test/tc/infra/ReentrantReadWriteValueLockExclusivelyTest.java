package com.github.valuelock.test.tc.infra;

import java.util.List;

import com.github.valuelock.ReentrantReadWriteValueLock;

public abstract class ReentrantReadWriteValueLockExclusivelyTest extends ValueLockExclisivelyTest {

	protected final ReentrantReadWriteValueLock<String> valueLock = new ReentrantReadWriteValueLock<>();

	@Override
	protected List<Thread> getOwners(String value) {
		return valueLock.getOwners(value);
	}

	@Override
	protected boolean hasLockedValues() {
		return !valueLock.getLockedValues().isEmpty();
	}

}