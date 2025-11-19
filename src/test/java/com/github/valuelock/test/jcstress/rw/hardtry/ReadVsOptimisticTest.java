package com.github.valuelock.test.jcstress.rw.hardtry;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.ReadValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true, true", 
	expect = Expect.ACCEPTABLE, desc = "Optimistic and Read locks acquired simultaneously; Optimistic validated")
@Outcome(id = "true, false", 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Read locks acquired simultaneously; Optimistic invalidated")
@Outcome(id = { "false, false", "false, true" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Read locks acquired consecutively")
@State
@ConcurrentAcquirer
public class ReadVsOptimisticTest extends ReentrantReadWriteValueLockJCStressTest {

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private volatile boolean optimisticLockAcquired;

	@Actor
	public void actor1(ZZ_Result r) {
		while (!optimisticLockAcquired)
			;
		boolean locked = tryLock(readLock);
		try {
			awaitSharedAccess(r);
		} finally {
			if (locked) {
				unlock(readLock);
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