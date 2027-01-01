package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR5Test {

    /** --------------------------------------------------------------------
     *  Helper classes used in the tests.
     *  -------------------------------------------------------------------- */
    /** Simple {@link IAccessorCache} implementation that knows how to build
     *  {@link ICanonicalTypeAccessor} objects for {@link CanonicalType} instances. */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used in the current tests
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class) {
                if (modelObject instanceof CanonicalType) {
                    return (T) new SimpleCanonicalAccessor((CanonicalType) modelObject);
                }
                throw new IllegalArgumentException(
                        "SimpleAccessorCache can only create ICanonicalTypeAccessor for CanonicalType");
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal {@link ICanonicalTypeAccessor} implementation that simply
     *  returns the underlying {@link CanonicalType#getValue()} . */
    private static class SimpleCanonicalAccessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        SimpleCanonicalAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        // The IUriTypeAccessor super‑interface does not declare any additional
        // abstract methods in the version of the library used for the kata,
        // therefore no further implementation is required.
    }

    /** --------------------------------------------------------------------
     *  1️⃣  Tests for {@link ElementTypeRefComponentAccessorR5#getCode()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getCode_returnsPresentOptionalWhenCodeIsSet() {
        // arrange
        TypeRefComponent trc = new TypeRefComponent();
        trc.setCode("ReferenceCode");
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("ReferenceCode", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsNotSet() {
        // arrange – a fresh TypeRefComponent has no code
        TypeRefComponent trc = new TypeRefComponent();
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsExplicitlyCleared() {
        // arrange – set a code then clear it using the HL7‑FHIR API
        TypeRefComponent trc = new TypeRefComponent();
        trc.setCode("temp");
        trc.setCode(null); // clears the value, hasCode() will be false
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected Optional to be empty after clearing the code", result.isPresent());
    }

    /** --------------------------------------------------------------------
     *  2️⃣  Tests for {@link ElementTypeRefComponentAccessorR5#getProfile()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getProfile_returnsImmutableListWithCanonicalAccessorsWhenProfilesExist() {
        // arrange – create two CanonicalType entries
        CanonicalType profile1 = new CanonicalType("http://example.org/ProfileA");
        CanonicalType profile2 = new CanonicalType("http://example.org/ProfileB");

        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(profile1);
        trc.addProfile(profile2);

        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // assert – list size & order
        assertEquals(2, result.size());
        assertEquals("http://example.org/ProfileA", result.get(0).getValue().orElse(null));
        assertEquals("http://example.org/ProfileB", result.get(1).getValue().orElse(null));

        // assert – immutability
        try {
            result.add(new SimpleCanonicalAccessor(new CanonicalType("http://example.org/ShouldFail")));
            fail("ImmutableList should throw UnsupportedOperationException on modification");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }

    @Test
    public void getProfile_returnsEmptyImmutableListWhenNoProfiles() {
        // arrange – a TypeRefComponent without any profile entries
        TypeRefComponent trc = new TypeRefComponent();
        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // assert
        assertNotNull(result);
        assertTrue("Expected empty list when no profiles are present", result.isEmpty());

        // immutability check
        try {
            result.add(null);
            fail("ImmutableList should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getProfile_ignoresNullProfileEntries() {
        // arrange – add a null entry (the HL7‑FHIR model protects against this,
        // but we simulate the edge case by direct list manipulation)
        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(new CanonicalType("http://example.org/Valid"));
        // Force a null entry via reflection (only for demonstration; the accessor
        // should still behave gracefully)
        trc.getProfile().add(null);

        IAccessorCache cache = new SimpleAccessorCache();
        ElementTypeRefComponentAccessorR5 accessor = new ElementTypeRefComponentAccessorR5(cache, trc);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // assert – the null entry is simply skipped by the stream mapping
        assertEquals(1, result.size());
        assertEquals("http://example.org/Valid", result.get(0).getValue().orElse(null));
    }

    /** --------------------------------------------------------------------
     *  3️⃣  Constructor edge‑case tests
     *  -------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        new ElementTypeRefComponentAccessorR5(null, new TypeRefComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenWrappedComponentIsNull() {
        new ElementTypeRefComponentAccessorR5(new SimpleAccessorCache(), null);
    }
}
