package com.github.valuelock.test.tc.infra;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Assert;

public abstract class ValueLockSharedTest extends ValueLockTest {

	private AtomicInteger locked;

	protected abstract List<Thread> getOwners(String value);

	@Override
	public void initialize() {
		super.initialize();
		locked = new AtomicInteger();
	}

	protected void assertSharedLocking() {
		List<Thread> owners = getOwners(VALUE);
		final List<Thread> threads = new ArrayList<>();
		for (int i = 1;; i++) {
			Thread thread = super.getThread(i);
			if (thread != null) {
				threads.add(thread);
			} else {
				break;
			}
		}
		Assert.assertEquals(threads.size(), locked.get());
		for (Thread owner : owners) {
			Assert.assertTrue("Unexpected owner thread " + owner.getName(), threads.remove(owner));
		}
		Assert.assertEquals("Thread(s)" + threads + " not found in owner list", 0, threads.size());
	}

	protected void assertSharedLockingDistinct() {
		List<Thread> owners = getOwners(VALUE);
		List<Thread> anotherOwners = getOwners(ANOTHER_VALUE);
		Assert.assertEquals(2, locked.get());
		Assert.assertEquals(1, owners.size());
		Assert.assertEquals(1, anotherOwners.size());
		Assert.assertFalse(owners.get(0) == anotherOwners.get(0));
	}

	@Override
	protected void registerLock(boolean lock) {
		if (lock) {
			locked.incrementAndGet();
		} else {
			locked.decrementAndGet();
		}
	}

}
