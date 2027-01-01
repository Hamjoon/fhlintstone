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

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() {
        // --- case 1: the wrapped element definition does carry a definition ---
        ElementDefinition elementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(elementDefinition.hasDefinition()).thenReturn(true);
        Mockito.when(elementDefinition.getDefinition()).thenReturn("An identifier for the element");

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(elementDefinition, Mockito.mock(IAccessorCache.class));

        assertThat(accessor.getDefinition().isPresent(), Matchers.is(true));
        assertThat(accessor.getDefinition().get(), Matchers.equalTo("An identifier for the element"));

        // --- case 2: the wrapped element definition has no definition at all ---
        ElementDefinition emptyElementDefinition = Mockito.mock(ElementDefinition.class);
        Mockito.when(emptyElementDefinition.hasDefinition()).thenReturn(false);

        ElementDefinitionAccessorR5 emptyAccessor =
                new ElementDefinitionAccessorR5(emptyElementDefinition, Mockito.mock(IAccessorCache.class));

        assertThat(emptyAccessor.getDefinition().isPresent(), Matchers.is(false));
    }
}
