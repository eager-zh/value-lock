package com.github.valuelock.test.jcstress.simple;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

@JCStressTest
@Outcome(id = { "1, 2", "2, 1" }, 	expect = Expect.ACCEPTABLE, desc = "Both threads tried to acquire a lock and succeeded consecutively")
@Outcome(id = { "1, 3", "3, 1" }, 	expect = Expect.ACCEPTABLE, desc = "Both threads tried to acquire a lock and only one succeeded")
@Outcome(id = "1, 1", 				expect = Expect.FORBIDDEN, desc = "Both threads tried to acquire a lock and succeeded simultaneously")
@State
public class ValueLockTryTest extends SimpleValueLockJCStressTest {

	private int v;

	@Actor
	public void actor1(II_Result r) {
		boolean locked = false;
		try {
			if (locked = lock.tryLock(VALUE))
				r.r1 = ++v;
			else
				r.r1 = 3;
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		} finally {
			if (locked)
				lock.unlock(VALUE);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		boolean locked = false;
		try {
			if (locked = lock.tryLock(VALUE))
				r.r2 = ++v;
			else
				r.r2 = 3;
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		} finally {
			if (locked)
				lock.unlock(VALUE);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}