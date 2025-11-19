package com.github.valuelock.test.jcstress.rw.hardtry;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "false", expect = Expect.ACCEPTABLE, desc = "Write lock failed while another Write lock acquired")
@State
public class WriteVsWriteTest extends ReentrantReadWriteValueLockJCStressTest {

	private final Lock writeLock = valueLock.writeLock(VALUE);

	private volatile boolean locked;

	private volatile Boolean attemptToLockSucceded;

	@Actor
	public void actor1(Z_Result r) {
		while (!locked)
			;
		try {
			r.r1 = attemptToLockSucceded = tryLock(writeLock);
		} finally {
			if (attemptToLockSucceded) {
				unlock(writeLock);
			}
		}
	}

	@Actor
	public void actor2() {
		lock(writeLock);
		locked = true;
		try {
			while (attemptToLockSucceded == null)
				;
		} finally {
			unlock(writeLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}