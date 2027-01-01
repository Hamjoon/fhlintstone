// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getPattern()
// @Override
//     public Optional<ITypeAccessor> getPattern() {
//         if (this.elementDefinition.hasPattern()) {
//             return Optional.of(getCache().getAccessor(this.elementDefinition.getPattern(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getPattern_8_SBTest {

    @Test
    public void testGetPattern() {
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);

        // Whatever element the cache is asked for, it hands back the pattern accessor.
        Mockito.doReturn(patternAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // The accessor takes the cache as first and the element definition as second argument.
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, elementDefinition);

        // 1) element definition without a pattern -> Optional.empty(), cache is never touched
        Mockito.when(elementDefinition.hasPattern()).thenReturn(false);

        Optional<ITypeAccessor> emptyPattern = accessor.getPattern();

        assertNotNull("getPattern() must always return an Optional", emptyPattern);
        assertFalse("getPattern() must be empty if the element definition has no pattern",
                emptyPattern.isPresent());
        assertEquals(Optional.empty(), emptyPattern);
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // 2) element definition with a pattern -> accessor resolved through the cache
        Mockito.when(elementDefinition.hasPattern()).thenReturn(true);

        Optional<ITypeAccessor> pattern = accessor.getPattern();

        assertNotNull("getPattern() must always return an Optional", pattern);
        assertTrue("getPattern() must be present if the element definition has a pattern",
                pattern.isPresent());
        assertThat(pattern.get(), Matchers.sameInstance(patternAccessor));
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }
}
