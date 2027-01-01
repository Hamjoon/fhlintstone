package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.google.common.collect.ImmutableList;

/**
 * Unit tests for {@link ValueSetAccessorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and constructors</li>
 *   <li>Normal behaviour (properties present)</li>
 *   <li>Edge cases (properties absent)</li>
 *   <li>Interaction with {@link IAccessorCache} for the compose component</li>
 * </ul>
 */
public class ValueSetAccessorR5Test {

    /* -------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------- */

    /** Minimal stub for {@link IValueSetComposeComponentAccessor}. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of();
        }
    }

    /**
     * Simple {@link IAccessorCache} implementation that records the arguments
     * passed to {@code getAccessor(Object, Class)} and returns a supplied
     * {@link IValueSetComposeComponentAccessor} when requested.
     */
    private static class RecordingAccessorCache implements IAccessorCache {
        Object lastModelObject;
        Class<?> lastRequestedClass;
        final IValueSetComposeComponentAccessor composeToReturn;

        RecordingAccessorCache(IValueSetComposeComponentAccessor composeToReturn) {
            this.composeToReturn = composeToReturn;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current tests – return null.
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastRequestedClass = accessorType;
            if (accessorType.isInstance(composeToReturn)) {
                return (T) composeToReturn;
            }
            return null;
        }
    }

    /* -------------------------------------------------
     *  Public methods of ValueSetAccessorR5
     * -------------------------------------------------
     *
     * 1. public ValueSetAccessorR5(IAccessorCache cache, ValueSet valueSet)
     * 2. public Optional<String> getName()
     * 3. public Optional<String> getUrl()
     * 4. public Optional<String> getDescription()
     * 5. public Optional<IValueSetComposeComponentAccessor> getCompose()
     *
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void constructor_acceptsNonNullArguments() {
        IAccessorCache cache = new RecordingAccessorCache(null);
        ValueSet vs = new ValueSet();
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        assertNotNull(accessor);
    }

    @Test
    public void getName_returnsPresentWhenNameIsSet() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> name = accessor.getName();
        assertTrue(name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void getName_returnsEmptyWhenNameIsNotSet() {
        ValueSet vs = new ValueSet(); // no name set

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> name = accessor.getName();
        assertFalse(name.isPresent());
    }

    @Test
    public void getUrl_returnsPresentWhenUrlIsSet() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> url = accessor.getUrl();
        assertTrue(url.isPresent());
        assertEquals("http://example.org/ValueSet", url.get());
    }

    @Test
    public void getUrl_returnsEmptyWhenUrlIsNotSet() {
        ValueSet vs = new ValueSet(); // no URL

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> url = accessor.getUrl();
        assertFalse(url.isPresent());
    }

    @Test
    public void getDescription_returnsPresentWhenDescriptionIsSet() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A sample description");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> desc = accessor.getDescription();
        assertTrue(desc.isPresent());
        assertEquals("A sample description", desc.get());
    }

    @Test
    public void getDescription_returnsEmptyWhenDescriptionIsNotSet() {
        ValueSet vs = new ValueSet(); // no description

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(new RecordingAccessorCache(null), vs);

        Optional<String> desc = accessor.getDescription();
        assertFalse(desc.isPresent());
    }

    @Test
    public void getCompose_returnsPresentWhenComposeIsSet_andUsesCache() {
        // Arrange: create a ValueSet with a compose component
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        // Our dummy compose accessor that the cache will return
        DummyComposeAccessor dummyComposeAccessor = new DummyComposeAccessor();

        // Recording cache that will return the dummy accessor
        RecordingAccessorCache cache = new RecordingAccessorCache(dummyComposeAccessor);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        // Act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // Assert that Optional is present and contains the dummy accessor
        assertTrue(result.isPresent());
        assertSame(dummyComposeAccessor, result.get());

        // Verify that the cache was called with the correct arguments
        assertSame(compose, cache.lastModelObject);
        assertEquals(IValueSetComposeComponentAccessor.class, cache.lastRequestedClass);
    }

    @Test
    public void getCompose_returnsEmptyWhenComposeIsNotSet() {
        ValueSet vs = new ValueSet(); // no compose component

        // Cache should never be consulted in this path; we can supply a cache that would fail if called
        IAccessorCache cache = new RecordingAccessorCache(null);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        assertFalse(result.isPresent());
    }

    /* -------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        new ValueSetAccessorR5(null, new ValueSet());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenValueSetIsNull() {
        new ValueSetAccessorR5(new RecordingAccessorCache(null), null);
    }

    @Test
    public void getCompose_handlesCacheReturningNullGracefully() {
        // Arrange a compose component but a cache that returns null instead of an accessor
        ValueSet vs = new ValueSet();
        vs.setCompose(new ValueSet.ValueSetComposeComponent());

        RecordingAccessorCache cache = new RecordingAccessorCache(null) {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                // Simulate a cache that cannot find an accessor (returns null)
                this.lastModelObject = modelObject;
                this.lastRequestedClass = accessorType;
                return null;
            }
        };

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        // Act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // Assert – the method should still return an empty Optional rather than throwing
        assertFalse(result.isPresent());
        assertSame(vs.getCompose(), cache.lastModelObject);
        assertEquals(IValueSetComposeComponentAccessor.class, cache.lastRequestedClass);
    }
}
