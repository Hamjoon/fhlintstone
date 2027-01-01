package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementTypeRefComponentAccessorR5Test {

    /** Simple concrete accessor that wraps a {@link CanonicalType}. */
    private static final class SimpleCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final CanonicalType canonical;

        SimpleCanonicalTypeAccessor(CanonicalType canonical) {
            this.canonical = canonical;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(canonical.getValue());
        }
    }

    @Test
    public void testGetCodeWhenAbsent() {
        // arrange – a TypeRefComponent without a code
        TypeRefComponent typeRef = new TypeRefComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Code should be absent", result.isPresent());
    }

    @Test
    public void testGetCodeWhenPresent() {
        // arrange – a TypeRefComponent with a code
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("ReferenceCode");
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Code should be present", result.isPresent());
        assertEquals("ReferenceCode", result.get());
    }

    @Test
    public void testGetProfileWhenEmpty() {
        // arrange – a TypeRefComponent without any profiles
        TypeRefComponent typeRef = new TypeRefComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> profiles = accessor.getProfile();

        // assert
        assertNotNull(profiles);
        assertTrue("Profile list must be empty", profiles.isEmpty());

        // the returned list must be immutable
        try {
            profiles.add(Mockito.mock(ICanonicalTypeAccessor.class));
            fail("Expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetProfileWhenPopulated() {
        // arrange – a TypeRefComponent with two profile URIs
        TypeRefComponent typeRef = new TypeRefComponent();
        CanonicalType profile1 = new CanonicalType("http://example.org/profileA");
        CanonicalType profile2 = new CanonicalType("http://example.org/profileB");
        typeRef.addProfile(profile1);
        typeRef.addProfile(profile2);

        // mock the cache so that it returns a concrete accessor for each profile
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(profile1), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(new SimpleCanonicalTypeAccessor(profile1));
        Mockito.when(cache.getAccessor(Mockito.eq(profile2), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(new SimpleCanonicalTypeAccessor(profile2));

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // assert – size and order
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getValue().orElse(null), is("http://example.org/profileA"));
        assertThat(result.get(1).getValue().orElse(null), is("http://example.org/profileB"));

        // verify that the cache was consulted exactly once per profile
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(profile1, ICanonicalTypeAccessor.class);
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(profile2, ICanonicalTypeAccessor.class);
    }

    @Test
    public void testGetProfileWithMixedNullValues() {
        // arrange – a TypeRefComponent containing a profile whose value is null
        TypeRefComponent typeRef = new TypeRefComponent();
        CanonicalType profileWithValue = new CanonicalType("http://example.org/valid");
        CanonicalType profileWithoutValue = new CanonicalType(); // value == null
        typeRef.addProfile(profileWithValue);
        typeRef.addProfile(profileWithoutValue);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(profileWithValue), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(new SimpleCanonicalTypeAccessor(profileWithValue));
        Mockito.when(cache.getAccessor(Mockito.eq(profileWithoutValue), Mockito.eq(ICanonicalTypeAccessor.class)))
                .thenReturn(new SimpleCanonicalTypeAccessor(profileWithoutValue));

        ElementTypeRefComponentAccessorR5 accessor =
                new ElementTypeRefComponentAccessorR5(cache, typeRef);

        // act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getProfile();

        // assert – both accessors are present, the second returns Optional.empty()
        assertThat(result, hasSize(2));
        assertTrue(result.get(0).getValue().isPresent());
        assertEquals("http://example.org/valid", result.get(0).getValue().get());

        assertFalse("Second accessor should have empty value", result.get(1).getValue().isPresent());
    }
}
