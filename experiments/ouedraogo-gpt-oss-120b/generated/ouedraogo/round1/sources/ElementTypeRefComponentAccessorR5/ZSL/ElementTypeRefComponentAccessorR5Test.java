package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR5Test {

    /**
     * Simple implementation of {@link IAccessorCache} used only for the unit‑tests.
     * It creates a {@link SimpleCanonicalTypeAccessor} for every request of type
     * {@link ICanonicalTypeAccessor}.  It also records how many times the cache is
     * consulted – this lets us verify that {@code getProfile()} really delegates to
     * the cache for each profile element.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final AtomicInteger accessorCalls = new AtomicInteger(0);

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test – return null to make any accidental call fail fast.
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == ICanonicalTypeAccessor.class) {
                accessorCalls.incrementAndGet();
                return (T) new SimpleCanonicalTypeAccessor(this, (CanonicalType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        int getAccessorCalls() {
            return accessorCalls.get();
        }
    }

    /**
     * Minimal concrete implementation of {@link ICanonicalTypeAccessor}.
     * It simply wraps a {@link CanonicalType} and returns its value.
     */
    private static class SimpleCanonicalTypeAccessor extends Accessor implements ICanonicalTypeAccessor {

        private final CanonicalType canonical;

        SimpleCanonicalTypeAccessor(IAccessorCache cache, CanonicalType canonical) {
            super(cache);
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }

        // The {@link IUriTypeAccessor} super‑interface does not declare any additional
        // methods that are required for the current tests, so no further implementation
        // is necessary.
    }

    @Test
    public void getCode_returnsPresentOptionalWhenCodeIsSet() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("Patient");               // code is present
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("Patient", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptionalWhenCodeIsMissing() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // no code set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void getProfile_returnsEmptyListWhenNoProfiles() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent(); // empty profile list
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertThat(profiles, is(empty()));
        assertEquals(0, cache.getAccessorCalls()); // cache should not be touched
    }

    @Test
    public void getProfile_returnsWrappedAccessorsWhenProfilesExist() {
        // arrange
        TypeRefComponent typeRef = new TypeRefComponent();

        CanonicalType p1 = new CanonicalType("http://example.org/Profile1");
        CanonicalType p2 = new CanonicalType("http://example.org/Profile2");

        // add the profiles – the API of TypeRefComponent provides a mutable list
        typeRef.addProfile(p1);
        typeRef.addProfile(p2);

        SimpleAccessorCache cache = new SimpleAccessorCache();

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert list size and order
        assertThat(profiles, hasSize(2));

        // verify each wrapped accessor returns the correct value
        assertEquals("http://example.org/Profile1", profiles.get(0).getValue().orElse(null));
        assertEquals("http://example.org/Profile2", profiles.get(1).getValue().orElse(null));

        // ensure the cache was consulted exactly twice (once per profile)
        assertEquals(2, cache.getAccessorCalls());
    }
}
