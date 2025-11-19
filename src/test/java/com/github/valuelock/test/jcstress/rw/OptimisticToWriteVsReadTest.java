package com.github.valuelock.test.jcstress.rw;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "3, 2", expect = Expect.ACCEPTABLE, desc = "Optimistic and Read locks acquired consecutively after Optimistic upgraded to Write")
@Outcome(id = "2, 1", expect = Expect.FORBIDDEN, desc = "Optimistic and Read locks acquired consecutively; Optimistic not upgraded to Write")
@State
public class OptimisticToWriteVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private int v;

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private volatile boolean lockedOptimistically;

	@Actor
	public void actor1(II_Result r) {
		while (!lockedOptimistically)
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
		lock(optimisticLock);
		try {
			r.r2 = ++v;
			if (optimisticLock.upgradeToWrite() != null)
				r.r2 = ++v;
			lockedOptimistically = true;
		} finally {
			unlock(optimisticLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}