// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ITypeAccessor;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<ITypeAccessor> getPattern()
// @Override
//     public Optional<ITypeAccessor> getPattern() {
//         if (this.elementDefinition.hasPattern()) {
//             return Optional.of(getCache().getAccessor(this.elementDefinition.getPattern(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getPattern_8_SBTest {

    @Test
    public void testGetPattern() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the element definition carries no pattern -> Optional.empty() ---
        ElementDefinition withoutPattern = new ElementDefinition();
        assertFalse("Precondition: the element definition must not have a pattern",
                withoutPattern.hasPattern());

        // NOTE: the constructor of ElementDefinitionAccessorR4 expects the cache first
        // and the element definition second.
        ElementDefinitionAccessorR4 accessorWithoutPattern =
                new ElementDefinitionAccessorR4(cache, withoutPattern);

        Optional<ITypeAccessor> emptyResult = accessorWithoutPattern.getPattern();
        assertThat(emptyResult, Matchers.notNullValue());
        assertFalse("getPattern() must return an empty Optional when no pattern is set",
                emptyResult.isPresent());
        assertEquals(Optional.empty(), emptyResult);

        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // --- Case 2: the element definition carries a pattern -> accessor from the cache ---
        StringType pattern = new StringType("a-pattern");
        ElementDefinition withPattern = new ElementDefinition();
        withPattern.setPattern(pattern);
        assertTrue("Precondition: the element definition must have a pattern",
                withPattern.hasPattern());

        ITypeAccessor expectedTypeAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(expectedTypeAccessor);

        ElementDefinitionAccessorR4 accessorWithPattern =
                new ElementDefinitionAccessorR4(cache, withPattern);

        Optional<ITypeAccessor> result = accessorWithPattern.getPattern();
        assertThat(result, Matchers.notNullValue());
        assertTrue("getPattern() must return a present Optional when a pattern is set",
                result.isPresent());
        assertSame("getPattern() must return the accessor delivered by the cache",
                expectedTypeAccessor, result.get());
        assertThat(result.get(), Matchers.sameInstance(expectedTypeAccessor));

        Mockito.verify(cache).getAccessor(pattern, ITypeAccessor.class);
    }
}
