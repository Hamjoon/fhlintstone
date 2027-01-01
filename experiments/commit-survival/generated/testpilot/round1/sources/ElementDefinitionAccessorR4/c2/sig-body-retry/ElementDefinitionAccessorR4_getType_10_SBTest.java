package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionAccessorR4_getType_10_SBTest {

    @Test
    public void testGetType() {
        // given: an ElementDefinition carrying exactly one type component
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getTypeFirstRep().setCode("Patient");

        IElementTypeRefComponentAccessor expectedAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(expectedAccessor);

        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(cache, elementDefinition);

        // when
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        // then: every type component is mapped through the cache into an accessor
        assertThat(result, Matchers.hasSize(1));
        assertThat(result.get(0), Matchers.sameInstance(expectedAccessor));
        Mockito.verify(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }
}
