// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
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
public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_SBTest {

    @Test
    public void testGetStrength() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // 1) no strength set on the binding component -> Optional.empty()
        ElementDefinition.ElementDefinitionBindingComponent unsetComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4 unsetAccessor =
                new ElementDefinitionBindingComponentAccessorR4(unsetComponent, cache);

        Optional<BindingStrength> unsetResult = unsetAccessor.getStrength();
        assertNotNull("getStrength() must never return null", unsetResult);
        assertFalse("getStrength() must be empty if no strength is set", unsetResult.isPresent());

        // 2) strength = EXAMPLE
        ElementDefinition.ElementDefinitionBindingComponent exampleComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        exampleComponent.setStrength(ElementDefinition.BindingStrength.EXAMPLE);
        Optional<BindingStrength> exampleResult =
                new ElementDefinitionBindingComponentAccessorR4(exampleComponent, cache).getStrength();
        assertTrue(exampleResult.isPresent());
        assertThat(exampleResult.get(), Matchers.equalTo(BindingStrength.EXAMPLE));

        // 3) strength = EXTENSIBLE
        ElementDefinition.ElementDefinitionBindingComponent extensibleComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        extensibleComponent.setStrength(ElementDefinition.BindingStrength.EXTENSIBLE);
        Optional<BindingStrength> extensibleResult =
                new ElementDefinitionBindingComponentAccessorR4(extensibleComponent, cache).getStrength();
        assertTrue(extensibleResult.isPresent());
        assertThat(extensibleResult.get(), Matchers.equalTo(BindingStrength.EXTENSIBLE));

        // 4) strength = PREFERRED
        ElementDefinition.ElementDefinitionBindingComponent preferredComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        preferredComponent.setStrength(ElementDefinition.BindingStrength.PREFERRED);
        Optional<BindingStrength> preferredResult =
                new ElementDefinitionBindingComponentAccessorR4(preferredComponent, cache).getStrength();
        assertTrue(preferredResult.isPresent());
        assertThat(preferredResult.get(), Matchers.equalTo(BindingStrength.PREFERRED));

        // 5) strength = REQUIRED
        ElementDefinition.ElementDefinitionBindingComponent requiredComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        requiredComponent.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        Optional<BindingStrength> requiredResult =
                new ElementDefinitionBindingComponentAccessorR4(requiredComponent, cache).getStrength();
        assertTrue(requiredResult.isPresent());
        assertEquals(BindingStrength.REQUIRED, requiredResult.get());
    }
}
