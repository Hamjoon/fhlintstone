// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B
// public Optional<Boolean> isRequired()
// @Override
//     public Optional<Boolean> isRequired() {
//         if (this.bindingComponent.hasStrength()) {
//             return Optional.of(this.bindingComponent.getStrength()
//                     == org.hl7.fhir.r4b.model.Enumerations.BindingStrength.REQUIRED);
//         } else {
//             return Optional.empty();
//         }
//     }
import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Enumerations;

public class ElementDefinitionBindingComponentAccessorR4B_isRequired_1_SBTest {

    @Test
    public void testIsRequired() {
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Case 1: strength is set to REQUIRED -> Optional.of(true)
        final ElementDefinition.BindingComponent requiredBindingComponent =
                new ElementDefinition.BindingComponent();
        requiredBindingComponent.setStrength(Enumerations.BindingStrength.REQUIRED);

        final ElementDefinitionBindingComponentAccessorR4B requiredAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(requiredBindingComponent, accessorCache);

        final Optional<Boolean> requiredResult = requiredAccessor.isRequired();
        assertTrue("isRequired() must return a present value", requiredResult.isPresent());
        assertThat(requiredResult, Matchers.equalTo(Optional.of(Boolean.TRUE)));

        // Case 2: strength is set to something else -> Optional.of(false)
        final ElementDefinition.BindingComponent notRequiredBindingComponent =
                new ElementDefinition.BindingComponent();
        notRequiredBindingComponent.setStrength(Enumerations.BindingStrength.EXAMPLE);

        final ElementDefinitionBindingComponentAccessorR4B notRequiredAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(notRequiredBindingComponent, accessorCache);

        final Optional<Boolean> notRequiredResult = notRequiredAccessor.isRequired();
        assertTrue("isRequired() must return a present value", notRequiredResult.isPresent());
        assertThat(notRequiredResult, Matchers.equalTo(Optional.of(Boolean.FALSE)));

        // Case 3: no strength set -> Optional.empty()
        final ElementDefinition.BindingComponent emptyBindingComponent =
                new ElementDefinition.BindingComponent();
        assertFalse("precondition: no strength must be reported", emptyBindingComponent.hasStrength());

        final ElementDefinitionBindingComponentAccessorR4B emptyAccessor =
                new ElementDefinitionBindingComponentAccessorR4B(emptyBindingComponent, accessorCache);

        final Optional<Boolean> emptyResult = emptyAccessor.isRequired();
        assertNotNull("isRequired() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<Boolean>empty()));
        assertFalse("isRequired() must be empty when no strength is given", emptyResult.isPresent());
    }
}
