package com.github.valuelock.test.jcstress.rw.interrupt;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Mode;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.Signal;
import org.openjdk.jcstress.annotations.State;

import com.github.valuelock.OptimisticValueLock;
import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest(Mode.Termination)
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread attempted to acquire a lock was interrupted")
@Outcome(id = "STALE", expect = FORBIDDEN, desc = "Thread attempted to acquire a lock wasn't interrupted")
@State
public class OptimisticInterruptiblyVsWriteTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> writelock = valueLock.writeLock(VALUE);

	private final OptimisticValueLock<String> optimisticLock = valueLock.optimisticLock(VALUE);

	private volatile boolean locked;

	private volatile Thread actorThread;

	@Actor
	public void actor() {
		actorThread = Thread.currentThread();
		while (!locked)
			;
		try {
			lockInterruptibly(optimisticLock);
		} catch (InterruptedException e) {
		}
	}

	@Signal
	public void signal() {
		lock(writelock);
		locked = true;
		while (actorThread == null)
			;
		actorThread.interrupt();
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}