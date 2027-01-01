package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ValueSetAccessorR5}.
 *
 * <p>The tests cover the four public accessor methods:
 * <ul>
 *   <li>{@link ValueSetAccessorR5#getName()}</li>
 *   <li>{@link ValueSetAccessorR5#getUrl()}</li>
 *   <li>{@link ValueSetAccessorR5#getDescription()}</li>
 *   <li>{@link ValueSetAccessorR5#getCompose()}</li>
 * </ul>
 *
 * <p>All tests use real FHIR {@link ValueSet} objects and a tiny in‑memory
 * {@link IAccessorCache} implementation. No external mocking frameworks are used,
 * respecting the requirement to construct real objects only.
 */
public class ValueSetAccessorR5Test {

    /** Simple in‑memory cache that records the arguments it receives and returns a dummy accessor. */
    private static class TestCache implements IAccessorCache {
        private Object lastModelObject;
        private Class<?> lastAccessorType;

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not required for the current tests.
            throw new UnsupportedOperationException("Single‑argument getAccessor not used in tests");
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            this.lastModelObject = modelObject;
            this.lastAccessorType = accessorType;

            // The only accessor type needed for the tests is IValueSetComposeComponentAccessor.
            if (IValueSetComposeComponentAccessor.class.equals(accessorType)) {
                return (T) new DummyComposeAccessor();
            }

            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        Object getLastModelObject() {
            return lastModelObject;
        }

        Class<?> getLastAccessorType() {
            return lastAccessorType;
        }
    }

    /** Minimal concrete implementation of {@link IValueSetComposeComponentAccessor}. */
    private static class DummyComposeAccessor implements IValueSetComposeComponentAccessor {
        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of(); // empty list – sufficient for the test
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return ImmutableList.of(); // empty list – sufficient for the test
        }

        // The super‑interfaces of IValueSetComposeComponentAccessor are not defined in the
        // supplied API snippet. They are assumed to be either marker interfaces or to provide
        // default methods, therefore no additional overrides are required for compilation.
    }

    private TestCache cache;

    @Before
    public void setUp() {
        cache = new TestCache();
    }

    /* --------------------------------------------------------------------- *
     *  getName() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetName_WhenNameIsSet_ReturnsOptionalWithName() {
        ValueSet vs = new ValueSet();
        vs.setName("TestValueSet");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> name = accessor.getName();

        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestValueSet", name.get());
    }

    @Test
    public void testGetName_WhenNameIsNotSet_ReturnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no name set

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> name = accessor.getName();

        assertFalse("Name should be empty", name.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  getUrl() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetUrl_WhenUrlIsSet_ReturnsOptionalWithUrl() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/Test");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> url = accessor.getUrl();

        assertTrue("URL should be present", url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/Test", url.get());
    }

    @Test
    public void testGetUrl_WhenUrlIsNotSet_ReturnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no URL

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> url = accessor.getUrl();

        assertFalse("URL should be empty", url.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  getDescription() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetDescription_WhenDescriptionIsSet_ReturnsOptionalWithDescription() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A description for the test ValueSet.");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> description = accessor.getDescription();

        assertTrue("Description should be present", description.isPresent());
        assertEquals("A description for the test ValueSet.", description.get());
    }

    @Test
    public void testGetDescription_WhenDescriptionIsNotSet_ReturnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // no description

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<String> description = accessor.getDescription();

        assertFalse("Description should be empty", description.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  getCompose() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetCompose_WhenComposeIsSet_ReturnsOptionalWithAccessor() {
        ValueSet vs = new ValueSet();
        // Initialise the compose component (the builder API of FHIR R5)
        ValueSet.ValueSetComposeComponent compose = vs.getCompose();
        compose.addInclude().setSystem("http://loinc.org"); // make it non‑empty (optional)

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<IValueSetComposeComponentAccessor> composeOpt = accessor.getCompose();

        assertTrue("Compose accessor should be present", composeOpt.isPresent());

        // Verify that the cache was called with the exact model object and the correct accessor type.
        assertSame("Cache should have received the same compose instance",
                compose, cache.getLastModelObject());
        assertEquals("Cache should have been asked for IValueSetComposeComponentAccessor",
                IValueSetComposeComponentAccessor.class, cache.getLastAccessorType());
    }

    @Test
    public void testGetCompose_WhenComposeIsNotSet_ReturnsEmptyOptional() {
        ValueSet vs = new ValueSet(); // compose not initialised (hasCompose() == false)

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, vs);
        Optional<IValueSetComposeComponentAccessor> composeOpt = accessor.getCompose();

        assertFalse("Compose accessor should be empty", composeOpt.isPresent());

        // Cache must not have been consulted.
        assertNull("Cache should not have been called", cache.getLastModelObject());
        assertNull("Cache should not have been called", cache.getLastAccessorType());
    }
}
