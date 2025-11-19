package com.github.valuelock.test.jcstress.rw.unsync;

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
@Outcome(id = { "false" }, expect = Expect.ACCEPTABLE, desc = "Current thread didn't acquire a lock")
@State
public class HeldByCurrentThreadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final Lock writeLock = valueLock.writeLock(VALUE);

	@Actor
	public void actor0(Z_Result r) {
		r.r1 = valueLock.isHeldByCurrentThread(VALUE);
	}

	@Actor
	public void actor1() {
		lock(writeLock);
		unlock(writeLock);
	}

	@Actor
	public void actor2() {
		lock(writeLock);
		unlock(writeLock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}