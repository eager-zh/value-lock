package com.github.valuelock.test.tc.base.unsync;

import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockExclusivelyTest;

public class GetOwnerTest extends ReentrantValueLockExclusivelyTest {

	private Lock lock;

	private volatile Thread thread2;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		Assert.assertEquals(thread2, valueLock.getOwner(VALUE));
		waitForTick(2);
	}

	public void thread2() throws InterruptedException {
		thread2 = Thread.currentThread();
		lock(lock);
		waitForTick(1);
		Assert.assertEquals(Thread.currentThread(), valueLock.getOwner(VALUE));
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