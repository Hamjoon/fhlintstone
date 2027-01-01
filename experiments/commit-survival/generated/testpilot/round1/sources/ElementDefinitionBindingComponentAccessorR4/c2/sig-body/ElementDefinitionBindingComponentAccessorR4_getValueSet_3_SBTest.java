// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;

public class ElementDefinitionBindingComponentAccessorR4_getValueSet_3_SBTest {

    @Test
    public void testGetValueSet() {
        final String expectedValueSet = "http://hl7.org/fhir/ValueSet/resource-types";

        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        Mockito.when(bindingComponent.hasValueSet()).thenReturn(true);
        Mockito.when(bindingComponent.getValueSet()).thenReturn(expectedValueSet);

        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(bindingComponent);

        Optional<String> valueSet = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", valueSet);
        assertTrue("A binding component with a value set must return a present Optional", valueSet.isPresent());
        assertEquals(expectedValueSet, valueSet.get());
        assertThat(valueSet, Matchers.is(Matchers.equalTo(Optional.of(expectedValueSet))));
    }
}
