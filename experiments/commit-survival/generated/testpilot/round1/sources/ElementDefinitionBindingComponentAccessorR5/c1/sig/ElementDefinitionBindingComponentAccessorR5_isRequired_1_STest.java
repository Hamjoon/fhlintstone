// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR5_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // The accessor needs its cache dependency, which is not used by isRequired().
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // A binding component whose strength is "required" must be reported as required.
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        bindingComponent.setStrength("required");

        ElementDefinitionBindingComponentAccessorR5 accessor =
                new ElementDefinitionBindingComponentAccessorR5(bindingComponent, accessorCache);

        Optional<Boolean> isRequired = accessor.isRequired();

        assertNotNull("isRequired() must never return null.", isRequired);
        assertTrue("The result must be present for a binding with a strength.", isRequired.isPresent());
        assertThat("A binding with strength 'required' must be reported as required.",
                isRequired, Matchers.equalTo(Optional.of(Boolean.TRUE)));
        assertTrue(isRequired.get().booleanValue());
    }
}
