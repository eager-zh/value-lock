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
@Outcome(id = "TERMINATED", expect = ACCEPTABLE, desc = "One Write lock failed to acquire while another Write lock acquired")
@Outcome(id = "STALE", expect = FORBIDDEN, desc = "Both Write locks acquired simultaneously")
@State
public class WriteVsWriteTimingTryFailedTest extends ReentrantReadWriteValueLockJCStressTest {

	private final WriteValueLock<String> lock = valueLock.writeLock(VALUE);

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