/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors;

import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AccessorCache}.
 */
public class AccessorCacheTest {

    /**
     * Simple accessor implementation used by these tests.
     */
    public static class TestAccessor implements IAccessor {
    }

    /**
     * Accessor implementation that is unrelated to {@link TestAccessor}.
     */
    public static class OtherAccessor implements IAccessor {
    }

    /**
     * Sub type of {@link TestAccessor} used to verify assignability checks.
     */
    public static class SubTestAccessor extends TestAccessor {
    }

    /**
     * Concrete implementation of the abstract {@link AccessorCache} under test.
     */
    private static class TestAccessorCache extends AccessorCache {

        private final CacheLoader<Object, IAccessor> cacheLoader;
        private int provideCacheLoaderCount = 0;

        TestAccessorCache(final CacheLoader<Object, IAccessor> cacheLoader) {
            this.cacheLoader = cacheLoader;
        }

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            provideCacheLoaderCount++;
            return cacheLoader;
        }

        int getProvideCacheLoaderCount() {
            return provideCacheLoaderCount;
        }
    }

    /**
     * A {@link CacheLoader} that serves accessors from a map and counts the load invocations.
     */
    private static final class CountingCacheLoader extends CacheLoader<Object, IAccessor> {

        private final Map<Object, IAccessor> accessors = new HashMap<>();
        private int loadCount = 0;

        CountingCacheLoader with(final Object key, final IAccessor accessor) {
            accessors.put(key, accessor);
            return this;
        }

        @Override
        public IAccessor load(final Object key) {
            loadCount++;
            final IAccessor accessor = accessors.get(key);
            if (accessor == null) {
                throw new UnsupportedOperationException("No accessor registered for " + key);
            }
            return accessor;
        }

        int getLoadCount() {
            return loadCount;
        }
    }

    /**
     * A {@link CacheLoader} that always throws an unchecked exception.
     */
    private static final class FailingCacheLoader extends CacheLoader<Object, IAccessor> {

        @Override
        public IAccessor load(final Object key) {
            throw new IllegalStateException("Cannot create accessor for " + key);
        }
    }

    /**
     * A {@link CacheLoader} that always throws a checked exception.
     */
    private static final class CheckedFailingCacheLoader extends CacheLoader<Object, IAccessor> {

        @Override
        public IAccessor load(final Object key) throws Exception {
            throw new Exception("Cannot create accessor for " + key);
        }
    }

    private static CacheLoader<Object, IAccessor> loaderReturning(final IAccessor accessor) {
        return new CacheLoader<Object, IAccessor>() {
            @Override
            public IAccessor load(final Object key) {
                return accessor;
            }
        };
    }

    // ------------------------------------------------------------------------
    // getAccessor(Object)
    // ------------------------------------------------------------------------

    @Test
    public void testGetAccessorReturnsAccessorFromCacheLoader() {
        final IAccessor accessor = new TestAccessor();
        final AccessorCache cache = new TestAccessorCache(loaderReturning(accessor));

        final IAccessor result = cache.getAccessor("Patient");

        assertThat(result, Matchers.notNullValue());
        assertSame("The accessor from the cache loader must be returned", accessor, result);
    }

    @Test
    public void testGetAccessorReturnsCachedAccessorForRepeatedCalls() {
        final IAccessor accessor = new TestAccessor();
        final CountingCacheLoader loader = new CountingCacheLoader().with("Patient", accessor);
        final AccessorCache cache = new TestAccessorCache(loader);

        final IAccessor first = cache.getAccessor("Patient");
        final IAccessor second = cache.getAccessor("Patient");

        assertSame(first, second);
        assertEquals("The cache loader must only be used once per key", 1, loader.getLoadCount());
    }

    @Test
    public void testGetAccessorReturnsDifferentAccessorsForDifferentKeys() {
        final IAccessor patientAccessor = new TestAccessor();
        final IAccessor encounterAccessor = new OtherAccessor();
        final CountingCacheLoader loader =
                new CountingCacheLoader().with("Patient", patientAccessor).with("Encounter", encounterAccessor);
        final AccessorCache cache = new TestAccessorCache(loader);

        final IAccessor patient = cache.getAccessor("Patient");
        final IAccessor encounter = cache.getAccessor("Encounter");

        assertSame(patientAccessor, patient);
        assertSame(encounterAccessor, encounter);
        assertNotSame(patient, encounter);
        assertEquals(2, loader.getLoadCount());
    }

    @Test
    public void testGetAccessorUsesEqualKeysAsSameCacheKey() {
        final IAccessor accessor = new TestAccessor();
        final CountingCacheLoader loader = new CountingCacheLoader().with("Patient", accessor);
        final AccessorCache cache = new TestAccessorCache(loader);

        final IAccessor first = cache.getAccessor(new String("Patient"));
        final IAccessor second = cache.getAccessor(new String("Patient"));

        assertSame(first, second);
        assertEquals(1, loader.getLoadCount());
    }

    @Test
    public void testGetAccessorThrowsUnsupportedTypeExceptionForUnknownObject() {
        final CountingCacheLoader loader = new CountingCacheLoader().with("Patient", new TestAccessor());
        final AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor("NotSupported");
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorThrowsUnsupportedTypeExceptionWhenLoaderThrowsRuntimeException() {
        final AccessorCache cache = new TestAccessorCache(new FailingCacheLoader());

        try {
            cache.getAccessor("Patient");
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorThrowsUnsupportedTypeExceptionWhenLoaderThrowsCheckedException() {
        final AccessorCache cache = new TestAccessorCache(new CheckedFailingCacheLoader());

        try {
            cache.getAccessor("Patient");
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // getAccessor(Object, Class<T>)
    // ------------------------------------------------------------------------

    @Test
    public void testGetAccessorWithMatchingTypeReturnsAccessor() {
        final TestAccessor accessor = new TestAccessor();
        final CountingCacheLoader loader = new CountingCacheLoader().with("Patient", accessor);
        final AccessorCache cache = new TestAccessorCache(loader);

        final TestAccessor result = cache.getAccessor("Patient", TestAccessor.class);

        assertThat(result, Matchers.notNullValue());
        assertSame(accessor, result);
        assertEquals(1, loader.getLoadCount());
    }

    @Test
    public void testGetAccessorWithInterfaceTypeReturnsAccessor() {
        final IAccessor accessor = new TestAccessor();
        final AccessorCache cache = new TestAccessorCache(loaderReturning(accessor));

        final IAccessor result = cache.getAccessor("Patient", IAccessor.class);

        assertSame(accessor, result);
    }

    @Test
    public void testGetAccessorWithSuperTypeOfActualAccessorReturnsAccessor() {
        final TestAccessor accessor = new SubTestAccessor();
        final AccessorCache cache = new TestAccessorCache(loaderReturning(accessor));

        final TestAccessor result = cache.getAccessor("Patient", TestAccessor.class);

        assertSame(accessor, result);
        assertThat(result, Matchers.instanceOf(SubTestAccessor.class));
    }

    @Test
    public void testGetAccessorWithNonMatchingTypeThrowsInvalidTypeException() {
        final AccessorCache cache = new TestAccessorCache(loaderReturning(new TestAccessor()));

        try {
            cache.getAccessor("Patient", OtherAccessor.class);
            fail("Expected an InvalidTypeException");
        } catch (final InvalidTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorWithNonMatchingTypeThrowsInvalidTypeExceptionForUnknownObject() {
        final CountingCacheLoader loader = new CountingCacheLoader();
        final AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor("NotSupported", TestAccessor.class);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorWithNonMatchingTypeDoesNotCorruptCache() {
        final TestAccessor accessor = new TestAccessor();
        final CountingCacheLoader loader = new CountingCacheLoader().with("Patient", accessor);
        final AccessorCache cache = new TestAccessorCache(loader);

        try {
            cache.getAccessor("Patient", OtherAccessor.class);
            fail("Expected an InvalidTypeException");
        } catch (final InvalidTypeException e) {
            // expected
        }

        final TestAccessor result = cache.getAccessor("Patient", TestAccessor.class);
        assertSame(accessor, result);
        assertEquals("The accessor must still be served from the cache", 1, loader.getLoadCount());
    }

    @Test
    public void testGetAccessorWithMatchingTypeThrowsUnsupportedTypeExceptionOnLoaderFailure() {
        final AccessorCache cache = new TestAccessorCache(new FailingCacheLoader());

        try {
            cache.getAccessor("Patient", TestAccessor.class);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------------
    // Cache creation / memoization
    // ------------------------------------------------------------------------

    @Test
    public void testCacheLoaderIsProvidedLazilyAndOnlyOnce() {
        final IAccessor accessor = new TestAccessor();
        final TestAccessorCache cache = new TestAccessorCache(loaderReturning(accessor));

        assertEquals("The cache loader must not be requested on construction", 0, cache.getProvideCacheLoaderCount());

        cache.getAccessor("Patient");
        assertEquals(1, cache.getProvideCacheLoaderCount());

        cache.getAccessor("Patient");
        cache.getAccessor(new String("Patient"));
        assertEquals("The cache loader must be memoized", 1, cache.getProvideCacheLoaderCount());
    }

    @Test
    public void testCacheIsAccessibleThroughInterface() {
        final IAccessor accessor = new TestAccessor();
        final IAccessorCache cache = new TestAccessorCache(loaderReturning(accessor));

        assertThat(cache.getAccessor("Patient"), Matchers.sameInstance(accessor));
        assertThat(cache.getAccessor("Patient", IAccessor.class), Matchers.sameInstance(accessor));
    }

    @Test
    public void testCacheHandlesManyDifferentKeys() {
        final CountingCacheLoader loader = new CountingCacheLoader();
        final Map<Object, IAccessor> expected = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            final IAccessor accessor = new TestAccessor();
            loader.with("Type" + i, accessor);
            expected.put("Type" + i, accessor);
        }
        final AccessorCache cache = new TestAccessorCache(loader);

        for (final Map.Entry<Object, IAccessor> entry : expected.entrySet()) {
            final IAccessor result = cache.getAccessor(entry.getKey());
            assertSame("Unexpected accessor for " + entry.getKey(), entry.getValue(), result);
        }

        assertEquals(expected.size(), loader.getLoadCount());
    }
}
