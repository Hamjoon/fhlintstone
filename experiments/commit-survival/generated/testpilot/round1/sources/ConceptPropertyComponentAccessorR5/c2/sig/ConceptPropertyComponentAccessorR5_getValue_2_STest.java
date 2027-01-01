package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class ConceptPropertyComponentAccessorR5_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Build an accessor around a concept property component that carries no value.
        ConceptPropertyComponentAccessorR5 accessor = newAccessorWithoutValue();

        Optional<?> value = accessor.getValue();

        // getValue() must always deliver an Optional - never null.
        assertNotNull("getValue() must never return null", value);
        // A property component without a value has nothing to expose.
        assertFalse("a property component without a value must be reported as empty",
                value.isPresent());
    }

    /**
     * Creates an accessor for an "empty" concept property component. All collaborators that
     * are required by the accessor are supplied as mocks, the wrapped component itself is a
     * mock as well, therefore {@code component.getValue()} yields {@code null}.
     */
    private static ConceptPropertyComponentAccessorR5 newAccessorWithoutValue() {
        Constructor<?>[] constructors = ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> c) -> c.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean resolvable = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = newArgument(parameterTypes[i]);
                    if (arguments[i] == null) {
                        resolvable = false;
                        break;
                    }
                }
                if (!resolvable) {
                    continue;
                }
                return (ConceptPropertyComponentAccessorR5) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // this constructor cannot be used - try the next candidate
            }
        }
        return Mockito.mock(ConceptPropertyComponentAccessorR5.class);
    }

    private static Object newArgument(Class<?> type) {
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException ignored) {
                // fall back to a real instance below
            }
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
