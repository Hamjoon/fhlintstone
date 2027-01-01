// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<BindingStrength> getStrength()
// @Override
//     public Optional<BindingStrength> getStrength() {
//         if (this.bindingComponent.hasStrength()) {
//             switch (this.bindingComponent.getStrength()) {
//                 case EXAMPLE:
//                     return Optional.of(BindingStrength.EXAMPLE);
//                 case EXTENSIBLE:
//                     return Optional.of(BindingStrength.EXTENSIBLE);
//                 case PREFERRED:
//                     return Optional.of(BindingStrength.PREFERRED);
//                 case REQUIRED:
//                     return Optional.of(BindingStrength.REQUIRED);
//                 default:
//                     return Optional.empty();
//             }
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4B_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        IAccessorCache cache = mock(IAccessorCache.class);

        // binding component with a strength element -> mapped strength is returned
        ElementDefinition.BindingComponent bindingComponent =
                mock(ElementDefinition.BindingComponent.class);
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(ElementDefinition.BindingStrength.PREFERRED);

        ElementDefinitionBindingComponentAccessorR4B accessor =
                new ElementDefinitionBindingComponentAccessorR4B(cache, bindingComponent);

        Optional<BindingStrength> strength = accessor.getStrength();

        assertTrue("a binding strength should be present", strength.isPresent());
        assertEquals(BindingStrength.PREFERRED, strength.get());

        // binding component without a strength element -> empty optional
        ElementDefinition.BindingComponent emptyComponent =
                mock(ElementDefinition.BindingComponent.class);
        when(emptyComponent.hasStrength()).thenReturn(false);

        Optional<BindingStrength> emptyStrength =
                new ElementDefinitionBindingComponentAccessorR4B(cache, emptyComponent).getStrength();

        assertFalse("no binding strength should be returned", emptyStrength.isPresent());
    }
}
