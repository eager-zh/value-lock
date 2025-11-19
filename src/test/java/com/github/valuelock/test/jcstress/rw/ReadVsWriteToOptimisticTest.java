package com.github.valuelock.test.jcstress.rw;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZ_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true, true", 
	expect = Expect.ACCEPTABLE, desc = "Read and Write locks acquired simultaneously after Write downgraded to Optimistic which validated")
@Outcome(id = "true, false", 
	expect = Expect.FORBIDDEN, desc = "Read and Write locks acquired simultaneously after Write downgraded to Optimistic which invalidated")
@Outcome(id = { "false, false", "false, true" }, 
	expect = Expect.FORBIDDEN, desc = "Read and Write locks acquired consecutively")
@State
@ConcurrentAcquirer
public class ReadVsWriteToOptimisticTest extends ReentrantReadWriteValueLockJCStressTest {

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private final WriteValueLock<String> downgraderWriteLock = valueLock.writeLock(VALUE);

	private volatile boolean downgraderLocked;

	private volatile Boolean optimisticLockValid;

	@Actor
	public void actor1(ZZ_Result r) {
		while (!downgraderLocked)
			;
		lock(readLock);
		try {
			awaitSharedAccess(r);
			while (optimisticLockValid == null)
				;
		} finally {
			unlock(readLock);
		}
	}

	@Actor
	public void actor2(ZZ_Result r) {
		lock(downgraderWriteLock);
		OptimisticValueLock<String> optimisticlock = null;
		try {
			downgraderLocked = true;
			optimisticlock = downgraderWriteLock.downgradeToOptimistic();
			awaitSharedAccess(r);
			r.r2 = optimisticLockValid = optimisticlock.validate();
		} finally {
			unlock(downgraderWriteLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}