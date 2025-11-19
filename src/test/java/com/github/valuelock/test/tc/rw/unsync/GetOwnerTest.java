package com.github.valuelock.test.tc.rw.unsync;

import java.util.List;
import java.util.concurrent.locks.Lock;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class GetOwnerTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private Lock lock;

	private volatile Thread thread2;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		final List<Thread> owners = valueLock.getOwners(VALUE);
		Assert.assertEquals(1, owners.size());
		Assert.assertEquals(thread2, owners.get(0));
		waitForTick(2);
	}

	public void thread2() throws InterruptedException {
		thread2 = Thread.currentThread();
		lock(lock);
		waitForTick(1);
		final List<Thread> owners = valueLock.getOwners(VALUE);
		Assert.assertEquals(1, owners.size());
		Assert.assertEquals(Thread.currentThread(), owners.get(0));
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