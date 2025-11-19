package com.github.valuelock.test.jcstress.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "1, 2", "2, 1" }, expect = Expect.ACCEPTABLE, desc = "Both threads acquired lock consecutively")
@Outcome(id = { "1, 3", "3, 1" }, expect = Expect.FORBIDDEN, desc = "Only one thread acquired lock")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN, desc = "Both threads hold the same lock simultaneously")
@State
public class WriteVsWriteTimingTryTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> lock = valueLock.writeLock(VALUE);

	private int v;

	@Actor
	public void actor1(II_Result r) {
		boolean locked = false;
		try {
			if (locked = tryLock(lock, 1, TimeUnit.SECONDS))
				r.r1 = ++v;
			else
				r.r1 = 3;
		} catch (InterruptedException e) {
			r.r1 = 100;
		} finally {
			if (locked)
				unlock(lock);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		boolean locked = false;
		try {
			if (locked = tryLock(lock, 1, TimeUnit.SECONDS))
				r.r2 = ++v;
			else
				r.r2 = 3;
		} catch (InterruptedException e) {
			r.r2 = 100;
		} finally {
			if (locked)
				unlock(lock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}