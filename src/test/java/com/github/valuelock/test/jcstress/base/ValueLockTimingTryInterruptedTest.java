package com.github.valuelock.test.jcstress.base;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Mode;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.Signal;
import org.openjdk.jcstress.annotations.State;

import com.github.valuelock.test.jcstress.infra.ReentrantValueLockJCStressTest;

@JCStressTest(Mode.Termination)
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread attempted to acquire a lock and was interrupted")
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread attempted to acquire a lock and wasn't interrupted")
@State
public class ValueLockTimingTryInterruptedTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);

	private volatile boolean locked;

	private volatile Thread actorThread;

	@Actor
	public void actor() {
		actorThread = Thread.currentThread();
		while (!locked)
			;
		try {
			if (tryLock(lock, 1, TimeUnit.DAYS))
				while (true)
					;
		} catch (InterruptedException e) {
		}
	}

	@Signal
	public void signal() {
		lock(lock);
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