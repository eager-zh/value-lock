package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class WriteReadTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private ReadValueLock<String> readLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
		super.setTrace(true);
	}

	public void thread1() throws InterruptedException {
		lock(writeLock);
		waitForTick(1);
		assertExclusiveLocking();
		unlock(writeLock);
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
		// TestFramework.runManyTimes(this, 200);
		super.test();
	}

}