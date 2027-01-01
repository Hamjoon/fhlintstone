package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ValueSetAccessorR5}.
 *
 * The tests verify the behaviour of the four public accessor methods:
 * <ul>
 *   <li>{@link ValueSetAccessorR5#getName()}</li>
 *   <li>{@link ValueSetAccessorR5#getUrl()}</li>
 *   <li>{@link ValueSetAccessorR5#getDescription()}</li>
 *   <li>{@link ValueSetAccessorR5#getCompose()}</li>
 * </ul>
 *
 * A minimal {@link IAccessorCache} implementation is provided inside the test
 * class so that real {@link ValueSet} instances can be wrapped without using any
 * mocking framework.
 */
public class ValueSetAccessorR5Test {

    /**
     * Simple {@link IAccessorCache} implementation used by the tests.
     *
     * It returns a {@link SimpleComposeAccessor} when the requested type is
     * {@link IValueSetComposeComponentAccessor}. For all other requests it returns
     * {@code null} – the tests never ask for anything else.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IValueSetComposeComponentAccessor.class) {
                // The modelObject is expected to be a ValueSet.ValueSetComposeComponent.
                return (T) new SimpleComposeAccessor((ValueSet.ValueSetComposeComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Minimal implementation of {@link IValueSetComposeComponentAccessor}.
     *
     * The accessor simply returns empty immutable lists for both
     * {@code getInclude()} and {@code getExclude()} – the behaviour of these
     * methods is not exercised by {@link ValueSetAccessorR5}, but the interface
     * must be satisfied.
     */
    private static class SimpleComposeAccessor implements IValueSetComposeComponentAccessor {

        private final ValueSet.ValueSetComposeComponent composeComponent;

        SimpleComposeAccessor(ValueSet.ValueSetComposeComponent composeComponent) {
            this.composeComponent = composeComponent;
        }

        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public com.google.common.collect.ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return com.google.common.collect.ImmutableList.of();
        }

        // The remaining methods come from the super‑interfaces.  They are not
        // required for the current test suite, so we provide default
        // implementations that simply return empty collections or {@code null}.
        @Override
        public com.google.common.collect.ImmutableList<IPropertyAccessor> children() {
            return com.google.common.collect.ImmutableList.of();
        }

        @Override
        public java.util.Optional<IPropertyAccessor> getChildByName(String name) {
            return java.util.Optional.empty();
        }

        @Override
        public String toString() {
            return "SimpleComposeAccessor{" + composeComponent + '}';
        }
    }

    private final IAccessorCache cache = new SimpleAccessorCache();

    /** Helper that builds a {@link ValueSet} with the supplied fields. */
    private static ValueSet buildValueSet(String name, String url, String description, boolean withCompose) {
        ValueSet vs = new ValueSet();
        if (name != null) {
            vs.setName(name);
        }
        if (url != null) {
            vs.setUrl(url);
        }
        if (description != null) {
            vs.setDescription(description);
        }
        if (withCompose) {
            ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
            // Leaving include / exclude empty – they are not needed for the tests.
            vs.setCompose(compose);
        }
        return vs;
    }

    // -------------------------------------------------------------------------
    // Tests for getName()
    // -------------------------------------------------------------------------

    @Test
    public void getName_returnsNameWhenPresent() {
        ValueSet vs = buildValueSet("TestName", null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getName();

        assertTrue("Expected name to be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void getName_returnsEmptyWhenAbsent() {
        ValueSet vs = buildValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getName();

        assertFalse("Expected name to be absent", result.isPresent());
    }

    @Test
    public void getName_returnsEmptyWhenNameIsEmptyString() {
        // According to the FHIR model, an empty string is considered “not set”.
        ValueSet vs = buildValueSet("", null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getName();

        // The underlying {@code hasName()} returns false for an empty string,
        // therefore we expect an empty Optional.
        assertFalse("Empty string should be treated as absent", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getUrl()
    // -------------------------------------------------------------------------

    @Test
    public void getUrl_returnsUrlWhenPresent() {
        ValueSet vs = buildValueSet(null, "http://example.org/vs", null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/vs", result.get());
    }

    @Test
    public void getUrl_returnsEmptyWhenAbsent() {
        ValueSet vs = buildValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getDescription()
    // -------------------------------------------------------------------------

    @Test
    public void getDescription_returnsDescriptionWhenPresent() {
        ValueSet vs = buildValueSet(null, null, "A test description", false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A test description", result.get());
    }

    @Test
    public void getDescription_returnsEmptyWhenAbsent() {
        ValueSet vs = buildValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for getCompose()
    // -------------------------------------------------------------------------

    @Test
    public void getCompose_returnsAccessorWhenComposeIsPresent() {
        ValueSet vs = buildValueSet(null, null, null, true);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertTrue("Compose accessor should be present", result.isPresent());
        // Verify that the returned accessor is the one produced by our cache.
        assertTrue("Returned accessor must be an instance of SimpleComposeAccessor",
                result.get() instanceof SimpleComposeAccessor);
    }

    @Test
    public void getCompose_returnsEmptyWhenComposeIsAbsent() {
        ValueSet vs = buildValueSet(null, null, null, false);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse("Compose accessor should be absent", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // Combined scenario – verify that all optionals are independent.
    // -------------------------------------------------------------------------

    @Test
    public void allOptionalsWorkTogether() {
        ValueSet vs = buildValueSet("CombinedName", "http://example.org/combined", "Combined description", true);
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);

        assertEquals(Optional.of("CombinedName"), accessor.getName());
        assertEquals(Optional.of("http://example.org/combined"), accessor.getUrl());
        assertEquals(Optional.of("Combined description"), accessor.getDescription());
        assertTrue("Compose should be present", accessor.getCompose().isPresent());
    }
}
