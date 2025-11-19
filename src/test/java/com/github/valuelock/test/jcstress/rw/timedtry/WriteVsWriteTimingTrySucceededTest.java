package com.github.valuelock.test.jcstress.rw.timedtry;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

import java.util.concurrent.TimeUnit;

import org.junit.Test;
import org.openjdk.jcstress.annotations.Actor;
import org.openjdk.jcstress.annotations.JCStressTest;
import org.openjdk.jcstress.annotations.Mode;
import org.openjdk.jcstress.annotations.Outcome;
import org.openjdk.jcstress.annotations.Signal;
import org.openjdk.jcstress.annotations.State;

import com.github.valuelock.WriteValueLock;
import com.github.valuelock.test.jcstress.infra.ReentrantReadWriteValueLockJCStressTest;

@JCStressTest(Mode.Termination)
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread waited to acquire a lock finally succeeded")
@Outcome(id = "STALE", expect = FORBIDDEN, desc = "Thread waited to acquire a lock not succeeded")
@State
public class WriteVsWriteTimingTrySucceededTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> lock = valueLock.writeLock(VALUE);

	private volatile boolean lockedBySignaller;

	private volatile boolean lockAttemptedByActor;

	@Actor
	public void actor() {
		while (!lockedBySignaller)
			;
		lockAttemptedByActor = true;
		try {
			if (!tryLock(lock, 1, TimeUnit.DAYS))
				while (true) // shouldn't happen - hang
					;
		} catch (InterruptedException e) {
			while (true) // shouldn't happen - hang
				;
		} finally {
			unlock(lock);
		}
	}

	@Signal
	public void signal() {
		lock(lock);
		lockedBySignaller = true;
		do {
			// it is believed that, regardless of thread interleaving,
			// this loop will allow the Actor's tryLock call
			// to be executed after setting lockAttemptedByActor to true
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
			}
		} while (!lockAttemptedByActor);
		unlock(lock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}