package com.github.valuelock.test.tc.rw.hardtry;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class WriteVsReadTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private OptimisticValueLock<String> optimisticLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		optimisticLock = valueLock.optimisticLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
	}

	public void thread1() {
		Assert.assertTrue(tryLock(writeLock));
		waitForTick(1);
		waitForTick(2);
		assertExclusiveLocking();
		unlock(writeLock);
	}

	public void thread2() {
		waitForTick(1);
		Assert.assertFalse(tryLock(optimisticLock));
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