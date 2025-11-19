package com.github.valuelock.test.jcstress.simple;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(id = { "1, 2", "2, 1" }, expect = Expect.ACCEPTABLE, desc = "Both threads acquired a lock consecutively")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN, desc = "Both threads acquired a lock simultaneously")
@State
public class ValueLockTest extends SimpleValueLockJCStressTest {

	private int v;

	@Actor
	public void actor1(II_Result r) {
		lock.lock(VALUE);
		try {
			r.r1 = ++v;
		} finally {
			lock.unlock(VALUE);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		lock.lock(VALUE);
		try {
			r.r2 = ++v;
		} finally {
			lock.unlock(VALUE);
		}
	}

	@Actor
	public void actor3(II_Result r) {
		lock.lock(VALUE);
		try {
		} finally {
			lock.unlock(VALUE);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}