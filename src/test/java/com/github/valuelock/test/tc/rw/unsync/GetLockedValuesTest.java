package com.github.valuelock.test.tc.rw.unsync;

import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class GetLockedValuesTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private Lock lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		Assert.assertEquals(1, valueLock.getLockedValues().size());
		Assert.assertEquals(VALUE, valueLock.getLockedValues().iterator().next());
		waitForTick(2);
	}

	public void thread2() throws InterruptedException {
		lock(lock);
		waitForTick(1);
		waitForTick(2);
		unlock(lock);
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