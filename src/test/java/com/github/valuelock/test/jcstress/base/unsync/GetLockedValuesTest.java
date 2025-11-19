package com.github.valuelock.test.jcstress.base.unsync;

import java.util.List;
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
@Outcome(id = { "500" }, expect = Expect.FORBIDDEN, desc = "More than one thread acquired a lock")
@Outcome(id = { "501" }, expect = Expect.FORBIDDEN, desc = "Unexpected value is locked by a thread")
@State
public class GetLockedValuesTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);
	private final ReentrantValueLock<String> reentrantValueLock = (ReentrantValueLock<String>) valueLock;

	@Actor
	public void actor0(I_Result r) {
		final List<String> lockedValues = reentrantValueLock.getLockedValues();
		r.r1 = lockedValues.size();
		if (r.r1 > 1) {
			r.r1 = 500;
		}
		if (r.r1 == 1 && !lockedValues.iterator().next().equals(VALUE)) {
			r.r1 = 501;
		}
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