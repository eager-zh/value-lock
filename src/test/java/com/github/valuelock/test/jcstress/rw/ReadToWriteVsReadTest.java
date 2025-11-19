package com.github.valuelock.test.jcstress.rw;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "3, 2", expect = Expect.ACCEPTABLE, desc = "Two Read locks acquired consecutively after one upgraded to Write")
@Outcome(id = "2, 1", expect = Expect.FORBIDDEN, desc = "Two Read locks acquired consecutively; one not upgraded to Write")
@State
public class ReadToWriteVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private int v;

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private final ReadValueLock<String> upgradingReadLock = valueLock.readLock(VALUE);

	private volatile boolean upgraderLocked;

	@Actor
	public void actor1(II_Result r) {
		while (!upgraderLocked)
			;
		lock(readLock);
		try {
			r.r1 = ++v;
		} finally {
			unlock(readLock);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		lock(upgradingReadLock);
		try {
			r.r2 = ++v;
			if (upgradingReadLock.upgrade() != null)
				r.r2 = ++v;
			upgraderLocked = true;
		} finally {
			unlock(upgradingReadLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}