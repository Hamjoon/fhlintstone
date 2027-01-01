// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // given a mocked element definition and a mocked accessor cache
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        // the constructor expects the cache first and the element definition second
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);

        // --- case 1: the element definition has no fixed value -------------------
        Mockito.when(elementDefinition.hasFixed()).thenReturn(false);

        Optional<ITypeAccessor> withoutFixed = accessor.getFixed();

        assertThat("getFixed() must be empty when hasFixed() is false",
                withoutFixed.isPresent(), Matchers.is(false));
        assertThat("getFixed() must return Optional.empty()",
                withoutFixed, Matchers.equalTo(Optional.<ITypeAccessor>empty()));
        // no lookup in the cache may happen in this case
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));

        // --- case 2: the element definition has a fixed value --------------------
        ITypeAccessor expectedAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expectedAccessor);
        Mockito.when(elementDefinition.hasFixed()).thenReturn(true);

        Optional<ITypeAccessor> withFixed = accessor.getFixed();

        assertThat("getFixed() must be present when hasFixed() is true",
                withFixed.isPresent(), Matchers.is(true));
        assertThat("getFixed() must return the accessor delivered by the cache",
                withFixed.get(), Matchers.sameInstance(expectedAccessor));
        assertThat("getFixed() must return Optional.of(accessor)",
                withFixed, Matchers.equalTo(Optional.of(expectedAccessor)));
        // the cache must be asked exactly once for the ITypeAccessor of the fixed value
        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }
}
