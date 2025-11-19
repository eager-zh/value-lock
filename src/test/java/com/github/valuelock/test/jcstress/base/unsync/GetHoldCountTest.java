package com.github.valuelock.test.jcstress.base.unsync;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

import com.github.valuelock.ReentrantValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "0" }, expect = Expect.ACCEPTABLE, desc = "No threads acquired a lock")
@Outcome(id = { "1", "2" }, expect = Expect.ACCEPTABLE, desc = "Some thread acquired a lock")
@Outcome(id = { "500" }, expect = Expect.FORBIDDEN, desc = "Current thread didn't acquire a lock")
@State
public class GetHoldCountTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);
	private final ReentrantValueLock<String> reentrantValueLock = (ReentrantValueLock<String>) valueLock;

	private volatile Thread actor1;

	private volatile Thread actor2;

	@Actor
	public void actor0(I_Result r) {
		r.r1 += reentrantValueLock.getHoldCount(VALUE, actor1);
		r.r1 += reentrantValueLock.getHoldCount(VALUE, actor2);
		if (reentrantValueLock.getHoldCount(VALUE, Thread.currentThread()) != 0) {
			r.r1 = 500;
		}
	}

	@Actor
	public void actor1() {
		actor1 = Thread.currentThread();
		lock(lock);
		unlock(lock);
	}

	@Actor
	public void actor2() {
		actor2 = Thread.currentThread();
		lock(lock);
		unlock(lock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}