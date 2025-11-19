package com.github.valuelock.test.jcstress.rw.timedtry;

import java.util.concurrent.TimeUnit;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.ZZZ_Result;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true, true, false", 
	expect = Expect.ACCEPTABLE, desc = "Optimistic and Write locks acquired simultaneously; Optimistic invalidated")
@Outcome(id = "true, true, true", 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired simultaneously; Optimistic validated")
@Outcome(id = { "true, false, true", "true, false, false" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired simultaneously; tryLock failed or interrupted")
@Outcome(id = { "false, false, true", "false, true, false" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired consecutively")
@State
@ConcurrentAcquirer
public class OptimisticVsWriteTimingTryTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private volatile boolean optimisticLocked;

	@Actor
	public void actor1(ZZZ_Result r) {
		while (!optimisticLocked)
			;
		boolean locked = false;
		try {
			if (locked = tryLock(writeLock, 1, TimeUnit.SECONDS)) {
				super.awaitSharedAccess(r);
				r.r2 = true;
			} else
				r.r2 = false; // Write lock cannot acquire
		} catch (InterruptedException e) {
			r.r2 = false;
		} finally {
			if (locked)
				unlock(writeLock);
		}
	}

	@Actor
	public void actor2(ZZZ_Result r) {
		try {
			if (optimisticLocked = tryLock(optimisticLock, 1, TimeUnit.SECONDS)) {
				optimisticLocked = true;
				super.awaitSharedAccess(r);
				r.r3 = optimisticLock.validate();
				r.r2 = true;
			} else
				r.r2 = false; // Optimistic lock cannot acquire
		} catch (InterruptedException e) {
			r.r2 = false;
		} finally {
			if (optimisticLocked)
				unlock(optimisticLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}