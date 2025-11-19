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
@Outcome(id = "true", expect = Expect.ACCEPTABLE, desc = "Read and Write locks acquired simultaneously after Write downgraded to Read")
@State
@ConcurrentAcquirer
public class ReadVsWriteToReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private volatile boolean writeLocked;

	@Actor
	public void actor1(Z_Result r) {
		while (!writeLocked)
			;
		lock(readLock);
		try {
			super.awaitSharedAccess(r);
		} finally {
			unlock(readLock);
		}
	}

	@Actor
	public void actor2(Z_Result r) {
		lock(writeLock);
		writeLocked = true;
		try {
			writeLock.downgradeToRead();
			super.awaitSharedAccess(r);
		} finally {
			unlock(writeLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}