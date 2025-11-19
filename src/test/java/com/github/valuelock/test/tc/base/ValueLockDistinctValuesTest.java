package com.github.valuelock.test.tc.base;

import java.util.concurrent.locks.Lock;

import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockSharedTest;

public class ValueLockDistinctValuesTest extends ReentrantValueLockSharedTest {

	private Lock lock;

	private Lock anotherLock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
		anotherLock = valueLock.getLock(ANOTHER_VALUE);
	}

	public void thread1() throws InterruptedException {
		lock(lock);
		waitForTick(1);
		waitForTick(2);
		super.assertSharedLockingDistinct();
		waitForTick(3);
		unlock(lock);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(anotherLock);
		waitForTick(2);
		super.assertSharedLockingDistinct();
		waitForTick(3);
		unlock(anotherLock);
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