package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR5_getFixed_7_SBTest {

    @Test
    public void testGetFixed() {
        // given
        // The concrete type of the fixed value is not needed here - a deep stub mock is used
        // so that elementDefinition.getFixed() always yields a non-null value.
        ElementDefinition elementDefinition =
                Mockito.mock(ElementDefinition.class, Mockito.RETURNS_DEEP_STUBS);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor typeAccessor = Mockito.mock(ITypeAccessor.class);

        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        Mockito.doReturn(typeAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, cache);

        // when a fixed value is present -> the cached type accessor is returned
        Optional<ITypeAccessor> result = accessor.getFixed();

        // then
        assertTrue("getFixed() must return a present Optional when the element has a fixed value",
                result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(typeAccessor));

        // when no fixed value is present -> an empty Optional is returned
        Mockito.when(elementDefinition.hasFixed()).thenReturn(false);

        Optional<ITypeAccessor> emptyResult = accessor.getFixed();

        // then
        assertFalse("getFixed() must return an empty Optional when the element has no fixed value",
                emptyResult.isPresent());
        assertEquals(Optional.empty(), emptyResult);

        // the accessor lookup happened exactly once (for the fixed value that was present)
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
        Mockito.verify(elementDefinition, Mockito.times(1)).getFixed();
    }
}
