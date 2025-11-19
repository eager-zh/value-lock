package com.github.valuelock.test.jcstress.rw;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "1, 2", "2, 1" }, expect = Expect.ACCEPTABLE, desc = "Two Write locks acquired consecutively")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN, desc = "Two Write locks acquired simultaneously")
@State
public class WriteVsWriteTest extends ReentrantReadWriteValueLockJCStressTest {

	private int v;

	private final Lock writeLock = valueLock.writeLock(VALUE);

	@Actor
	public void actor1(II_Result r) {
		lock(writeLock);
		try {
			r.r1 = ++v;
		} finally {
			unlock(writeLock);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		lock(writeLock);
		try {
			r.r2 = ++v;
		} finally {
			unlock(writeLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}