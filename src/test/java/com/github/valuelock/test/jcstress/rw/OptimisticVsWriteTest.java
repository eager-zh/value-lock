package com.github.valuelock.test.jcstress.rw;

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
@Outcome(id = {	"true, true" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired simultaneously; Optimisctic Lock validated")
@Outcome(id = {	"true, false" }, 
	expect = Expect.ACCEPTABLE, desc = "Optimistic and Write locks acquired simultaneously; Optimisctic Lock invalidated")
@Outcome(id = {	"false, true" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired consecutively; Optimisctic Lock validated")
@Outcome(id = {	"false, false" }, 
	expect = Expect.FORBIDDEN, desc = "Optimistic and Write locks acquired consecutively; Optimisctic Lock invalidated")
@State
@ConcurrentAcquirer
public class OptimisticVsWriteTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private volatile boolean lockedOptimistically;

	@Actor
	public void actor1(ZZ_Result r) {
		while (!lockedOptimistically)
			;
		lock(writeLock);
		try {
			awaitSharedAccess(r);
		} finally {
			unlock(writeLock);
		}
	}

	@Actor
	public void actor2(ZZ_Result r) {
		lock(optimisticLock);
		lockedOptimistically = true;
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