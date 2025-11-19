package com.github.valuelock.test.jcstress.base.unsync;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.ReentrantValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "false" }, expect = Expect.ACCEPTABLE, desc = "Current thread didn't acquire a lock")
@State
public class HeldByCurrentThreadTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);
	private final ReentrantValueLock<String> reentrantValueLock = (ReentrantValueLock<String>) valueLock;

	@Actor
	public void actor0(Z_Result r) {
		r.r1 = reentrantValueLock.isHeldByCurrentThread(VALUE);
	}

	@Actor
	public void actor1() {
		lock(lock);
		unlock(lock);
	}

	@Actor
	public void actor2() {
		lock(lock);
		unlock(lock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}