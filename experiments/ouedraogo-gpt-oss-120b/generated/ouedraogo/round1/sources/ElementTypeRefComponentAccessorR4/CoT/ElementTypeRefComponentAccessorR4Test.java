package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR4Test {

    /** -----------------------------------------------------------------
     *  Helper stub implementations
     *  ----------------------------------------------------------------- */

    /** Simple stub for ICanonicalTypeAccessor that wraps a CanonicalType. */
    private static class StubCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType canonical;

        StubCanonicalTypeAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }
    }

    /**
     *  Very small in‑memory cache used only for the tests.
     *  It returns a {@link StubCanonicalTypeAccessor} for any
     *  {@link CanonicalType} request and otherwise returns {@code null}.
     */
    private static class StubAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();
        private int accessorCalls = 0;   // counts calls to getAccessor(Object, Class)

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            accessorCalls++;
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                // create a new accessor each time – the test only cares that it is returned
                return (T) new StubCanonicalTypeAccessor((CanonicalType) modelObject);
            }
            return null;
        }

        int getAccessorCalls() {
            return accessorCalls;
        }
    }

    /** -----------------------------------------------------------------
     *  Public methods of ElementTypeRefComponentAccessorR4
     *  -----------------------------------------------------------------
     *
     *  1. Optional<String> getCode()
     *  2. ImmutableList<ICanonicalTypeAccessor> getProfile()
     */

    /** --------------------  getCode() basic tests  -------------------- */

    @Test
    public void testGetCode_whenCodeIsPresent_returnsOptionalWithValue() {
        // arrange
        StubAccessorCache cache = new StubAccessorCache();
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("ReferenceCode");

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Optional should be present when code is set", result.isPresent());
        assertEquals("ReferenceCode", result.get());
    }

    @Test
    public void testGetCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // arrange
        StubAccessorCache cache = new StubAccessorCache();
        TypeRefComponent typeRef = new TypeRefComponent(); // no code set

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Optional should be empty when code is not set", result.isPresent());
    }

    /** --------------------  getProfile() basic tests  -------------------- */

    @Test
    public void testGetProfile_whenNoProfiles_returnsEmptyImmutableList() {
        // arrange
        StubAccessorCache cache = new StubAccessorCache();
        TypeRefComponent typeRef = new TypeRefComponent(); // no profile added

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
        // verify that cache was never asked for an accessor
        assertEquals(0, cache.getAccessorCalls());
    }

    @Test
    public void testGetProfile_whenProfilesExist_returnsImmutableListOfAccessors() {
        // arrange
        StubAccessorCache cache = new StubAccessorCache();
        TypeRefComponent typeRef = new TypeRefComponent();

        CanonicalType profile1 = new CanonicalType("http://example.org/profile1");
        CanonicalType profile2 = new CanonicalType("http://example.org/profile2");
        typeRef.addProfile(profile1);
        typeRef.addProfile(profile2);

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert list size & immutability
        assertThat(profiles, hasSize(2));
        assertThat(profiles.get(0).getValue().orElse(""), is("http://example.org/profile1"));
        assertThat(profiles.get(1).getValue().orElse(""), is("http://example.org/profile2"));

        // the list should be immutable – attempting to modify must throw
        try {
            profiles.add(new StubCanonicalTypeAccessor(new CanonicalType("dummy")));
            fail("ImmutableList should throw UnsupportedOperationException on add()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // cache should have been called exactly twice (once per profile)
        assertEquals(2, cache.getAccessorCalls());
    }

    /** --------------------  Edge‑case tests for getProfile() -------------------- */

    @Test
    public void testGetProfile_whenProfileContainsNull_isSkippedGracefully() {
        // arrange
        StubAccessorCache cache = new StubAccessorCache();
        TypeRefComponent typeRef = new TypeRefComponent();

        // add a real profile and a null entry (simulated by directly manipulating the list)
        CanonicalType profile = new CanonicalType("http://example.org/valid");
        typeRef.addProfile(profile);
        // The FHIR model does not allow null entries, but we simulate a malformed state:
        // using reflection to inject a null into the internal list (only for test robustness)
        try {
            java.lang.reflect.Field f = TypeRefComponent.class.getDeclaredField("profile");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<CanonicalType> list = (java.util.List<CanonicalType>) f.get(typeRef);
            list.add(null);
        } catch (Exception e) {
            // If reflection fails, we simply abort the test – the scenario is optional.
            return;
        }

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert that only the non‑null profile is turned into an accessor
        assertThat(profiles, hasSize(1));
        assertThat(profiles.get(0).getValue().orElse(""), is("http://example.org/valid"));
        // cache should have been called once (null entry ignored)
        assertEquals(1, cache.getAccessorCalls());
    }

    /** --------------------  Constructor sanity check -------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_withNullCache_throwsNPE() {
        // The class does not explicitly check for null, but the super‑class
        // (ElementAccessorR4) will pass the null to BaseAccessorR4 which
        // stores it; later calls on the cache would cause NPE.
        // This test ensures that a null cache leads to a failure early
        // when a method that needs the cache is invoked.
        TypeRefComponent typeRef = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(null, typeRef);
        // trigger cache usage
        accessor.getProfile();
    }
}
