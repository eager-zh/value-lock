package com.github.valuelock.test.jcstress.rw;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true", expect = Expect.ACCEPTABLE, desc = "Two Read locks acquire simultaneously")
@State
@ConcurrentAcquirer
public class ReadVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final Lock readLock = valueLock.readLock(VALUE);

	@Actor
	public void actor1(Z_Result r) {
		lock(readLock);
		try {
			awaitSharedAccess(r);
		} finally {
			unlock(readLock);
		}
	}

	@Actor
	public void actor2(Z_Result r) {
		lock(readLock);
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