package com.github.valuelock.test.jcstress.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "1, 2", "2, 1" }, expect = Expect.ACCEPTABLE, desc = "Read and Write locks acquired consecutively")
@Outcome(id = { "1, 3", "3, 1" }, expect = Expect.FORBIDDEN, desc = "Only one lock acquired")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN, desc = "Read and Write locks acquired simultaneously")
@State
public class ReadVsWriteTimingTryTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private int v;

	@Actor
	public void actor1(II_Result r) {
		boolean locked = false;
		try {
			if (locked = tryLock(writeLock, 1, TimeUnit.SECONDS))
				r.r1 = ++v;
			else
				r.r1 = 3;
		} catch (InterruptedException e) {
			r.r1 = 100;
		} finally {
			if (locked)
				unlock(writeLock);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		boolean locked = false;
		try {
			if (locked = tryLock(readLock, 1, TimeUnit.SECONDS))
				r.r2 = ++v;
			else
				r.r2 = 3;
		} catch (InterruptedException e) {
			r.r2 = 100;
		} finally {
			if (locked)
				unlock(readLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}