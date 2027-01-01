// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<ITypeAccessor> getPattern()
// @Override
//     public Optional<ITypeAccessor> getPattern() {
//         if (this.elementDefinition.hasPattern()) {
//             return Optional.of(getCache().getAccessor(this.elementDefinition.getPattern(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getPattern_8_SBTest {

    @Test
    public void testGetPattern() {
        // --- case 1: the element definition declares a pattern ------------------
        ElementDefinition.PatternComponent patternComponent = new ElementDefinition.PatternComponent();

        ElementDefinition elementDefinitionWithPattern = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithPattern.hasPattern()).thenReturn(true);
        Mockito.when(elementDefinitionWithPattern.getPattern()).thenReturn(patternComponent);

        ITypeAccessor expectedTypeAccessor = Mockito.mock(ITypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.eq(patternComponent), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expectedTypeAccessor);

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(elementDefinitionWithPattern, cache);

        Optional<ITypeAccessor> pattern = accessor.getPattern();

        assertThat("getPattern() must return a value when a pattern exists", pattern, Matchers.notNullValue());
        assertTrue("the returned optional must be present", pattern.isPresent());
        assertSame("the cached accessor of the pattern must be returned", expectedTypeAccessor, pattern.get());

        Mockito.verify(elementDefinitionWithPattern).hasPattern();
        Mockito.verify(elementDefinitionWithPattern).getPattern();
        Mockito.verify(cache).getAccessor(patternComponent, ITypeAccessor.class);

        // --- case 2: the element definition declares no pattern -----------------
        ElementDefinition elementDefinitionWithoutPattern = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinitionWithoutPattern.hasPattern()).thenReturn(false);

        IAccessorCache unusedCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4B accessorWithoutPattern = new ElementDefinitionAccessorR4B(
                elementDefinitionWithoutPattern, unusedCache);

        Optional<ITypeAccessor> emptyPattern = accessorWithoutPattern.getPattern();

        assertThat("getPattern() must never return null", emptyPattern, Matchers.notNullValue());
        assertFalse("the returned optional must be empty when no pattern exists", emptyPattern.isPresent());

        Mockito.verify(elementDefinitionWithoutPattern).hasPattern();
        Mockito.verify(elementDefinitionWithoutPattern, Mockito.never()).getPattern();
        Mockito.verifyNoMoreInteractions(unusedCache);
    }
}
