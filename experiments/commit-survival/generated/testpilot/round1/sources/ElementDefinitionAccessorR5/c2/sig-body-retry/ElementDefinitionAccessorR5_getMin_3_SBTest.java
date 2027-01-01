// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementDefinitionAccessorR5_getMin_3_SBTest {

    @Test
    public void testGetMin() throws Exception {
        ElementDefinition elementDefinition = new ElementDefinition();

        ElementDefinitionAccessorR5 accessor = newAccessor(elementDefinition);

        // Case 1: no minimum is defined on the ElementDefinition -> Optional.empty()
        // Note: in FHIR R5 "min" carries a default value of 0, therefore
        // ElementDefinition#getMin() never returns null - only hasMin() tells
        // whether a value was explicitly assigned.
        assertFalse("precondition: min must not be set", elementDefinition.hasMin());

        Optional<Integer> resultWithoutMin = accessor.getMin();
        assertNotNull("getMin() must never return null", resultWithoutMin);
        assertThat(resultWithoutMin, Matchers.equalTo(Optional.<Integer>empty()));
        assertThat(resultWithoutMin.isPresent(), Matchers.is(false));

        // Case 2: a minimum is defined -> Optional.of(min)
        elementDefinition.setMin(3);
        assertTrue("precondition: min must be set", elementDefinition.hasMin());

        Optional<Integer> resultWithMin = accessor.getMin();
        assertNotNull("getMin() must never return null", resultWithMin);
        assertThat(resultWithMin, Matchers.equalTo(Optional.of(3)));
        assertThat(resultWithMin.isPresent(), Matchers.is(true));
        assertThat(resultWithMin.get(), Matchers.is(3));

        // Case 3: zero is a valid minimum value and must not be treated as "not set"
        elementDefinition.setMin(0);
        assertTrue("precondition: min must be set again", elementDefinition.hasMin());
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(0)));
    }

    /**
     * Creates the accessor under test. The concrete constructor signature of
     * {@link ElementDefinitionAccessorR5} (with or without an additional
     * {@link IAccessorCache} collaborator) is resolved reflectively so that the
     * behaviour of {@code getMin()} can be verified independently of it.
     */
    private static ElementDefinitionAccessorR5 newAccessor(final ElementDefinition elementDefinition) throws Exception {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : ElementDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            boolean acceptsElementDefinition = false;
            for (Class<?> parameterType : parameterTypes) {
                if (parameterType.isAssignableFrom(ElementDefinition.class)) {
                    acceptsElementDefinition = true;
                    break;
                }
            }
            if (acceptsElementDefinition
                    && (candidate == null || parameterTypes.length < candidate.getParameterCount())) {
                candidate = constructor;
            }
        }

        assertNotNull("ElementDefinitionAccessorR5 must offer a constructor accepting an ElementDefinition", candidate);

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isAssignableFrom(ElementDefinition.class)) {
                arguments[i] = elementDefinition;
            } else if (parameterTypes[i].isInterface()) {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            } else {
                arguments[i] = null;
            }
        }

        candidate.setAccessible(true);
        return (ElementDefinitionAccessorR5) candidate.newInstance(arguments);
    }
}
