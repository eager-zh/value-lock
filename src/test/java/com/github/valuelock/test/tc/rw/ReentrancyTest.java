package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockExclusivelyTest;

public class ReentrancyTest extends ReentrantReadWriteValueLockExclusivelyTest {

	private ReadValueLock<String> readLock;

	private WriteValueLock<String> writeLock;

	@Override
	public void initialize() {
		super.initialize();
		readLock = valueLock.readLock(VALUE);
		writeLock = valueLock.writeLock(VALUE);
	}

	public void thread1() throws InterruptedException {
		readLock.lock();
		readLock.lock();
		registerLock(true);
		waitForTick(1);
		assertExclusiveLocking();
		registerLock(false);
		readLock.unlock();
		readLock.unlock();
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		writeLock.lock();
		writeLock.lock();
		registerLock(true);
		assertExclusiveLocking();
		registerLock(false);
		writeLock.unlock();
		writeLock.unlock();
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