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
@Outcome(id = { "1" }, expect = Expect.ACCEPTABLE, desc = "One thread acquired a lock")
@Outcome(id = { "501" }, expect = Expect.FORBIDDEN, desc = "Unexpected thread acquired a lock")
@State
public class GetOwnersTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);
	private final ReentrantValueLock<String> reentrantValueLock = (ReentrantValueLock<String>) valueLock;

	private volatile Thread actor1;

	private volatile Thread actor2;

	@Actor
	public void actor0(I_Result r) {
		final Thread owner = reentrantValueLock.getOwner(VALUE);
		r.r1 = owner == null ? 0 : 1;
		if (owner != null && owner != actor1 && owner != actor2) {
			r.r1 = 501;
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