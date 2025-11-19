package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class WriteToReadVsReadTest extends ReentrantReadWriteValueLockSharedTest {

	private WriteValueLock<String> writeToReadLock;

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
		writeToReadLock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(writeToReadLock);
		waitForTick(1);
		writeToReadLock.downgradeToRead();
		waitForTick(2);
		super.assertSharedLocking();
		waitForTick(3);
		unlock(writeToReadLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(readLock);
		waitForTick(2);
		super.assertSharedLocking();
		waitForTick(3);
		unlock(readLock);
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
