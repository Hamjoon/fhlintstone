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
public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_SBTest {

    /**
     * Helper that extracts the name of the returned enum constant, so the test does not
     * depend on which {@code BindingStrength} type the accessor exposes.
     */
    private static String nameOf(Object value) {
        if (value instanceof Enum) {
            return ((Enum<?>) value).name();
        }
        return String.valueOf(value);
    }

    @Test
    public void testGetStrength() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // 1) no strength set on the binding component -> Optional.empty()
        ElementDefinition.ElementDefinitionBindingComponent unsetComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        ElementDefinitionBindingComponentAccessorR4 unsetAccessor =
                new ElementDefinitionBindingComponentAccessorR4(cache, unsetComponent);

        Optional<?> unsetResult = unsetAccessor.getStrength();
        assertNotNull("getStrength() must never return null", unsetResult);
        assertFalse("getStrength() must be empty if no strength is set", unsetResult.isPresent());

        // 2) strength = EXAMPLE
        ElementDefinition.ElementDefinitionBindingComponent exampleComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        exampleComponent.setStrength(org.hl7.fhir.r4.model.BindingStrength.EXAMPLE);
        Optional<?> exampleResult =
                new ElementDefinitionBindingComponentAccessorR4(cache, exampleComponent).getStrength();
        assertTrue("strength EXAMPLE must be present", exampleResult.isPresent());
        assertThat(nameOf(exampleResult.get()), Matchers.equalTo("EXAMPLE"));

        // 3) strength = EXTENSIBLE
        ElementDefinition.ElementDefinitionBindingComponent extensibleComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        extensibleComponent.setStrength(org.hl7.fhir.r4.model.BindingStrength.EXTENSIBLE);
        Optional<?> extensibleResult =
                new ElementDefinitionBindingComponentAccessorR4(cache, extensibleComponent).getStrength();
        assertTrue("strength EXTENSIBLE must be present", extensibleResult.isPresent());
        assertThat(nameOf(extensibleResult.get()), Matchers.equalTo("EXTENSIBLE"));

        // 4) strength = PREFERRED
        ElementDefinition.ElementDefinitionBindingComponent preferredComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        preferredComponent.setStrength(org.hl7.fhir.r4.model.BindingStrength.PREFERRED);
        Optional<?> preferredResult =
                new ElementDefinitionBindingComponentAccessorR4(cache, preferredComponent).getStrength();
        assertTrue("strength PREFERRED must be present", preferredResult.isPresent());
        assertThat(nameOf(preferredResult.get()), Matchers.equalTo("PREFERRED"));

        // 5) strength = REQUIRED
        ElementDefinition.ElementDefinitionBindingComponent requiredComponent =
                new ElementDefinition.ElementDefinitionBindingComponent();
        requiredComponent.setStrength(org.hl7.fhir.r4.model.BindingStrength.REQUIRED);
        Optional<?> requiredResult =
                new ElementDefinitionBindingComponentAccessorR4(cache, requiredComponent).getStrength();
        assertTrue("strength REQUIRED must be present", requiredResult.isPresent());
        assertEquals("REQUIRED", nameOf(requiredResult.get()));
    }
}
