package com.github.valuelock.test.tc.rw;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class OptimisticToWriteVsReadTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private OptimisticValueLock<String> optimisticLock;

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		optimisticLock = valueLock.optimisticLock(VALUE);
		readLock = valueLock.readLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(optimisticLock);
		Assert.assertTrue(optimisticLock.validate());
		optimisticLock.upgradeToWrite();
		waitForTick(1);
		assertExclusiveLocking();
		unlock(optimisticLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(readLock);
		assertExclusiveLocking();
		unlock(readLock);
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