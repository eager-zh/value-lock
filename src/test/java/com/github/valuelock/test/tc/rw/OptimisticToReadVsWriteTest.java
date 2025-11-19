package com.github.valuelock.test.tc.rw;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class OptimisticToReadVsWriteTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private OptimisticValueLock<String> optimisticLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		optimisticLock = valueLock.optimisticLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(optimisticLock);
		Assert.assertTrue(optimisticLock.validate());
		optimisticLock.upgradeToRead();
		waitForTick(1);
		assertExclusiveLocking();
		unlock(optimisticLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(writeLock);
		assertExclusiveLocking();
		unlock(writeLock);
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