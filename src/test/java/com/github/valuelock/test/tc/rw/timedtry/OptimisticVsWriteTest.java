package com.github.valuelock.test.tc.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class OptimisticVsWriteTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private OptimisticValueLock<String> optimisticLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		optimisticLock = valueLock.optimisticLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
	}

	public void thread1() {
		lock(writeLock);
		waitForTick(1);
		try {
			Thread.sleep(30);
		} catch (InterruptedException e) {
			Assert.fail("InterruptedException");
		}
		assertExclusiveLocking();
		unlock(writeLock);
	}

	public void thread2() {
		waitForTick(1);
		try {
			Assert.assertFalse(super.tryLock(optimisticLock));
			super.freezeClock();
			Assert.assertTrue(super.tryLock(optimisticLock, 50L, TimeUnit.MILLISECONDS));
			assertExclusiveLocking();
			super.unfreezeClock();
			unlock(optimisticLock);
		} catch (InterruptedException e) {
			Assert.fail("Interruption should not happen");
		}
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