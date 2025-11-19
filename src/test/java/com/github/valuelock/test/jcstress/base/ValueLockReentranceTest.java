package com.github.valuelock.test.jcstress.base;

import static org.openjdk.jcstress.annotations.Expect.ACCEPTABLE;
import static org.openjdk.jcstress.annotations.Expect.FORBIDDEN;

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
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "Thread acquired a lock calling lock method twice")
@Outcome(id = "STALE", expect = FORBIDDEN, desc = "Second call to lock method blocked")
@State
public class ValueLockReentranceTest extends ReentrantValueLockJCStressTest {

	private final Lock lock = valueLock.getLock(VALUE);

	private volatile boolean locked;

	private volatile boolean signalled;

	@Actor
	public void actor() {
		lock(lock);
		try {
			lock(lock);
			try {
				locked = true;
				while (!signalled)
					;
			} finally {
				unlock(lock);
			}
		} finally {
			unlock(lock);
		}
	}

	@Signal
	public void signal() {
		while (!locked)
			;
		signalled = true;
		lock(lock);
		unlock(lock);
	}

	@Test
	public void test() throws Throwable {
		super.test();
	}
	
}