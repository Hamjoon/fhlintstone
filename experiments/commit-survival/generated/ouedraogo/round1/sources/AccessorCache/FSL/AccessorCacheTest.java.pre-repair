package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import com.google.common.cache.CacheLoader;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import org.hamcrest.Matchers;
import org.junit.Test;

/**
 * Tests for {@link AccessorCache}.
 *
 * <p>The class under test is abstract, therefore a minimal concrete implementation is provided
 * inside this test class (a plain hand written test double - no mocking framework is used for the
 * library types).</p>
 */
public class AccessorCacheTest {

    private static final String STRING_KEY = "Patient";
    private static final Integer INTEGER_KEY = Integer.valueOf(42);
    private static final Object UNSUPPORTED_KEY = new Object();

    // ---------------------------------------------------------------------------------------------
    // Test helpers: accessor implementations
    // ---------------------------------------------------------------------------------------------

    /** An accessor for {@link String} based model objects. */
    static class TextAccessor implements IAccessor {
        private final String text;

        TextAccessor(final String text) {
            this.text = text;
        }

        String getText() {
            return this.text;
        }
    }

    /** An accessor for {@link Integer} based model objects, unrelated to {@link TextAccessor}. */
    static class NumberAccessor implements IAccessor {
        private final int number;

        NumberAccessor(final int number) {
            this.number = number;
        }

        int getNumber() {
            return this.number;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Test helpers: concrete AccessorCache implementations
    // ---------------------------------------------------------------------------------------------

    /**
     * A concrete {@link AccessorCache} that supports {@link String} and {@link Integer} keys and
     * counts how often the cache loader was provided as well as how often a value was loaded.
     */
    static class TestAccessorCache extends AccessorCache {

        final AtomicInteger loaderInvocations = new AtomicInteger();
        final AtomicInteger loadInvocations = new AtomicInteger();

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            this.loaderInvocations.incrementAndGet();
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(final Object key) throws Exception {
                    TestAccessorCache.this.loadInvocations.incrementAndGet();
                    if (key instanceof String) {
                        return new TextAccessor((String) key);
                    }
                    if (key instanceof Integer) {
                        return new NumberAccessor(((Integer) key).intValue());
                    }
                    throw new IllegalStateException("Unsupported model object: " + key);
                }
            };
        }
    }

    /** A cache whose loader always fails with a checked exception ({@link IOException}). */
    static class CheckedFailureAccessorCache extends AccessorCache {

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(final Object key) throws IOException {
                    throw new IOException("Cannot build accessor for " + key);
                }
            };
        }
    }

    /** A cache whose loader always fails with an unchecked exception. */
    static class UncheckedFailureAccessorCache extends AccessorCache {

        @Override
        protected CacheLoader<Object, IAccessor> provideCacheLoader() {
            return new CacheLoader<Object, IAccessor>() {
                @Override
                public IAccessor load(final Object key) {
                    throw new IllegalArgumentException("Nope: " + key);
                }
            };
        }
    }

    // ---------------------------------------------------------------------------------------------
    // getAccessor(Object)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorReturnsAccessorForSupportedType() {
        final TestAccessorCache cache = new TestAccessorCache();

        final IAccessor accessor = cache.getAccessor(STRING_KEY);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(TextAccessor.class));
        assertEquals(STRING_KEY, ((TextAccessor) accessor).getText());
    }

    @Test
    public void testGetAccessorSupportsDifferentModelObjectTypes() {
        final TestAccessorCache cache = new TestAccessorCache();

        final IAccessor text = cache.getAccessor(STRING_KEY);
        final IAccessor number = cache.getAccessor(INTEGER_KEY);

        assertThat(text, Matchers.instanceOf(TextAccessor.class));
        assertThat(number, Matchers.instanceOf(NumberAccessor.class));
        assertEquals(INTEGER_KEY.intValue(), ((NumberAccessor) number).getNumber());
    }

    @Test
    public void testGetAccessorCreatesCacheOnlyOnce() {
        final TestAccessorCache cache = new TestAccessorCache();

        final IAccessor first = cache.getAccessor(STRING_KEY);
        final IAccessor second = cache.getAccessor(INTEGER_KEY);
        final IAccessor third = cache.getAccessor(STRING_KEY);

        assertNotNull(first);
        assertNotNull(second);
        assertNotNull(third);
        // the supplier is memoized: the cache loader is only asked for once
        assertEquals(1, cache.loaderInvocations.get());
        // at least one lookup per distinct key happened
        assertThat(cache.loadInvocations.get(), Matchers.greaterThanOrEqualTo(3));
    }

    @Test
    public void testEachCacheInstanceHasItsOwnCacheLoader() {
        final TestAccessorCache first = new TestAccessorCache();
        final TestAccessorCache second = new TestAccessorCache();

        first.getAccessor(STRING_KEY);
        first.getAccessor(INTEGER_KEY);
        second.getAccessor(STRING_KEY);

        assertEquals(1, first.loaderInvocations.get());
        assertEquals(1, second.loaderInvocations.get());
    }

    @Test
    public void testGetAccessorThrowsUnsupportedTypeExceptionForUncheckedLoadFailure() {
        final UncheckedFailureAccessorCache cache = new UncheckedFailureAccessorCache();

        try {
            cache.getAccessor(UNSUPPORTED_KEY);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorThrowsUnsupportedTypeExceptionForCheckedLoadFailure() {
        final CheckedFailureAccessorCache cache = new CheckedFailureAccessorCache();

        try {
            cache.getAccessor(STRING_KEY);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorPropagatesFailuresOnSubsequentCalls() {
        final UncheckedFailureAccessorCache cache = new UncheckedFailureAccessorCache();

        for (int i = 0; i < 2; i++) {
            try {
                cache.getAccessor("key-" + i);
                fail("Expected an UnsupportedTypeException");
            } catch (final UnsupportedTypeException e) {
                // expected every time
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // getAccessor(Object, Class)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorWithTypeReturnsExactType() {
        final TestAccessorCache cache = new TestAccessorCache();

        final TextAccessor accessor = cache.getAccessor(STRING_KEY, TextAccessor.class);

        assertNotNull(accessor);
        assertEquals(STRING_KEY, accessor.getText());
    }

    @Test
    public void testGetAccessorWithTypeForNumericModelObject() {
        final TestAccessorCache cache = new TestAccessorCache();

        final NumberAccessor accessor = cache.getAccessor(INTEGER_KEY, NumberAccessor.class);

        assertNotNull(accessor);
        assertEquals(INTEGER_KEY.intValue(), accessor.getNumber());
    }

    @Test
    public void testGetAccessorWithTypeAcceptsSupertype() {
        final TestAccessorCache cache = new TestAccessorCache();

        final IAccessor accessor = cache.getAccessor(STRING_KEY, IAccessor.class);

        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(TextAccessor.class));
    }

    @Test
    public void testGetAccessorWithTypeThrowsInvalidTypeExceptionOnMismatch() {
        final TestAccessorCache cache = new TestAccessorCache();

        try {
            cache.getAccessor(STRING_KEY, NumberAccessor.class);
            fail("Expected an InvalidTypeException");
        } catch (final InvalidTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorWithTypeThrowsInvalidTypeExceptionInReverseDirection() {
        final TestAccessorCache cache = new TestAccessorCache();

        try {
            cache.getAccessor(INTEGER_KEY, TextAccessor.class);
            fail("Expected an InvalidTypeException");
        } catch (final InvalidTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorWithTypeThrowsUnsupportedTypeExceptionForUnknownObject() {
        final UncheckedFailureAccessorCache cache = new UncheckedFailureAccessorCache();

        try {
            cache.getAccessor(UNSUPPORTED_KEY, TextAccessor.class);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    @Test
    public void testGetAccessorWithTypeThrowsUnsupportedTypeExceptionOnCheckedFailure() {
        final CheckedFailureAccessorCache cache = new CheckedFailureAccessorCache();

        try {
            cache.getAccessor(STRING_KEY, TextAccessor.class);
            fail("Expected an UnsupportedTypeException");
        } catch (final UnsupportedTypeException e) {
            // expected
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Consistency between both accessors
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testBothGetterAgreeOnTheLoadedAccessor() {
        final TestAccessorCache cache = new TestAccessorCache();

        final IAccessor untyped = cache.getAccessor(STRING_KEY);
        final TextAccessor typed = cache.getAccessor(STRING_KEY, TextAccessor.class);

        assertNotNull(untyped);
        assertThat(untyped.getClass(), Matchers.is(typed.getClass()));
        assertEquals(((TextAccessor) untyped).getText(), typed.getText());
    }

    @Test
    public void testCacheIsUsableThroughTheInterface() {
        final IAccessorCache cache = new TestAccessorCache();

        final IAccessor accessor = cache.getAccessor(STRING_KEY);
        final TextAccessor typed = cache.getAccessor(STRING_KEY, TextAccessor.class);

        assertNotNull(accessor);
        assertNotNull(typed);
        assertThat(typed, Matchers.sameInstance(accessor));
    }
}
