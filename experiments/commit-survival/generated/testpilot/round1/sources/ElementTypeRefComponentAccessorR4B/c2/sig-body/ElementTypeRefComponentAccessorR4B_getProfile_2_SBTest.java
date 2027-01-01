// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.ICanonicalTypeAccessor;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.TypeRefComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getProfile()
public class ElementTypeRefComponentAccessorR4B_getProfile_2_SBTest {

    @Test
    public void testGetProfile() {
        // given: a cache that hands out an accessor for every canonical type
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final ICanonicalTypeAccessor profileAccessor = Mockito.mock(ICanonicalTypeAccessor.class);
        Mockito.doReturn(profileAccessor)
                .when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(ICanonicalTypeAccessor.class));

        // given: a type ref component that declares exactly one profile
        final CanonicalType profile = new CanonicalType("http://example.org/StructureDefinition/Patient");
        final TypeRefComponent typeRefComponent = Mockito.mock(TypeRefComponent.class);
        Mockito.when(typeRefComponent.hasProfile()).thenReturn(true);
        Mockito.when(typeRefComponent.getProfile()).thenReturn(List.of(profile));

        final ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(typeRefComponent, cache);

        // when
        final var result = accessor.getProfile();

        // then: the declared profile is resolved through the cache
        assertNotNull("getProfile() must never return null", result);
        assertThat(result, Matchers.hasSize(1));
        assertSame("the cached accessor must be returned", profileAccessor, result.get(0));
        Mockito.verify(cache).getAccessor(profile, ICanonicalTypeAccessor.class);

        // given: a type ref component without any profile
        final TypeRefComponent emptyTypeRefComponent = Mockito.mock(TypeRefComponent.class);
        Mockito.when(emptyTypeRefComponent.hasProfile()).thenReturn(false);

        final ElementTypeRefComponentAccessorR4B emptyAccessor =
                new ElementTypeRefComponentAccessorR4B(emptyTypeRefComponent, cache);

        // when
        final var emptyResult = emptyAccessor.getProfile();

        // then: an empty (but non null) immutable list is returned
        assertNotNull("getProfile() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.empty());
        assertTrue(emptyResult.isEmpty());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.argThat(argument -> false), Mockito.eq(ICanonicalTypeAccessor.class));
    }
}
