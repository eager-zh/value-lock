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
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true, true", 
	expect = Expect.ACCEPTABLE, desc = "Optimistic and Read locks acquired simultaneously; Optimistic upgraded to Read")
@Outcome(id = "true, false", 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Read locks acquired simultaneously; Optimistic not upgraded to Read")
@Outcome(id = { "false, false", "false, true" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Read locks acquired consecutively")
@State
@ConcurrentAcquirer
public class OptimiscticToReadVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private final OptimisticValueLock<String> upgraderLock = valueLock.optimisticLock(VALUE);

	private volatile boolean upgraderLocked;

	private volatile Boolean upgradeSuccessful;

	@Actor
	public void actor1(ZZ_Result r) {
		while (!upgraderLocked)
			;
		lock(readLock);
		try {
			awaitSharedAccess(r);
			while (upgradeSuccessful == null)
				;
		} finally {
			unlock(readLock);
		}
	}

	@Actor
	public void actor2(ZZ_Result r) {
		lock(upgraderLock);
		try {
			upgraderLocked = true;
			awaitSharedAccess(r);
			r.r2 = upgradeSuccessful = upgraderLock.upgradeToRead() != null;
		} finally {
			unlock(upgraderLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}