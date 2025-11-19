package com.github.valuelock.test.tc.rw.hardtry;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class WriteVsWriteTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private WriteValueLock<String> lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.writeLock(VALUE);
	}

	public void thread1() {
		Assert.assertTrue(tryLock(lock));
		waitForTick(1);
		assertExclusiveLocking();
		waitForTick(2);
		unlock(lock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		Assert.assertFalse(tryLock(lock));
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