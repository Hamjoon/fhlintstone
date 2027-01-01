// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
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
    public void testGetValueSet() throws Exception {
        final String expectedValueSet = "http://hl7.org/fhir/ValueSet/resource-types";

        ElementDefinition.ElementDefinitionBindingComponent bindingComponent =
                Mockito.mock(ElementDefinition.ElementDefinitionBindingComponent.class);
        Mockito.when(bindingComponent.hasValueSet()).thenReturn(true);
        Mockito.when(bindingComponent.getValueSet()).thenReturn(expectedValueSet);

        ElementDefinitionBindingComponentAccessorR4 accessor = createAccessor(bindingComponent);

        Optional<String> valueSet = accessor.getValueSet();

        assertNotNull("getValueSet() must never return null", valueSet);
        assertTrue("A binding component with a value set must return a present Optional", valueSet.isPresent());
        assertEquals(expectedValueSet, valueSet.get());
        assertThat(valueSet, Matchers.is(Matchers.equalTo(Optional.of(expectedValueSet))));
    }

    /**
     * Builds the accessor under test. The constructor of
     * {@link ElementDefinitionBindingComponentAccessorR4} requires an accessor cache as first
     * argument followed by the binding component, therefore the cache is resolved reflectively
     * and provided as a mock.
     */
    private static ElementDefinitionBindingComponentAccessorR4 createAccessor(
            ElementDefinition.ElementDefinitionBindingComponent bindingComponent) throws Exception {

        Constructor<?> target = null;
        for (Constructor<?> candidate
                : ElementDefinitionBindingComponentAccessorR4.class.getConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2
                    && ElementDefinition.ElementDefinitionBindingComponent.class.equals(parameters[1])) {
                target = candidate;
                break;
            }
        }

        if (target == null) {
            throw new IllegalStateException(
                    "No constructor (cache, ElementDefinitionBindingComponent) found on "
                            + ElementDefinitionBindingComponentAccessorR4.class.getName());
        }

        target.setAccessible(true);

        Object cache = Mockito.mock(target.getParameterTypes()[0]);

        try {
            return (ElementDefinitionBindingComponentAccessorR4) target.newInstance(cache, bindingComponent);
        } catch (Exception primaryFailure) {
            // Fallback: some implementations tolerate a missing cache instance.
            return (ElementDefinitionBindingComponentAccessorR4) target.newInstance(new Object[]{null, bindingComponent});
        }
    }
}
