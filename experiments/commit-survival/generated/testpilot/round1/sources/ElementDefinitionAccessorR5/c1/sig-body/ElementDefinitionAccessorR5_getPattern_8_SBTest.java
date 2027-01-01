// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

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
        // given
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);

        Mockito.when(elementDefinition.hasPattern()).thenReturn(true);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(patternAccessor);

        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(elementDefinition, cache);

        // when
        Optional<ITypeAccessor> pattern = accessor.getPattern();

        // then
        assertThat("a pattern should be present", pattern.isPresent(), Matchers.is(true));
        assertThat("the cached type accessor should be returned", pattern.get(),
                Matchers.sameInstance(patternAccessor));
        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // and: no pattern at all -> empty optional
        Mockito.when(elementDefinition.hasPattern()).thenReturn(false);

        Optional<ITypeAccessor> noPattern = accessor.getPattern();

        assertThat("no pattern should be present", noPattern.isPresent(), Matchers.is(false));
        assertFalse("the result should be empty", noPattern.isPresent());
    }
}
