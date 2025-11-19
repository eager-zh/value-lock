package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class ReadReadTest extends ReentrantReadWriteValueLockSharedTest {

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		lock(readLock);
		waitForTick(2);
		assertSharedLocking();
		waitForTick(3);
		unlock(readLock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(readLock);
		waitForTick(2);
		assertSharedLocking();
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