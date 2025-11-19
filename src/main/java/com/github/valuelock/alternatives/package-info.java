/**
 * The package contains alternative implementations of lock-by-value strategy.
 * They implement {@link ValueLockFactory} interface and the JStress-based part
 * of the library's testing framework successfully executes, with limited
 * changes, against all the implementations, except
 * {@link IntrinsicSimpleValueLock}, which does not support reentrance.
 */
package com.github.valuelock.alternatives;

import com.github.valuelock.ValueLockFactory;
