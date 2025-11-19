package com.github.valuelock.test.jcstress.rw.unsync;

import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.Expect;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.State;
import org.openjdk.jcstress.infra.results.I_Result;

import com.github.valuelock.ReentrantReadWriteValueLock.LockType;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest
@Outcome(id = { "1", "2" }, expect = Expect.ACCEPTABLE, desc = "Some thread acquired a lock")
@Outcome(id = { "0" }, expect = Expect.ACCEPTABLE, desc = "No thread acquired a lock")
@Outcome(id = { "500" }, expect = Expect.FORBIDDEN, desc = "Current thread didn't attemt to acquire a lock")
@Outcome(id = { "501" }, expect = Expect.FORBIDDEN, desc = "Unexpected lock type")
@State
public class GetLockTypeTest extends ReentrantReadWriteValueLockJCStressTest {

	private final Lock writeLock = valueLock.writeLock(VALUE);

	private volatile Thread actor1;

	private volatile Thread actor2;

	@Actor
	public void actor0(I_Result r) {
		final LockType lockType1 = valueLock.getLockType(VALUE, actor1);
		final LockType lockType2 = valueLock.getLockType(VALUE, actor2);
		r.r1 += lockType1 != null ? 1 : 0;
		r.r1 += lockType2 != null ? 1 : 0;
		if (valueLock.getLockType(VALUE, Thread.currentThread()) != null) {
			r.r1 = 500;
		}
		if (lockType1 != null && lockType1 != LockType.WRITE || lockType2 != null && lockType2 != LockType.WRITE) {
			r.r1 = 501;
		}
	}

	@Actor
	public void actor1() {
		actor1 = Thread.currentThread();
		lock(writeLock);
		unlock(writeLock);
	}

	@Actor
	public void actor2() {
		actor2 = Thread.currentThread();
		lock(writeLock);
		unlock(writeLock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}