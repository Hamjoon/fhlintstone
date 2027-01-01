// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class ElementDefinitionAccessorR4_getFixed_7_SBTest {

    @Test
    public void testGetFixed() {
        // ---------------------------------------------------------------------
        // case 1: the element definition does carry a fixed value
        // ---------------------------------------------------------------------
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // whatever the cache hands out is only passed through by getFixed(),
        // therefore any instance can act as the cached type accessor
        Object cachedTypeAccessor = new Object();
        Mockito.doReturn(cachedTypeAccessor).when(cache).getAccessor(Mockito.any(), Mockito.any());

        // the accessor takes the cache first and the wrapped element second
        ElementDefinitionAccessorR4 underTest = new ElementDefinitionAccessorR4(cache, elementDefinition);

        Optional<?> result = underTest.getFixed();

        assertTrue("an accessor is expected when a fixed value is present", result.isPresent());
        assertSame(cachedTypeAccessor, result.get());

        // the fixed value of the element definition has been looked up in the cache
        Mockito.verify(cache).getAccessor(Mockito.eq(elementDefinition.getFixed()), Mockito.any());

        // ---------------------------------------------------------------------
        // case 2: the element definition does not carry a fixed value
        // ---------------------------------------------------------------------
        ElementDefinition emptyElementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasFixed()).thenReturn(false);

        IAccessorCache emptyCaseCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4 emptyUnderTest =
                new ElementDefinitionAccessorR4(emptyCaseCache, emptyElementDefinition);

        Optional<?> emptyResult = emptyUnderTest.getFixed();

        assertFalse("no accessor is expected without a fixed value", emptyResult.isPresent());
        Mockito.verify(emptyCaseCache, Mockito.never()).getAccessor(Mockito.any(), Mockito.any());
    }
}
