package com.github.valuelock.test.jcstress.simple;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;

@JCStressTest
@Outcome(id = "true", expect = Expect.ACCEPTABLE, desc = "Two threads simultaneously acquire distinct values locks")
@State
@ConcurrentAcquirer
public class ValueLockDistinctValuesTest extends SimpleValueLockJCStressTest {

	@Actor
	public void actor1(Z_Result r) {
		lock.lock(VALUE);
		try {
			awaitSharedAccess(r);
		} finally {
			lock.unlock(VALUE);
		}
	}

	@Actor
	public void actor2(Z_Result r) {
		lock.lock(ANOTHER_VALUE);
		try {
			awaitSharedAccess(r);
		} finally {
			lock.unlock(ANOTHER_VALUE);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}