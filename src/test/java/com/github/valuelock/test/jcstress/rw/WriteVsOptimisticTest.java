package com.github.valuelock.test.jcstress.rw;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.II_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "1, 2", expect = Expect.FORBIDDEN, desc = "Write and Optimistic locks acquired consecutively; Optimistic invalidated")
@Outcome(id = "1, 3", expect = Expect.ACCEPTABLE, desc = "Write and Optimistic locks acquired consecutively; Optimistic validated")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN, desc = "Write and Optimistic locks acquired simultaneously")
@State
public class WriteVsOptimisticTest extends ReentrantReadWriteValueLockJCStressTest {

	private int v;

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private volatile boolean lockedForWriting;

	@Actor
	public void actor1(II_Result r) {
		lock(writeLock);
		lockedForWriting = true;
		try {
			r.r1 = ++v;
		} finally {
			unlock(writeLock);
		}
	}

	@Actor
	public void actor2(II_Result r) {
		while (!lockedForWriting)
			;
		lock(optimisticLock);
		try {
			r.r2 = ++v;
			r.r2 += optimisticLock.validate() ? 1 : 0;
		} finally {
			unlock(optimisticLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}