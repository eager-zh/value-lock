package com.github.valuelock.test.tc.base;

import java.util.concurrent.locks.Lock;

import org.junit.Test;

import com.github.valuelock.test.tc.infra.ReentrantValueLockExclusivelyTest;

public class ValueLockReentrancyTest extends ReentrantValueLockExclusivelyTest {

	private Lock lock;

	@Override
	public void initialize() {
		super.initialize();
		lock = valueLock.getLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		lock.lock();
		lock.lock();
		registerLock(true);
		waitForTick(1);
		assertExclusiveLocking();
		registerLock(false);
		lock.unlock();
		lock.unlock();
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock.lock();
		lock.lock();
		registerLock(true);
		assertExclusiveLocking();
		registerLock(false);
		lock.unlock();
		lock.unlock();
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