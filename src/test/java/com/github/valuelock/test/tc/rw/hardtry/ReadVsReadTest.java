package com.github.valuelock.test.tc.rw.hardtry;

import org.junit.Assert;
import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class ReadVsReadTest extends ReentrantReadWriteValueLockSharedTest {

	private ReadValueLock<String> readLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
	}

	public void thread1() {
		Assert.assertTrue(tryLock(readLock));
		waitForTick(1);
		assertSharedLocking();
		waitForTick(2);
		unlock(readLock);
	}

	public void thread2() {
		Assert.assertTrue(tryLock(readLock));
		waitForTick(1);
		assertSharedLocking();
		waitForTick(2);
		unlock(readLock);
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