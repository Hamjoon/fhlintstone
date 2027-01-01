package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ElementTypeRefComponentAccessorR4Test {

    /**
     * Simple {@link IAccessorCache} implementation that creates a minimal
     * {@link ICanonicalTypeAccessor} for {@link CanonicalType} objects.
     * All other objects are stored/retrieved unchanged.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> cache = new HashMap<>();

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return cache.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            // Return a cached accessor if we already created one
            IAccessor existing = cache.get(modelObject);
            if (existing != null) {
                return (T) existing;
            }

            // Only CanonicalType → ICanonicalTypeAccessor is needed for the tests
            if (modelObject instanceof CanonicalType && accessorType == ICanonicalTypeAccessor.class) {
                CanonicalType ct = (CanonicalType) modelObject;
                ICanonicalTypeAccessor accessor = new ICanonicalTypeAccessor() {
                    @Override
                    public Optional<String> getValue() {
                        return Optional.ofNullable(ct.getValue());
                    }
                };
                cache.put(modelObject, accessor);
                return (T) accessor;
            }

            // For any other type we simply return null (should not be called in our tests)
            return null;
        }
    }

    @Test
    public void testGetCodeWhenPresent() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("Patient");

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present when set", code.isPresent());
        assertEquals("Patient", code.get());
    }

    @Test
    public void testGetCodeWhenAbsent() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        TypeRefComponent typeRef = new TypeRefComponent(); // no code set

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        Optional<String> code = accessor.getCode();
        assertFalse("Code should be empty when not set", code.isPresent());
    }

    @Test
    public void testGetProfileWhenEmpty() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        TypeRefComponent typeRef = new TypeRefComponent(); // no profiles added

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();
        assertNotNull("Returned list must never be null", profiles);
        assertTrue("List should be empty when no profiles are present", profiles.isEmpty());

        // Verify immutability – attempting to modify must throw UnsupportedOperationException
        try {
            profiles.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on mutation");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetProfileWithMultipleEntries() {
        SimpleAccessorCache cache = new SimpleAccessorCache();

        TypeRefComponent typeRef = new TypeRefComponent();
        CanonicalType p1 = typeRef.addProfile("http://example.org/fhir/StructureDefinition/ProfileA");
        CanonicalType p2 = typeRef.addProfile("http://example.org/fhir/StructureDefinition/ProfileB");

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // Verify size and order
        assertEquals("Should contain exactly two profile accessors", 2, profiles.size());
        assertEquals("First profile value mismatch",
                "http://example.org/fhir/StructureDefinition/ProfileA",
                profiles.get(0).getValue().orElse(null));
        assertEquals("Second profile value mismatch",
                "http://example.org/fhir/StructureDefinition/ProfileB",
                profiles.get(1).getValue().orElse(null));

        // Ensure the returned list is a fresh immutable copy each call
        ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getProfile();
        assertNotSame("Each call should return a new ImmutableList instance", profiles, secondCall);
        assertEquals("Second call should return an equal list", profiles, secondCall);
    }

    @Test
    public void testGetProfileCacheInteraction() {
        // This test ensures that the accessor asks the cache for each profile object.
        SimpleAccessorCache cache = new SimpleAccessorCache() {
            private int requestCount = 0;

            @Override
            public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
                if (modelObject instanceof CanonicalType && accessorType == ICanonicalTypeAccessor.class) {
                    requestCount++;
                }
                return super.getAccessor(modelObject, accessorType);
            }

            int getRequestCount() {
                return requestCount;
            }
        };

        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.addProfile("http://example.org/profile/1");
        typeRef.addProfile("http://example.org/profile/2");
        typeRef.addProfile("http://example.org/profile/3");

        ElementTypeRefComponentAccessorR4 accessor =
                new ElementTypeRefComponentAccessorR4(cache, typeRef);

        // Trigger profile retrieval
        accessor.getProfile();

        // Verify that the cache was consulted once per profile entry
        assertEquals("Cache should be queried once per profile element", 3, ((SimpleAccessorCache) cache).getRequestCount());
    }
}
