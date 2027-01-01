package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4Test {

    /**
     * Very small concrete implementation of {@link IAccessorCache} that knows how to
     * produce an {@link ICanonicalTypeAccessor} for a {@link CanonicalType}.  All
     * other accessor requests are rejected with an {@link IllegalArgumentException}
     * – this mirrors the behaviour we expect from a correctly‑configured cache.
     */
    private static class TestAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class) {
                // modelObject is a CanonicalType coming from TypeRefComponent.getProfile()
                CanonicalType ct = (CanonicalType) modelObject;
                ICanonicalTypeAccessor accessor = new ICanonicalTypeAccessor() {
                    @Override
                    public Optional<String> getValue() {
                        // CanonicalType#getValue() returns the URI string (may be null)
                        return Optional.ofNullable(ct.getValue());
                    }
                };
                return (T) accessor;
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            throw new UnsupportedOperationException("Not used in these tests");
        }
    }

    // -------------------------------------------------------------------------
    // Constructor sanity check
    // -------------------------------------------------------------------------
    @Test
    public void testConstructorCreatesInstance() {
        IAccessorCache cache = new TestAccessorCache();
        TypeRefComponent trc = new TypeRefComponent();
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, trc);
        assertNotNull("Accessor should be instantiated", accessor);
    }

    // -------------------------------------------------------------------------
    // getCode() – normal and edge cases
    // -------------------------------------------------------------------------
    @Test
    public void testGetCode_WithCode() {
        IAccessorCache cache = new TestAccessorCache();
        TypeRefComponent trc = new TypeRefComponent();
        trc.setCode("string");               // hasCode() will now be true
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, trc);

        Optional<String> result = accessor.getCode();
        assertTrue("Optional should be present when code is set", result.isPresent());
        assertEquals("Returned code must match the one set on the model", "string", result.get());
    }

    @Test
    public void testGetCode_WithoutCode() {
        IAccessorCache cache = new TestAccessorCache();
        TypeRefComponent trc = new TypeRefComponent(); // no code set → hasCode() == false
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, trc);

        Optional<String> result = accessor.getCode();
        assertFalse("Optional should be empty when code is not set", result.isPresent());
    }

    // -------------------------------------------------------------------------
    // getProfile() – normal and edge cases
    // -------------------------------------------------------------------------
    @Test
    public void testGetProfile_WithProfiles() {
        IAccessorCache cache = new TestAccessorCache();

        // Build a TypeRefComponent that contains two profile URIs
        TypeRefComponent trc = new TypeRefComponent();
        CanonicalType p1 = new CanonicalType("http://example.org/fhir/StructureDefinition/A");
        CanonicalType p2 = new CanonicalType("http://example.org/fhir/StructureDefinition/B");
        trc.addProfile(p1);
        trc.addProfile(p2);

        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, trc);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Expect exactly two accessors, in the same order
        assertEquals("Profile list size must match the number added", 2, profiles.size());

        assertEquals("First profile URI must be preserved",
                "http://example.org/fhir/StructureDefinition/A",
                profiles.get(0).getValue().orElse(null));

        assertEquals("Second profile URI must be preserved",
                "http://example.org/fhir/StructureDefinition/B",
                profiles.get(1).getValue().orElse(null));
    }

    @Test
    public void testGetProfile_WithoutProfiles() {
        IAccessorCache cache = new TestAccessorCache();
        TypeRefComponent trc = new TypeRefComponent(); // no profiles added
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(cache, trc);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        assertTrue("When no profiles are present the returned list must be empty",
                profiles.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Defensive test – cache does not know how to create the requested accessor
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testGetProfile_UnsupportedAccessorTypeThrows() {
        // A cache that deliberately refuses to create ICanonicalTypeAccessor
        IAccessorCache badCache = new IAccessorCache() {
            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                throw new IllegalArgumentException("Unsupported accessor type");
            }

            @Override
            public IAccessor getAccessor(Object modelObject) {
                throw new UnsupportedOperationException();
            }
        };

        TypeRefComponent trc = new TypeRefComponent();
        trc.addProfile(new CanonicalType("urn:example"));
        // The constructor itself succeeds; the exception is thrown when getProfile() is called
        ElementTypeRefComponentAccessorR4 accessor = new ElementTypeRefComponentAccessorR4(badCache, trc);
        accessor.getProfile(); // should propagate IllegalArgumentException
    }
}
