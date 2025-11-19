# Lock by Value

The project aims to fill a void, existing, in a humble opinion of the author, in the Java Concurrency library in respect of   _locking by value_ .  

## What is Locking by Value?

To understand the problem of  _locking by value_ , let's look at the Java
[intrinsic lock also known as monitor lock](https://docs.oracle.com/javase/tutorial/essential/concurrency/locksync.html). 
Suppose two threads are about to acquire monitors on two distinct Java objects:

```
	Account account1 = ...
 	synchronized (account1){
 		...
	}
```

and

```
	Account account2 = ...
 	synchronized (account1){
 		...
	}
```

Because the two Java objects, `account1` and `account2`, are
unrelated to each other from the standpoint of the Java intrinsic lock:

```
	boolean sameObject = account2 == account1; // renders false
```

both threads, quite naturally, could acquire the locks simultaneously. 
Now, suppose that the fact that `account1`  _equals_  to `account2`:

```
	boolean objectsEqual = account2.equals(account1); // renders true
```

is important to the logic of the program and it is desirable to exclude the
simultaneous access to the critical sections in this case. 

Java intrinsic lock does not offer a simple answer, and so does not the rich set of
synchronization primitives, introduced in Java 1.5 and later: various locks,
semaphores, barriers etc.

_Locking by value_  provides a solution for this problem: if two threads
attempt to acquire a lock on two identical  _from the standpoint_  of
`Object.equals` method instances, then  _Locking by value_  treats the
situation as an acquisition of a single lock and the threads are forced to
enter the critical sections consecutively, one by one.

Locking by value, under different names, is discussed in the number of Stack Overflow questions, like 
[Synchronizing on String objects in Java](https://stackoverflow.com/questions/133988/synchronizing-on-string-objects-in-java"), [Java synchronizing based on a parameter (named mutex/lock)](https://stackoverflow.com/questions/12450402/java-synchronizing-based-on-a-parameter-named-mutex-lock"),
[How to acquire a lock by a key](https://stackoverflow.com/questions/11124539/how-to-acquire-a-lock-by-a-key),
and [Synchronize on value, not object](https://stackoverflow.com/questions/7555826/synchronize-on-value-not-object) as well as in DZone blog [How to Synchronize Blocks by the Value of the Object in Java](https://dzone.com/articles/synchronized-by-the-value-of-the-object-in-java).


## ReentrantValueLock

`ReentrantValueLock` class implements  _Locking by value_  strategy, its key method `getLock` returns for a given value an implementation of `java.util.concurrent.locks.Lock` interface, which is intended to be semantically equivalent to `java.util.concurrent.locks.ReentrantLock` implementation of this interface in terms of reentrancy and thread ownership. In particular,
 * if a thread attempts to lock a value already locked by this thread, the
	hold counter increments;
 * if a thread attempts to lock a value which is locked by another thread,
	it is be blocked;
 * if a thread attempts to unlock a value which is not locked by this
 thread, an exception is thrown;
 * if a thread unlocks a value locked by this thread,  the
	hold counter decrements. The lock is released if the counter reaches
	zero.

`ReentrantValueLock` does not use intrinsic monitor for synchronization which may decrease the effectiveness  of Virtual Threads, introduced in Java 19; instead it uses `Condition` objects created by a "global lock", an instance of `ReentrantLock`, per each value.

## ReentrantReadWriteValueLock

`ReentrantReadWriteValueLock` class provides a Read-Write-Optimistic extension of `ReentrantValueLock`. Most of the concepts, namely thread ownership, reentrance, compliance with `Lock`
contract, and of course  _locking by value_  , implemented in
`ReentrantValueLock`, are implemented in this class in a similar
fashion. By other hand, this class mimics to some extent a behavior of
`java.util.concurrent.locks.StampedLock`, where such
behavior is applicable to <i>locking by value</i> concept.

In addition, this class provides full set of transitions (upgrading and
downgrading) between the all three types of locks: Read, Write and
Optimistic, while downgrading also wakes up threads in the correspondent wait
set, so that they might try to acquire the lock.

## Implementation details

The implementation does not pretend to compete with efficiency of `java.utill.concurrent` synchronizers developed by Dr. Doug Lea, but instead offers easier-to-understand object-oriented design. Note that the implementation does not use `synchronized` construct making it perfectly compatible with virtual threads. 

## Test framework

So, have you said that concurrency and multithreading are not easy to deal with? But have you tried to develop effective tests for your concurrency-intensive component? :) 

It turned out that the choice of frameworks for testing miltithreaded code is not that rich.
Powerful and sophisticated [Thread Weaver](https://mvnrepository.com/artifact/com.googlecode.thread-weaver/threadweaver) targets big junks of concurrency-intensive code, like probably the one we could find in [c3p0 Connection Pool](https://mvnrepository.com/artifact/c3p0/c3p0), rather than "small concurrent abstractions" (small dedicated synchronization primitives) honed to a specific problem which in fact `ReentrantValueLock` and `ReentrantReadWriteValueLock` are designed to be. Others, like [tempus-fugit](https://mvnrepository.com/artifact/com.google.code.tempus-fugit/tempus-fugit) and [common-utils](https://mvnrepository.com/artifact/com.antkorwin/common-utils), offer convenient thread management and results analysis, but other than that... Let alone the fact that good bit of them are not anymore supported by their authors.

Finally, two concurrency testing frameworks have been selected to test the library. First, [multithreadedTC](https://mvnrepository.com/artifact/com.googlecode.multithreadedtc), although significantly obsolete and incompatible with new versions of Java, is a natural and otherwise excellent choice for [small dedicated synchronization primitives](https://www.cs.umd.edu/projects/PL/multithreadedtc/overview.html) like `ReentrantValueLock` and `ReentrantReadWriteValueLock`.

Another testing framework, chosen for the testing, is tremendous [JCStress](https://mvnrepository.com/artifact/org.openjdk.jcstress): unwieldy, unhandy, convoluted, capricious, underdocumented, difficult-to-get-along-with ... and absolutely genius in all other respects. A small framework has been built atop of JCStress which allows to run its tests as ordinary JUnit tests by simply annotating a test method with a traditional `@org.junit.Test` annotation.

Note that full tests on today's average desktop configuration may take many hours if the default JCStress testing parameters are used. The testing suite, however, is flexible enough to set up custom ones. If that time frame is not acceptable, the following set of JCStress parameters, which could be set, for example, in `pom.xml`:

``` 
<configuration>
	<systemPropertyVariables>
		<jcstress.strideCount>2</jcstress.strideCount>
		<jcstress.strideSize>2</jcstress.strideSize>
		<jcstress.iters>1</jcstress.iters>
		<jcstress.time>100</jcstress.time>
	</systemPropertyVariables>
</configuration>
```
should allow to detect at least most obvious problems. `addParameter(String, Object)` method of base `JUnitJCStressTest` class allows to set the parameters programmatically. To get familiarized with JCStress options please run 

```
java -jar jcstress.jar -h
```

## Example

`com.github.valuelock.examples.DepositManager` represents an example of usage of Locking By Value mechanism. A fictional banking application deposits and withdraws money from clients' accounts, struggling with low-and-slow component which manages accounts' balances, but does not provide required atomicity. Three locking strategies: Value Lock-, stock `ReentrantLock`-based, and no-locking are compared in terms of correctness of results and performance. The example is the only piece of code which require version 21 of Java. Anything else is compilable and fully functional under version 8.
