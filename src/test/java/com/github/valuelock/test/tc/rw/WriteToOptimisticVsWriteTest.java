package com.github.valuelock.test.tc.rw;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class WriteToOptimisticVsWriteTest extends ReentrantReadWriteValueLockSharedTest {

	private WriteValueLock<String> writeToOptimisticLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		writeLock = valueLock.writeLock(VALUE);
		writeToOptimisticLock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(writeToOptimisticLock);
		waitForTick(1);
		OptimisticValueLock<String> optimisticLock = writeToOptimisticLock.downgradeToOptimistic();
		waitForTick(2);
		super.assertSharedLocking();
		Assert.assertFalse(optimisticLock.validate());
		waitForTick(3);
		unlock(writeToOptimisticLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(writeLock);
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
