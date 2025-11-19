package com.github.valuelock.test.tc.infra;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Assert;

public abstract class ValueLockExclisivelyTest extends ValueLockTest {

	private AtomicBoolean locked;

	protected abstract List<Thread> getOwners(String value);

	protected abstract boolean hasLockedValues();

	@Override
	public void finish() {
		Assert.assertTrue(!hasLockedValues());
	}

	@Override
	public void initialize() {
		super.initialize();
		locked = new AtomicBoolean(false);
	}

	protected void registerLock(boolean locked) {
		if (locked) {
			if (!this.locked.compareAndSet(false, true)) {
				throw new IllegalStateException("Expected unlocked");
			}
		} else {
			if (!this.locked.compareAndSet(true, false)) {
				throw new IllegalStateException("Expected locked");
			}
		}
	}

	protected void assertExclusiveLocking() {
		final List<Thread> owners = getOwners(VALUE);
		Assert.assertEquals(owners.size(), 1);
		Assert.assertEquals(owners.get(0), Thread.currentThread());
	}

}
