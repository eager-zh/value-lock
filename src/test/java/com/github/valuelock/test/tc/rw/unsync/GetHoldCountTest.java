package com.github.valuelock.test.tc.rw.unsync;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class GetHoldCountTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private WriteValueLock<String> lock;

	private volatile Thread thread2;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		Assert.assertEquals(1, valueLock.getHoldCount(VALUE, thread2));
		Assert.assertEquals(0, valueLock.getHoldCount(VALUE, Thread.currentThread()));
		waitForTick(2);
	}

	public void thread2() throws InterruptedException {
		thread2 = Thread.currentThread();
		lock(lock);
		waitForTick(1);
		Assert.assertEquals(1, valueLock.getHoldCount(VALUE, Thread.currentThread()));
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