package com.github.valuelock.test.tc.base;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockExclusivelyTest;

public class ValueLockTimingTryTest extends ReentrantValueLockExclusivelyTest {

	private Lock lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
	}

	public void thread1() {
		lock(lock);
		waitForTick(1);
		try {
			Thread.sleep(30);
		} catch (InterruptedException e) {
			Assert.fail("InterruptedException");
		}
		assertExclusiveLocking();
		unlock(lock);
	}

	public void thread2() {
		waitForTick(1);
		try {
			Assert.assertFalse(super.tryLock(lock));
			super.freezeClock();
			Assert.assertTrue(super.tryLock(lock, 50L, TimeUnit.MILLISECONDS));
			assertExclusiveLocking();
			super.unfreezeClock();
			unlock(lock);
		} catch (InterruptedException e) {
			Assert.fail("Interruption should not happen");
		}
	}

	@Override
	public void finish() {
		super.finish();
		assertTick(1);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}