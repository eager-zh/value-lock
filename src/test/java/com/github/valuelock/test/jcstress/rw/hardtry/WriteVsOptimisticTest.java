package com.github.valuelock.test.jcstress.rw.hardtry;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true, true", 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired simultaneously; Optimistic invalidated")
@Outcome(id = "true, false", 
	expect = Expect.ACCEPTABLE, desc = "Optimistic and Write locks acquired simultaneously; Optimistic invalidated")
@Outcome(id = { "false, false", "false, true" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired consecutively")
@State
@ConcurrentAcquirer
public class WriteVsOptimisticTest extends ReentrantReadWriteValueLockJCStressTest {

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private final WriteValueLock<String> writedLock = valueLock.writeLock(VALUE);

	private volatile boolean optimisticLockAcquired;

	@Actor
	public void actor1(ZZ_Result r) {
		while (!optimisticLockAcquired)
			;
		final boolean locked = tryLock(writedLock);
		try {
			awaitSharedAccess(r);
		} finally {
			if (locked) {
				unlock(writedLock);
			}
		}
	}

	@Actor
	public void actor2(ZZ_Result r) {
		lock(optimisticLock);
		optimisticLockAcquired = true;
		try {
			awaitSharedAccess(r);
			r.r2 = optimisticLock.validate();
		} finally {
			unlock(optimisticLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}