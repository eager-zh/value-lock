package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class ReadToWriteVsReadTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private ReadValueLock<String> readToWriteLock;

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		readToWriteLock = valueLock.readLock(VALUE);
		readLock = valueLock.readLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(readToWriteLock);
		readToWriteLock.upgrade();
		waitForTick(1);
		assertExclusiveLocking();
		unlock(readToWriteLock);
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