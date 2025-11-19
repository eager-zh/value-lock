package com.github.valuelock.test.tc.base;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockExclusivelyTest;

public class ValueLockTimingTryInterruptedTest extends ReentrantValueLockExclusivelyTest {

	private Lock lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(lock);
		waitForTick(1);
		waitForTick(2);
		waitForTick(3);
		assertExclusiveLocking();
		unlock(lock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		try {
			tryLock(lock, 5L, TimeUnit.SECONDS);
			Assert.fail("Should be interrupted");
		} catch (InterruptedException e) {
		}
	}

	public void thread3() throws InterruptedException {
		waitForTick(2);
		getThread(2).interrupt();
	}

	@Override
	public void finish() {
		super.finish();
		assertTick(3);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}