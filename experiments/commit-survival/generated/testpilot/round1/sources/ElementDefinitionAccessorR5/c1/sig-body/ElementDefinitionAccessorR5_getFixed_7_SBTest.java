// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getFixed()
// @Override
//     public Optional<ITypeAccessor> getFixed() {
//         if (this.elementDefinition.hasFixed()) {
//             return Optional.of(getCache().getAccessor(this.elementDefinition.getFixed(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getFixed_7_SBTest {

    @Test
    public void testGetFixed() {
        // --- given an element definition which carries no fixed value --------------
        ElementDefinition unfixedDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache unfixedCache = Mockito.mock(IAccessorCache.class);
        Mockito.doReturn(false).when(unfixedDefinition).hasFixed();

        ElementDefinitionAccessorR5 unfixedAccessor =
                new ElementDefinitionAccessorR5(unfixedDefinition, unfixedCache);

        // --- when -----------------------------------------------
        Optional<?> unfixedResult = unfixedAccessor.getFixed();

        // --- then no fixed value is reported and the cache is never consulted ------
        assertThat(unfixedResult.isPresent(), Matchers.is(false));
        assertEquals(Optional.empty(), unfixedResult);
        Mockito.verifyNoMoreInteractions(unfixedCache);

        // --- given an element definition which carries a fixed value ---------------
        Object fixedValue = new Object();
        ElementDefinition fixedDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.doReturn(true).when(fixedDefinition).hasFixed();
        Mockito.doReturn(fixedValue).when(fixedDefinition).getFixed();

        final Object[] suppliedTypeAccessor = new Object[1];
        Mockito.doAnswer(invocation -> {
            if (suppliedTypeAccessor[0] == null) {
                // build the accessor for the requested type (e.g. ITypeAccessor)
                suppliedTypeAccessor[0] = Mockito.mock((Class<?>) invocation.getArguments()[1]);
            }
            return suppliedTypeAccessor[0];
        }).when(cache).getAccessor(Mockito.any(), Mockito.any());

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(fixedDefinition, cache);

        // --- when -----------------------------------------------
        Optional<?> result = accessor.getFixed();

        // --- then the accessor delivered by the cache is handed out ----------------
        assertThat(result.isPresent(), Matchers.is(true));
        assertSame(suppliedTypeAccessor[0], result.get());
        Mockito.verify(cache, Mockito.times(1)).getAccessor(fixedValue, Mockito.any());
    }
}
