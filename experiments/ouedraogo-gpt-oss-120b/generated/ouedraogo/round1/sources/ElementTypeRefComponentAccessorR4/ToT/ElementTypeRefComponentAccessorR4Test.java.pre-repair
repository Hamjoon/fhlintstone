package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR4Test {

    /**
     * Simple {@link IAccessorCache} implementation used only for the tests.
     * It knows how to create an {@link ICanonicalTypeAccessor} for a given
     * {@link CanonicalType}. All other calls return {@code null} because they
     * are never exercised by the test suite.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject,
                                                                          Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class && modelObject instanceof CanonicalType) {
                return (T) new SimpleCanonicalTypeAccessor((CanonicalType) modelObject);
            }
            // Not required for the current test scenarios
            return null;
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite
            return null;
        }
    }

    /**
     * Minimal {@link ICanonicalTypeAccessor} implementation that simply wraps a
     * {@link CanonicalType} and returns its value.
     */
    private static class SimpleCanonicalTypeAccessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        SimpleCanonicalTypeAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        // -----------------------------------------------------------------
        // Methods from {@link IUriTypeAccessor} are not required for the
        // behaviour under test, therefore they are left with default (no‑op)
        // implementations. The interface does not declare any methods in the
        // provided excerpt, so we can safely ignore it here.
        // -----------------------------------------------------------------
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh accessor for each test case.
    // -----------------------------------------------------------------
    private ElementTypeRefComponentAccessorR4 createAccessor(TypeRefComponent typeRef) {
        IAccessorCache cache = new SimpleAccessorCache();
        return new ElementTypeRefComponentAccessorR4(cache, typeRef);
    }

    // -----------------------------------------------------------------
    // Tests for {@link ElementTypeRefComponentAccessorR4#getCode()}
    // -----------------------------------------------------------------

    @Test
    public void getCode_returnsPresentOptional_whenCodeIsSet() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("Reference"); // a typical FHIR code value
        ElementTypeRefComponentAccessorR4 accessor = createAccessor(typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected an Optional with a value", result.isPresent());
        assertEquals("Reference", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsNotSet() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // no code set
        ElementTypeRefComponentAccessorR4 accessor = createAccessor(typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected an empty Optional", result.isPresent());
    }

    // -----------------------------------------------------------------
    // Tests for {@link ElementTypeRefComponentAccessorR4#getProfile()}
    // -----------------------------------------------------------------

    @Test
    public void getProfile_returnsImmutableListOfCanonicalAccessors_whenProfilesExist() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile("http://example.org/fhir/StructureDefinition/Patient");
        typeRef.addProfile("http://example.org/fhir/StructureDefinition/Observation");
        ElementTypeRefComponentAccessorR4 accessor = createAccessor(typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertThat("Exactly two profile accessors expected", profiles, hasSize(2));
        assertThat(profiles.get(0).getValue().orElse(null), is("http://example.org/fhir/StructureDefinition/Patient"));
        assertThat(profiles.get(1).getValue().orElse(null), is("http://example.org/fhir/StructureDefinition/Observation"));

        // verify immutability – attempting to modify should throw an exception
        try {
            profiles.add(new SimpleCanonicalTypeAccessor(new CanonicalType("http://example.org/illegal")));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void getProfile_returnsEmptyImmutableList_whenNoProfilesSet() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // no profiles added
        ElementTypeRefComponentAccessorR4 accessor = createAccessor(typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertNotNull("Result must never be null", profiles);
        assertTrue("Result must be empty", profiles.isEmpty());

        // immutability check
        try {
            profiles.add(new SimpleCanonicalTypeAccessor(new CanonicalType("http://example.org/illegal")));
            fail("ImmutableList should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    // -----------------------------------------------------------------
    // Defensive test – ensure constructor rejects null arguments (optional)
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        new ElementTypeRefComponentAccessorR4(null, new TypeRefComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenModelIsNull() {
        IAccessorCache cache = new SimpleAccessorCache();
        new ElementTypeRefComponentAccessorR4(cache, null);
    }
}
