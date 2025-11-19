package com.github.valuelock.examples;

import java.time.Duration;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.github.valuelock.ReentrantValueLock;

/**
 * Example of usage of {@link ReentrantValueLock}.
 * 
 * <p/>
 * Banking application handles deposits and withdrawals to clients'
 * {@link DepositManager.Account Account}s. The deposits and withdrawals are
 * described by {@link DepositManager.DepositAction DepositAction} class.
 * 
 * Random and concurrent nature of {@link DepositManager.DepositAction
 * DepositAction}s is emulated by several threads, which retrieve the instances
 * of {@link DepositManager.DepositAction DepositAction} from
 * {@link ConcurrentLinkedQueue}, where they are initially placed to.
 * 
 * The depositing invokes {@link DepositManager.DatabaseService
 * DatabaseService}, which has a significant delay, is not in control of the
 * developer and is not capable of atomic updates of user's balances.
 * 
 * <p/>
 * The example offers to test 3 locking strategies:
 * <ul>
 * <li>No locking, it uses dummy implementation of {@link Lock} interface;</li>
 * <li>blanket, user-independent locking, it uses non-user-specific
 * {@link ReentrantLock};</li>
 * <li>and user-dependent value locking which uses
 * {@link ReentrantValueLock}.</li>
 * </ul>
 * 
 * At the end of execution the example prints the correct and actual final
 * account balances for every user as well as amount of time spent by depositing
 * actions.</li>
 * </ul>
 * 
 * <p/>
 * <h5>No locking strategy</h5> If there is no locking at all, everything goes
 * very fast and the operation completes in ~20-25 sec., but as the
 * {@link DepositManager.DatabaseService DatabaseService} does not provide the
 * atomicity, the result are incorrect. It is obvious that some locking is
 * necessary to receive correct results.
 * 
 * <p/>
 * <h5>Blanket locking strategy</h5> This strategy uses {@link ReentrantLock}
 * (and might instead use intrinsic monitor, provided by {@code synchronized}
 * block, {@link java.lang.Object#wait() Object.wait} and
 * {@link java.lang.Object#notify() notify} methods), but, regardless of a mean
 * of synchronization chosen, this strategy implements <i>blanket</i> locking
 * which means that if one user is handled, actions for other users should wait
 * until the action for this first user completes. From logical standpoint it is
 * really unnecessary because, in fact, the operations
 * {@link DepositManager.DatabaseService DatabaseService} implements are totally
 * user-independent. This strategy provides correct results, but takes
 * unacceptably long time - ~2.5 min. The delay is visible even for very limited
 * amount of users, {@link DepositManager#NUMBER_OF_USERS NUMBER_OF_USERS}, but
 * a system which handles hundreds of thousands if not millions of users could
 * be completely choked by this kind of locking.
 * 
 * <p/>
 * <h5>Value locking strategy</h5> ... , which is based on
 * {@link ReentrantValueLock}, comes to rescue. Only somehow slower than No Lock
 * strategy, it locks per-user and provides correct results.
 * 
 * <p/>
 * <h5>Usage</h5> Run as a standalone Java application, pass to it on the
 * following arguments: {@code no}, {@code blanket}, {@code value}.
 * 
 */
public class DepositManager {
	
	private static final Random randomizer = new Random();
	private static final int DATABASE_OPERATION_DELAY = 5;
	private static final int NUMBER_OF_THREADS = 9;
	private static final int MIN_DEPOSIT = 1;
	private static final int MAX_DEPOSIT = 20;
	private static final int NUMBER_OF_USERS = 7;
	private static final int DEPOSITS_PER_USER = 5;
	
	private static void sleep(int seconds) {
		try {
			Thread.sleep(Duration.ofSeconds(seconds));
		} catch (InterruptedException e) {
		}
	}
	
	/**
	 * Implements dummy, no-lock strategy:
	 * it never blocks on lock attempts and always return {@code true}. 
	 */
	private static class NoLock implements Lock {

		@Override
		public void lock() {
		}

		@Override
		public void lockInterruptibly() throws InterruptedException {
		}

		@Override
		public boolean tryLock() {
			return true;
		}

		@Override
		public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
			return true;
		}

		@Override
		public void unlock() {
		}

		@Override
		public Condition newCondition() {
			throw new UnsupportedOperationException();
		}
		
	}
	
	/**
	 * A service that executes actual update of user accounts.
	 * It mimics some low-and-slow, out-of-control component, possibly a legacy third-party web service.
	 * It incurs substantial delays which are emulated by {@link DepositManager#sleep sleep} method.
	 * Although it uses {@link AtomicInteger}s for maintaining correct cross-thread updates,
	 * it is easy to see that atomicity is not supported by this class 
	 * (in fact, {@link AtomicInteger} is used as a mere {@code volatile} value holder). 
	 */
	private static class DatabaseService {
		
		private final ConcurrentMap<String, AtomicInteger> balances = new ConcurrentHashMap<>();
		
		public int getBalance(String username) {
			sleep(randomizer.nextInt(DATABASE_OPERATION_DELAY));
			return retrieveBalanceHolder(username).get();
		}

		public void setBalance(String username, int balance) {
			sleep(randomizer.nextInt(DATABASE_OPERATION_DELAY));
			retrieveBalanceHolder(username).set(balance);
		}
		
		public int peekBalance(String username) {
			return retrieveBalanceHolder(username).get();
		}
		
		private AtomicInteger retrieveBalanceHolder(String username) {
			return balances.computeIfAbsent(username, u -> new AtomicInteger());
		}

	}
	
	/**
	 * Denotes per-user account. A user is identified by a unique username.
	 * The class is exactly <i>the value</i> {@link ReentrantValueLock} operates on.
	 * Note that although many instances of this class could be created for the same user,
	 * the value locking is executed strictly on per-user basis.
	 * In this concrete implementation of <i>value</i> class it is guaranteed
	 * by proper implementation of {@link #hashCode()} and {@link #equals(Object)},
	 * the logic might be more complex in other cases.
	 */
	private static class Account {
		
		private final String username;
		private final Lock lock;
		
		public Account(String username) {
			assert username != null;
			this.username = username;
			lock = lockFactory.createLock(this);
		}

		public void deposit(int amount) {
			lock.lock();
			try {
				databaseService.setBalance(username, databaseService.getBalance(username) + amount);
			} finally {
				lock.unlock();
			}
		}
		
		@Override
		public int hashCode() {
			return username.hashCode();
		}
		
		@Override
		public boolean equals(Object o) {
			return o instanceof Account another ? username.equals(another.username) : false;
		}
	}
	
	private record DepositAction(String user, int depositAmount) {
	}
	
	private interface LockFactory {
		Lock createLock(Account account);
	}
	
	/**
	 * @see DepositManager.NoLock NoLock
	 */
	private static class NoLockFactory implements LockFactory {

		@Override
		public Lock createLock(Account account) {
			return new NoLock();
		}
		
	}
	
	/**
	 * Implements a non-user-specific locking strategy.
	 */
	private static class BlanketLockFactory implements LockFactory {
		private	final ReentrantLock lock = new ReentrantLock();

		@Override
		public Lock createLock(Account account) {
			return lock;
		}
		
	}
	
	/**
	 * Implements per-user, <i>value lock</i>-based strategy. 
	 */
	private static class ValueLockFactory implements LockFactory {
		private final ReentrantValueLock<Account> lock = new ReentrantValueLock<>();

		@Override
		public Lock createLock(Account account) {
			return lock.getLock(account);
		}
		
	}
	
	private static DatabaseService databaseService = new DatabaseService(); 
	private static LockFactory lockFactory; 

	public static void main(String[] args) {
		lockFactory = determineLockFactory(args);
		if (lockFactory == null) {
			System.out.println("SYNTAX:\n\t [value|no|blanket]");
			return; 
		}
		
		final ConcurrentLinkedQueue<DepositAction> depositActions = new ConcurrentLinkedQueue<>();
		final Map<String, Integer> finalBalances = new HashMap<>();
		
		// populate the queue with Deposits, accumulate correct totals for future checks
		randomizer.ints(DEPOSITS_PER_USER*NUMBER_OF_USERS, MIN_DEPOSIT, MAX_DEPOSIT).forEach( i -> {
				final int DEPOSIT_FACTOR = 100;
				final int deposit = (randomizer.nextBoolean() ? i : -i) * DEPOSIT_FACTOR;
				final String username = "user" + randomizer.nextInt(NUMBER_OF_USERS);
				depositActions.add(new DepositAction(username, deposit));
				finalBalances.merge(username, deposit, (oldTotal, d) -> oldTotal + d);
			});		
      	
		final LocalTime start = LocalTime.now();
		
		// start threads that poll the Deposits queue and submit Deposits to DatabaseService
		IntStream.range(0,NUMBER_OF_THREADS)
			.mapToObj(i -> Thread.ofPlatform().start(() -> {
				DepositAction action;
				while ((action = depositActions.poll()) != null) {
					new Account(action.user()).deposit(action.depositAmount());
				}
			}))
			.collect(Collectors.toList())
			.forEach(t -> {
				try {
					t.join();
				} catch (InterruptedException e) {
				}
			});		
		
		System.out.println("Took " + Duration.between(start, LocalTime.now()).toSeconds() + " seconds");

		// check results for correctness
		finalBalances.entrySet().stream().forEach( (entry) -> {
			final String username = entry.getKey();
			System.out.println("Expected final balance for " + username + " is " + entry.getValue() 
				+ ", actual is " + databaseService.peekBalance(username));
		});
	}

	private static LockFactory determineLockFactory(String[] args) {
		if (args.length == 1) {
			switch (args[0]) {
			case "value":
				return new ValueLockFactory();
			case "no":
				return new NoLockFactory();
			case "blanket":
				return new BlanketLockFactory();
			}
		}
		return null;
	}

}
