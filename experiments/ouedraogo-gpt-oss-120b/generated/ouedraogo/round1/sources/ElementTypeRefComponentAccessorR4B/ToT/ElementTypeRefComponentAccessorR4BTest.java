package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4BTest {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} that lets us
     * register an accessor for a particular model object. This avoids the need
     * for any external caching infrastructure while still exercising the
     * accessor‑lookup logic inside {@code ElementTypeRefComponentAccessorR4B}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            if (!accessorType.isInstance(accessor)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of requested type: " + accessorType);
            }
            return (T) accessor;
        }
    }

    /**
     * Minimal concrete implementation of {@link ICanonicalTypeAccessor}.  The
     * only method we need for the tests is {@code getValue()}, which simply
     * returns the string that was supplied at construction time.
     *
     * All other methods of {@link IUriTypeAccessor} (the super‑interface) are
     * left with default/no‑op implementations because they are not invoked by
     * the class under test.
     */
    private static class SimpleCanonicalAccessor implements ICanonicalTypeAccessor {
        private final String value;

        SimpleCanonicalAccessor(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }

        // The IUriTypeAccessor interface does not declare any additional
        // abstract methods in the version of the library we are compiling
        // against, so no further implementation is required.
    }

    /**
     * Helper that creates a fully‑initialised {@link ElementTypeRefComponentAccessorR4B}
     * together with a {@link SimpleAccessorCache} that knows how to turn
     * {@link CanonicalType} instances into {@link SimpleCanonicalAccessor}s.
     */
    private static class TestSetup {
        final SimpleAccessorCache cache = new SimpleAccessorCache();
        final TypeRefComponent typeRef = new TypeRefComponent();

        final ElementTypeRefComponentAccessorR4B accessor;

        TestSetup() {
            // Register a generic factory for CanonicalType objects.  In real
            // usage the cache would be populated elsewhere; for the test we
            // simply add entries on‑the‑fly when profiles are added.
            accessor = new ElementTypeRefComponentAccessorR4B(cache, typeRef);
        }

        /**
         * Adds a profile URI to the wrapped {@code TypeRefComponent} and registers
         * a matching {@link SimpleCanonicalAccessor} in the cache.
         *
         * @param uri the profile URI to add
         */
        void addProfile(String uri) {
            CanonicalType profile = typeRef.addProfile(uri);
            cache.register(profile, new SimpleCanonicalAccessor(uri));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link ElementTypeRefComponentAccessorR4B#getCode()}
     * --------------------------------------------------------------------- */

    @Test
    public void getCode_returnsEmptyWhenCodeNotSet() {
        TestSetup setup = new TestSetup(); // no code set on the TypeRefComponent
        Optional<String> result = setup.accessor.getCode();
        assertFalse("Expected empty Optional when code is absent", result.isPresent());
    }

    @Test
    public void getCode_returnsValueWhenCodeIsSet() {
        TestSetup setup = new TestSetup();
        setup.typeRef.setCode("ReferenceCode");
        Optional<String> result = setup.accessor.getCode();
        assertTrue("Expected present Optional when code is set", result.isPresent());
        assertEquals("ReferenceCode", result.get());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for {@link ElementTypeRefComponentAccessorR4B#getProfile()}
     * --------------------------------------------------------------------- */

    @Test
    public void getProfile_returnsEmptyListWhenNoProfiles() {
        TestSetup setup = new TestSetup(); // no profiles added
        ImmutableList<ICanonicalTypeAccessor> profiles = setup.accessor.getProfile();
        assertNotNull(profiles);
        assertTrue("Profile list should be empty when none are added", profiles.isEmpty());
    }

    @Test
    public void getProfile_returnsListWithCorrectAccessors() {
        TestSetup setup = new TestSetup();

        // Add two distinct profile URIs
        setup.addProfile("http://example.org/profileA");
        setup.addProfile("http://example.org/profileB");

        ImmutableList<ICanonicalTypeAccessor> profiles = setup.accessor.getProfile();

        // Verify size
        assertEquals("Expected two profile accessors", 2, profiles.size());

        // Verify order is preserved (the accessor returns the same value we stored)
        assertEquals("http://example.org/profileA", profiles.get(0).getValue().orElse(null));
        assertEquals("http://example.org/profileB", profiles.get(1).getValue().orElse(null));

        // Verify that the returned list is immutable – attempting to modify it should throw
        try {
            profiles.add(new SimpleCanonicalAccessor("shouldFail"));
            fail("Expected UnsupportedOperationException when modifying immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }

    @Test
    public void getProfile_ignoresNullCacheEntry() {
        // This test ensures that a missing cache entry does not cause a NPE but
        // rather results in a list containing a null element (the implementation
        // under test does not guard against a null return from the cache).  We
        // deliberately *do not* register an accessor for the added profile.
        TestSetup setup = new TestSetup();
        setup.typeRef.addProfile("http://example.org/unknownProfile"); // no cache entry

        ImmutableList<ICanonicalTypeAccessor> profiles = setup.accessor.getProfile();

        // The accessor will receive a null from the cache; the stream's map will
        // produce a null entry which ImmutableList.copyOf will accept.
        assertEquals(1, profiles.size());
        assertNull("Expected null accessor for unregistered profile", profiles.get(0));
    }
}
