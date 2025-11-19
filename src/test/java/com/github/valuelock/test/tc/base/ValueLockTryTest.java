package com.github.valuelock.test.tc.base;

import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockExclusivelyTest;

public class ValueLockTryTest extends ReentrantValueLockExclusivelyTest {

	private Lock lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
	}

	public void thread1() {
		Assert.assertTrue(tryLock(lock));
		waitForTick(1);
		assertExclusiveLocking();
		waitForTick(2);
		unlock(lock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		Assert.assertFalse(tryLock(lock));
	}

	@Override
	public void finish() {
		super.finish();
		assertTick(2);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}