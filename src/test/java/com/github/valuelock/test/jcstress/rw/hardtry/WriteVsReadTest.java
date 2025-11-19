package com.github.valuelock.test.jcstress.rw.hardtry;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.Z_Result;

import com.github.valuelock.ReadValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = "false", expect = Expect.ACCEPTABLE, desc = "Write lock failed while Read lock acquired")
@State
public class WriteVsReadTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writeLock = valueLock.writeLock(VALUE);

	private final ReadValueLock<String> readLock = valueLock.readLock(VALUE);

	private volatile boolean locked;

	private volatile Boolean attemptToLockSucceded;

	@Actor
	public void actor1(Z_Result r) {
		while (!locked)
			;
		r.r1 = attemptToLockSucceded = tryLock(writeLock);
		if (attemptToLockSucceded) {
			unlock(writeLock);
		}
	}

	@Actor
	public void actor2() {
		lock(readLock);
		locked = true;
		try {
			while (attemptToLockSucceded == null)
				;
		} finally {
			unlock(readLock);
		}
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}