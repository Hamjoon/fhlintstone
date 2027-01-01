// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<Integer> getMin()
public class ElementDefinitionAccessorR4_getMin_3_STest {

    private static final int MIN_CARDINALITY = 3;

    @Test
    public void testGetMin() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setMin(MIN_CARDINALITY);

        ElementDefinitionAccessorR4 accessor = newElementDefinitionAccessor(elementDefinition);

        assertThat("getMin() has to expose the minimum cardinality of the wrapped element definition",
                accessor.getMin(), Matchers.equalTo(Optional.<Integer>of(Integer.valueOf(MIN_CARDINALITY))));
    }

    /**
     * Builds the accessor for the given element definition. The concrete wiring of the accessor
     * (its constructor signature) is resolved dynamically, so that this test only verifies the
     * behaviour of {@code getMin()} and stays independent of how the accessor is instantiated.
     */
    private static ElementDefinitionAccessorR4 newElementDefinitionAccessor(ElementDefinition elementDefinition) {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementDefinitionAccessorR4.class.getDeclaredConstructors()));
        constructors.sort(Comparator
                .comparingInt((Constructor<?> constructor) -> acceptsElementDefinition(constructor) ? 0 : 1)
                .thenComparingInt(Constructor::getParameterCount));

        ReflectiveOperationException lastError = null;
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = resolveArguments(constructor, elementDefinition);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                lastError = e;
            }
        }
        if (lastError != null) {
            throw new IllegalStateException(
                    "Unable to instantiate " + ElementDefinitionAccessorR4.class.getName(), lastError);
        }
        throw new IllegalStateException("No usable constructor found for " + ElementDefinitionAccessorR4.class.getName());
    }

    private static boolean acceptsElementDefinition(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(ElementDefinition.class)) {
                return true;
            }
        }
        return false;
    }

    private static Object[] resolveArguments(Constructor<?> constructor, ElementDefinition elementDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(ElementDefinition.class)) {
                arguments[i] = elementDefinition;
            } else if (parameterType.isPrimitive()) {
                // Primitive parameters cannot be mocked, so this constructor is skipped.
                return null;
            } else {
                try {
                    arguments[i] = Mockito.mock(parameterType);
                } catch (Throwable t) {
                    // Types that cannot be mocked (e.g. final types without inline mocking)
                    // make this constructor unusable.
                    return null;
                }
            }
        }
        return arguments;
    }
}
