package com.github.valuelock.test.tc.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class WriteVsOptimisticTest extends ReentrantReadWriteValueLockSharedTest {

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
		waitForTick(1);
		waitForTick(2);
		super.assertSharedLocking();
		Assert.assertFalse(optimisticLock.validate());
		waitForTick(3);
		unlock(optimisticLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		Assert.assertTrue(tryLock(writeLock, 50L, TimeUnit.MILLISECONDS));
		waitForTick(2);
		super.assertSharedLocking();
		waitForTick(3);
		unlock(writeLock);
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
