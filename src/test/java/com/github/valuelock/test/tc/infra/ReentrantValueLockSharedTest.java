package com.github.valuelock.test.tc.infra;

import java.util.Arrays;
import java.util.List;

import com.github.valuelock.ReentrantValueLock;

public abstract class ReentrantValueLockSharedTest extends ValueLockSharedTest {

	protected final ReentrantValueLock<String> valueLock = new ReentrantValueLock<>();

	@Override
	protected List<Thread> getOwners(String value) {
		return Arrays.asList(valueLock.getOwner(value));
	}

}