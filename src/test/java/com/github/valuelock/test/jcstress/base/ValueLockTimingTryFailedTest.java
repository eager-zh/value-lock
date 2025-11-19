package com.github.valuelock.test.jcstress.base;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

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
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread failed to acquire a lock in 1 second")
@Outcome(id = "STALE", expect = FORBIDDEN, desc = "Both threads acquired a lock simultaneously")
@State
public class ValueLockTimingTryFailedTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);

	private volatile boolean locked;

	private volatile boolean failed;

	@Actor
	public void actor() {
		while (!locked)
			;
		try {
			if (tryLock(lock, 1, TimeUnit.SECONDS))
				while (true)
					;
			else
				failed = true;
		} catch (InterruptedException e) {
			while (true)
				;
		}
	}

	@Signal
	public void signal() {
		lock(lock);
		locked = true;
		try {
			while (!failed) {
				Thread.sleep(100);
			}
		} catch (InterruptedException e) {
		}
		unlock(lock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}

}