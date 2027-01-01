// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Enumerations;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<Boolean> isRequired()
// @Override
//     public Optional<Boolean> isRequired() {
//         if (this.bindingComponent.hasStrength()) {
//             return Optional.of(
//                     this.bindingComponent.getStrength() == org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionBindingComponentAccessorR4_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        // Case 1: a strength is present and equals REQUIRED -> Optional.of(true)
        ElementDefinition.ElementDefinitionBindingComponent requiredComponent =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        Mockito.when(requiredComponent.hasStrength()).thenReturn(true);
        Mockito.when(requiredComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4 requiredAccessor =
                new ElementDefinitionBindingComponentAccessorR4(requiredComponent);

        assertThat(requiredAccessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.TRUE)));
        assertTrue(requiredAccessor.isRequired().isPresent());

        // Case 2: a strength is present but is not REQUIRED -> Optional.of(false)
        ElementDefinition.ElementDefinitionBindingComponent exampleComponent =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        Mockito.when(exampleComponent.hasStrength()).thenReturn(true);
        Mockito.when(exampleComponent.getStrength()).thenReturn(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR4 exampleAccessor =
                new ElementDefinitionBindingComponentAccessorR4(exampleComponent);

        assertThat(exampleAccessor.isRequired(), Matchers.equalTo(Optional.of(Boolean.FALSE)));

        // Case 3: no strength is set at all -> Optional.empty()
        ElementDefinition.ElementDefinitionBindingComponent emptyComponent =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        Mockito.when(emptyComponent.hasStrength()).thenReturn(false);

        ElementDefinitionBindingComponentAccessorR4 emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4(emptyComponent);

        assertThat(emptyAccessor.isRequired(), Matchers.equalTo(Optional.<Boolean>empty()));
        assertFalse(emptyAccessor.isRequired().isPresent());
    }
}
