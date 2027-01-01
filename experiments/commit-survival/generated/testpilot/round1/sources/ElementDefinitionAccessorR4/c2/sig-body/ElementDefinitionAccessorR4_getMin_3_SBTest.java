// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<Integer> getMin()
// @Override
//     public Optional<Integer> getMin() {
//         if (this.elementDefinition.hasMin()) {
//             return Optional.of(this.elementDefinition.getMin());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getMin_3_SBTest {

    @Test
    public void testGetMin() throws Exception {
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinitionAccessorR4 accessor = newAccessor(elementDefinition);

        // no minimum cardinality is set -> the accessor must report an empty optional
        assertFalse(elementDefinition.hasMin());
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.<Integer>empty()));

        // a minimum cardinality is set -> the accessor must report exactly that value
        elementDefinition.setMin(3);
        assertTrue(elementDefinition.hasMin());
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(3)));

        // the value is delivered unchanged, even for other minimums
        elementDefinition.setMin(0);
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(0)));
    }

    /**
     * Builds the accessor for the given element definition. Additional constructor
     * arguments (e.g. the {@link IAccessorCache}) are supplied with mocks or with
     * freshly created instances, so that only the element definition really matters
     * for this test.
     */
    private static ElementDefinitionAccessorR4 newAccessor(ElementDefinition elementDefinition) throws Exception {
        Constructor<?> chosen = null;
        Object[] chosenArguments = null;

        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Object[] arguments = resolveArguments(constructor, elementDefinition);
            if (arguments != null
                    && (chosen == null || constructor.getParameterCount() < chosen.getParameterCount())) {
                chosen = constructor;
                chosenArguments = arguments;
            }
        }

        if (chosen == null) {
            throw new IllegalStateException("Could not create an ElementDefinitionAccessorR4 instance.");
        }

        chosen.setAccessible(true);
        return (ElementDefinitionAccessorR4) chosen.newInstance(chosenArguments);
    }

    private static Object[] resolveArguments(Constructor<?> constructor, ElementDefinition elementDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(elementDefinition)) {
                arguments[i] = elementDefinition;
            } else if (parameterType.isInterface()) {
                arguments[i] = Mockito.mock(parameterType);
            } else {
                try {
                    arguments[i] = parameterType.getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    return null;
                }
            }
        }

        return arguments;
    }
}
