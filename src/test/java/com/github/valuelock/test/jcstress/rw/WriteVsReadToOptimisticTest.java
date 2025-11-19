package com.github.valuelock.test.jcstress.rw;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ConcurrentAcquirer;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "true", expect = Expect.ACCEPTABLE, desc = "Read and Write locks acquired simultaneously after Read downgraded to Optimistic")
@State
@ConcurrentAcquirer
public class WriteVsReadToOptimisticTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private volatile boolean readLocked;

	@Actor
	public void actor1(Z_Result r) {
		while (!readLocked)
			;
		lock(writeLock);
		try {
			super.awaitSharedAccess(r);
		} finally {
			unlock(writeLock);
		}
	}

	@Actor
	public void actor2(Z_Result r) {
		lock(readLock);
		readLocked = true;
		try {
			readLock.downgrade();
			super.awaitSharedAccess(r);
		} finally {
			unlock(readLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}