package com.github.valuelock.test.tc.rw;

import org.junit.Test;

import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.tc.infra.ReentrantReadWriteValueLockSharedTest;

public class DistinctWriteTest extends ReentrantReadWriteValueLockSharedTest {

	private WriteValueLock<String> writeValue1;

	private WriteValueLock<String> writeValue2;

	@Override
	public void initialize() {
		super.initialize();
		writeValue1 = valueLock.writeLock(VALUE);
		writeValue2 = valueLock.writeLock(ANOTHER_VALUE);
	}

	public void thread1() throws InterruptedException {
		waitForTick(1);
		lock(writeValue1);
		waitForTick(2);
		assertSharedLockingDistinct();
		waitForTick(3);
		unlock(writeValue1);
	}

	public void thread2() throws InterruptedException {
		waitForTick(1);
		lock(writeValue2);
		waitForTick(2);
		assertSharedLockingDistinct();
		waitForTick(3);
		unlock(writeValue2);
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