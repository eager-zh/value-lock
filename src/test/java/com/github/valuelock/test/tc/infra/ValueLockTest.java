package com.github.valuelock.test.tc.infra;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

import edu.umd.cs.mtc.MultithreadedTestCase;
import edu.umd.cs.mtc.TestFramework;

public abstract class ValueLockTest extends MultithreadedTestCase {

	protected static final String VALUE = "VALUE";

	protected static final String ANOTHER_VALUE = "ANOTHER_VALUE";

	protected abstract void registerLock(boolean b);

	private boolean disableTicking;

	protected void lock(Lock lock) {
		lock.lock();
		registerLock(true);
	}

	protected void lockInterruptibly(Lock lock) throws InterruptedException {
		lock.lockInterruptibly();
		registerLock(true);
	}

	protected boolean tryLock(Lock lock) {
		if (lock.tryLock()) {
			registerLock(true);
			return true;
		} else {
			return false;
		}
	}

	protected boolean tryLock(Lock lock, long time, TimeUnit unit) throws InterruptedException {
		if (lock.tryLock(time, unit)) {
			registerLock(true);
			return true;
		} else {
			return false;
		}
	}

	protected void unlock(Lock lock) {
		registerLock(false);
		lock.unlock();
	}

	@Override
	public void initialize() {
		super.initialize();
		super.setTrace(false);
	}

	protected void test() throws Throwable {
		TestFramework.runManyTimes(this, 20);
	}

	@Override
	public void waitForTick(int c) {
		if (!disableTicking) {
			super.waitForTick(c);
		}
	}

	/**
	 * Allows to debug a test in a debugger without worrying about "No progress"
	 * terminal error and waiting on ticks. See also {@link #waitForTick()}
	 */
	protected void enableDebugMode() {
		TestFramework.setGlobalRunLimit(Integer.MAX_VALUE);
		freezeClock();
		disableTicking = true;
	}

}
