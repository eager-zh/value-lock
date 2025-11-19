package com.github.valuelock.test.tc.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class OptimisticReadTest extends ReentrantReadWriteValueLockSharedTest {

	private OptimisticValueLock<String> optimisticLock;

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		optimisticLock = valueLock.optimisticLock(VALUE);
		readLock = valueLock.readLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(readLock);
		waitForTick(1);
		waitForTick(2);
		super.assertSharedLocking();
		waitForTick(3);
		unlock(readLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		Assert.assertTrue(super.tryLock(optimisticLock, 50L, TimeUnit.MILLISECONDS));
		waitForTick(2);
		Assert.assertTrue(optimisticLock.validate());
		super.assertSharedLocking();
		waitForTick(3);
		unlock(optimisticLock);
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