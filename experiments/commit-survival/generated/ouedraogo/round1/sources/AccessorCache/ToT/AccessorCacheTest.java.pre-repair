/*
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AccessorCache}.
 *
 * <p>The class under test is abstract and its only abstract hook is
 * {@code provideCacheLoader()}. Because {@link IAccessor} is an empty library
 * interface with no publicly available implementation, no accessor instance can
 * legitimately be produced inside a test. Consequently these tests exercise all
 * behaviour that is observable without an {@link IAccessor}: the lazy, memoised
 * construction of the {@code LoadingCache}, the translation of loader failures
 * into {@link UnsupportedTypeException} for both {@code getAccessor} overloads
 * and the boundary cases around unusable keys.</p>
 */
public class AccessorCacheTest {

    /** A plain model object - the cache keys are arbitrary objects. */
    private static final Object MODEL_OBJECT = new Object();

    /**
     * Concrete {@link AccessorCache} that records how often the abstract hook
     * {@link AccessorCache#provideCacheLoader()} is invoked and installs a
     * loader that refuses to resolve any model object.
     */
    private static final class RecordingFailingAccessorCache extends AccessorCache {

        private int provideCacheLoaderInvocations = 0;

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            provideCacheLoaderInvocations++;
            return new ThrowingCacheLoader();
        }
    }

    /**
     * A {@link CacheLoader} that never yields a value; Guava surfaces the thrown
     * exception as an {@code UncheckedExecutionException}, which
     * {@link AccessorCache} translates into an {@link UnsupportedTypeException}.
     */
    private static final class ThrowingCacheLoader extends CacheLoader<Object, IAccessor> {

        @Override
        public IAccessor load(final Object key) throws Exception {
            throw new UnsupportedOperationException("No accessor registered for " + key);
        }
    }

    // ------------------------------------------------------------------
    // getAccessor(Object)
    // ------------------------------------------------------------------

    /**
     * Error scenario: the cache cannot supply an accessor for the requested
     * model object, so {@link UnsupportedTypeException#forObjectType(Object)}
     * must be propagated to the caller.
     */
    @Test
    public void getAccessorThrowsUnsupportedTypeExceptionWhenLoaderRejectsModelObject() {
        final IAccessorCache cache = new RecordingFailingAccessorCache();

        try {
            cache.getAccessor(MODEL_OBJECT);
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException expected) {
            assertThat(expected, Matchers.notNullValue());
        }
    }

    /**
     * Repeated failed lookups must stay consistent: the failure is translated
     * every single time and is never silently cached as a "result".
     */
    @Test
    public void getAccessorFailsConsistentlyForSeveralModelObjects() {
        final RecordingFailingAccessorCache cache = new RecordingFailingAccessorCache();

        final Object[] modelObjects = {new Object(), "a-model-object", Integer.valueOf(42)};
        for (final Object modelObject : modelObjects) {
            try {
                cache.getAccessor(modelObject);
                fail("Expected an UnsupportedTypeException to be thrown for " + modelObject);
            } catch (final UnsupportedTypeException expected) {
                assertThat(expected, Matchers.notNullValue());
            }
        }
    }

    /**
     * Boundary case: a {@code null} key is rejected by the underlying
     * {@code LoadingCache} (which dereferences the key) before the loader is
     * ever consulted, so a {@link NullPointerException} escapes instead of an
     * {@link UnsupportedTypeException}.
     */
    @Test
    public void getAccessorWithNullModelObjectFailsWithNullPointerException() {
        final IAccessorCache cache = new RecordingFailingAccessorCache();

        try {
            cache.getAccessor(null);
            fail("Expected a NullPointerException to be thrown");
        } catch (final NullPointerException expected) {
            assertThat(expected, Matchers.notNullValue());
        }
    }

    // ------------------------------------------------------------------
    // getAccessor(Object, Class<T>)
    // ------------------------------------------------------------------

    /**
     * Error scenario for the typed overload: it performs exactly the same cache
     * lookup as the untyped one, therefore the loader failure is reported as an
     * {@link UnsupportedTypeException} - the type compatibility check is never
     * reached.
     */
    @Test
    public void typedGetAccessorThrowsUnsupportedTypeExceptionWhenLoaderRejectsModelObject() {
        final IAccessorCache cache = new RecordingFailingAccessorCache();

        try {
            cache.getAccessor(MODEL_OBJECT, IAccessor.class);
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException expected) {
            assertThat(expected, Matchers.notNullValue());
        }
    }

    /**
     * Boundary case for the typed overload: the {@code null} key is rejected by
     * the cache before the loader runs, independently of the requested accessor
     * type.
     */
    @Test
    public void typedGetAccessorWithNullModelObjectFailsWithNullPointerException() {
        final IAccessorCache cache = new RecordingFailingAccessorCache();

        try {
            cache.getAccessor(null, IAccessor.class);
            fail("Expected a NullPointerException to be thrown");
        } catch (final NullPointerException expected) {
            assertThat(expected, Matchers.notNullValue());
        }
    }

    // ------------------------------------------------------------------
    // Shared infrastructure: lazy, memoised cache creation
    // ------------------------------------------------------------------

    /**
     * Typical use case of the internal {@code Suppliers.memoize(...)} wrapper:
     * the {@code LoadingCache} (and hence the abstract {@code provideCacheLoader()}
     * hook) is created exactly once, even though several lookups are performed.
     */
    @Test
    public void accessorCacheIsCreatedExactlyOnceAcrossMultipleLookups() {
        final RecordingFailingAccessorCache cache = new RecordingFailingAccessorCache();

        for (int i = 0; i < 3; i++) {
            try {
                cache.getAccessor(new Object());
                fail("Expected an UnsupportedTypeException to be thrown");
            } catch (final UnsupportedTypeException expected) {
                // expected on every iteration
            }
        }

        assertEquals(1, cache.provideCacheLoaderInvocations);
    }

    /**
     * Both overloads share the very same memoised cache, so mixing them must
     * still create the loader only once.
     */
    @Test
    public void bothOverloadsShareTheSameMemoisedCache() {
        final RecordingFailingAccessorCache cache = new RecordingFailingAccessorCache();

        try {
            cache.getAccessor(MODEL_OBJECT);
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException expected) {
            assertThat(expected, Matchers.notNullValue());
        }

        try {
            cache.getAccessor(MODEL_OBJECT, IAccessor.class);
            fail("Expected an UnsupportedTypeException to be thrown");
        } catch (final UnsupportedTypeException expected) {
            assertThat(expected, Matchers.notNullValue());
        }

        assertEquals(1, cache.provideCacheLoaderInvocations);
    }

    /**
     * Wiring sanity check: a concrete subclass is usable through the
     * {@link IAccessorCache} contract without any further setup.
     */
    @Test
    public void concreteCacheExposesTheAccessorCacheContract() {
        final AccessorCache cache = new RecordingFailingAccessorCache();

        assertThat(cache, Matchers.instanceOf(IAccessorCache.class));
        assertThat(cache, Matchers.instanceOf(AccessorCache.class));
    }
}
