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
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR4BTest {

    /* -------------------------------------------------
     *  Helper / Stub implementations
     * ------------------------------------------------- */

    /**
     * Very small stub of {@link ICanonicalTypeAccessor}. It simply
     * wraps a {@link CanonicalType} and returns its value via {@link #getValue()}.
     */
    private static class CanonicalTypeAccessorStub implements ICanonicalTypeAccessor {
        private final CanonicalType canonical;

        CanonicalTypeAccessorStub(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }
    }

    /**
     * Stub {@link IAccessorCache}. It stores a mapping from model objects
     * to accessor instances supplied by the test. Only the generic
     * {@code getAccessor(Object, Class<T>)} overload is required for this
     * test suite.
     */
    private static class AccessorCacheStub implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        /** Register an accessor for a given model object. */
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
            // Simple cast – the test guarantees the correct type.
            return (T) accessor;
        }
    }

    /* -------------------------------------------------
     *  Public methods of ElementTypeRefComponentAccessorR4B
     * -------------------------------------------------
     *
     * 1. ElementTypeRefComponentAccessorR4B(IAccessorCache cache,
     *                                      TypeRefComponent typeRefComponent)
     *
     * 2. Optional<String> getCode()
     *
     * 3. ImmutableList<ICanonicalTypeAccessor> getProfile()
     *
     * ------------------------------------------------- */

    /*** BASIC TESTS ***/

    @Test
    public void constructor_shouldCreateInstance_withoutException() {
        AccessorCacheStub cache = new AccessorCacheStub();
        TypeRefComponent component = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);
        assertNotNull(accessor);
    }

    @Test
    public void getCode_whenCodeIsPresent_returnsOptionalWithValue() {
        // Arrange
        AccessorCacheStub cache = new AccessorCacheStub();
        TypeRefComponent component = new TypeRefComponent();
        component.setCode("string"); // set a valid code

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("string", result.get());
    }

    @Test
    public void getCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // Arrange
        AccessorCacheStub cache = new AccessorCacheStub();
        TypeRefComponent component = new TypeRefComponent(); // no code set

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act
        Optional<String> result = accessor.getCode();

        // Assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getProfile_whenNoProfile_returnsEmptyImmutableList() {
        // Arrange
        AccessorCacheStub cache = new AccessorCacheStub();
        TypeRefComponent component = new TypeRefComponent(); // empty profile list

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
    }

    @Test
    public void getProfile_whenProfilesExist_returnsWrappedAccessors() {
        // Arrange
        AccessorCacheStub cache = new AccessorCacheStub();

        // Create two CanonicalType instances
        CanonicalType profile1 = new CanonicalType("http://example.org/profile1");
        CanonicalType profile2 = new CanonicalType("http://example.org/profile2");

        // Register corresponding stub accessors in the cache
        cache.register(profile1, new CanonicalTypeAccessorStub(profile1));
        cache.register(profile2, new CanonicalTypeAccessorStub(profile2));

        // Build the TypeRefComponent with the two profiles
        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(profile1);
        component.addProfile(profile2);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert
        assertNotNull(profiles);
        assertEquals(2, profiles.size());

        // Verify that each accessor returns the expected URI value
        assertThat(profiles.get(0).getValue().orElse(""), is("http://example.org/profile1"));
        assertThat(profiles.get(1).getValue().orElse(""), is("http://example.org/profile2"));
    }

    /*** EDGE‑CASE / EXCEPTION TESTS ***/

    @Test(expected = NullPointerException.class)
    public void constructor_withNullCache_throwsNullPointerException() {
        // The class does not guard against a null cache; the super‑constructor
        // will eventually dereference it, leading to NPE.
        new ElementTypeRefComponentAccessorR4B(null, new TypeRefComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_withNullComponent_throwsNullPointerException() {
        // The super‑constructor expects a non‑null Element; passing null should NPE.
        AccessorCacheStub cache = new AccessorCacheStub();
        new ElementTypeRefComponentAccessorR4B(cache, null);
    }

    @Test
    public void getProfile_returnsImmutableList_cannotBeModified() {
        // Arrange
        AccessorCacheStub cache = new AccessorCacheStub();

        CanonicalType profile = new CanonicalType("http://example.org/profile");
        cache.register(profile, new CanonicalTypeAccessorStub(profile));

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(profile);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Assert immutability
        try {
            profiles.add(new CanonicalTypeAccessorStub(new CanonicalType("http://example.org/other")));
            fail("Expected UnsupportedOperationException when modifying the ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // success
        }
    }

    @Test
    public void getProfile_whenCacheReturnsNullAccessor_throwsNullPointerException() {
        // Arrange: cache does NOT contain an accessor for the profile object
        AccessorCacheStub cache = new AccessorCacheStub();

        CanonicalType profile = new CanonicalType("http://example.org/missing");
        // Note: we intentionally do NOT register the accessor

        TypeRefComponent component = new TypeRefComponent();
        component.addProfile(profile);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(cache, component);

        // Act & Assert
        try {
            accessor.getProfile();
            fail("Expected NullPointerException because cache returned null accessor");
        } catch (NullPointerException e) {
            // Expected path – the implementation does not guard against null.
        }
    }
}
