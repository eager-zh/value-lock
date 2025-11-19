package com.github.valuelock.test.tc.rw.interrupt;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class ReadInterruptedVsWriteTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private ReadValueLock<String> readLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(writeLock);
		waitForTick(1);
		waitForTick(2);
		waitForTick(3);
		assertExclusiveLocking();
		unlock(writeLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		try {
			lockInterruptibly(readLock);
			Assert.fail("Should be interrupted");
		} catch (InterruptedException e) {
		}
	}

	public void thread3() throws InterruptedException {
		waitForTick(2);
		getThread(2).interrupt();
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
