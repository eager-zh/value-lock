package com.github.valuelock.test.jcstress.rw.hardtry;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true", expect = Expect.ACCEPTABLE, desc = "Two Read locks acquired simultaneously")
@State
@ConcurrentAcquirer
public class ReadVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private volatile boolean readLockAcquired;

	@Actor
	public void actor1(Z_Result r) {
		while (!readLockAcquired)
			;
		final boolean locked = tryLock(readLock);
		try {
			awaitSharedAccess(r);
		} finally {
			if (locked) {
				unlock(readLock);
			}
		}
	}

	@Actor
	public void actor2(Z_Result r) {
		lock(readLock);
		readLockAcquired = true;
		try {
			awaitSharedAccess(r);
		} finally {
			unlock(readLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}