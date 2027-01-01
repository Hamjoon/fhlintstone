// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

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
        // mocks for the wrapped FHIR element and the accessor cache
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4 accessor =
                new ElementDefinitionAccessorR4(elementDefinition, cache);

        // --- case 1: the element definition has no pattern -> Optional.empty() ---
        Mockito.when(elementDefinition.hasPattern()).thenReturn(false);

        Optional<ITypeAccessor> withoutPattern = accessor.getPattern();

        assertNotNull("getPattern() must never return null", withoutPattern);
        assertThat(withoutPattern.isPresent(), Matchers.is(false));
        assertFalse(withoutPattern.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // --- case 2: the element definition has a pattern -> accessor from the cache ---
        Element pattern = new Element();
        ITypeAccessor expectedAccessor = Mockito.mock(ITypeAccessor.class);

        Mockito.when(elementDefinition.hasPattern()).thenReturn(true);
        Mockito.when(elementDefinition.getPattern()).thenReturn(pattern);
        Mockito.when(cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(expectedAccessor);

        Optional<ITypeAccessor> withPattern = accessor.getPattern();

        assertNotNull("getPattern() must never return null", withPattern);
        assertTrue("an existing pattern must be wrapped in an Optional", withPattern.isPresent());
        assertThat(withPattern.get(), Matchers.sameInstance(expectedAccessor));
        assertSame(expectedAccessor, withPattern.get());
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(pattern, ITypeAccessor.class);
    }
}
