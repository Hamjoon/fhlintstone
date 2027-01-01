// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<ITypeAccessor> getFixed()
// @Override
//     public Optional<ITypeAccessor> getFixed() {
//         if (this.elementDefinition.hasFixed()) {
//             return Optional.of(getCache().getAccessor(this.elementDefinition.getFixed(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getFixed_7_SBTest {

    @Test
    public void testGetFixed() {
        // --- case 1: the element definition carries a fixed value ---------------
        IElementDefinition elementDefinition = Mockito.mock(IElementDefinition.class);
        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        ITypeAccessor fixedTypeAccessor = Mockito.mock(ITypeAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(fixedTypeAccessor);

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, cache);

        Optional<ITypeAccessor> result = accessor.getFixed();

        assertNotNull("getFixed() must never return null", result);
        assertTrue("getFixed() must be present if the element definition has a fixed value",
                result.isPresent());
        assertSame("getFixed() must return the accessor delivered by the cache",
                fixedTypeAccessor, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(fixedTypeAccessor)));

        // verify that the cache was asked for the fixed value of the element definition
        Mockito.verify(elementDefinition).hasFixed();
        Mockito.verify(cache).getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)));

        // --- case 2: the element definition has no fixed value ------------------
        IElementDefinition emptyElementDefinition = Mockito.mock(IElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasFixed()).thenReturn(false);

        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4B emptyAccessor =
                new ElementDefinitionAccessorR4B(emptyElementDefinition, emptyCache);

        Optional<ITypeAccessor> emptyResult = emptyAccessor.getFixed();

        assertNotNull("getFixed() must never return null", emptyResult);
        assertFalse("getFixed() must be empty if the element definition has no fixed value",
                emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        Mockito.verify(emptyElementDefinition, Mockito.never()).getFixed();
        Mockito.verifyNoInteractions(emptyCache);
    }
}
