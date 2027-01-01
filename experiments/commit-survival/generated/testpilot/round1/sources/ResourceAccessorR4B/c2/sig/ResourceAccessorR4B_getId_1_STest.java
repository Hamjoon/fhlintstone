// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

// de.fhlintstone.accessors.model.ResourceAccessorR4B
// public Optional<String> getId()
public class ResourceAccessorR4B_getId_1_STest {

    @Test
    public void testGetId() throws Exception {
        ResourceAccessorR4B accessor = newResourceAccessor();

        Optional<String> id = accessor.getId();

        // getId() is part of the accessor contract and must always deliver an
        // Optional (empty when no identifier is available, never null).
        assertThat("getId() must never return null", id, is(notNullValue()));
    }

    /**
     * Builds a usable {@link ResourceAccessorR4B} instance without depending on one
     * concrete constructor signature: every declared constructor is tried with
     * harmless placeholder arguments, the first one that can be invoked wins.
     */
    private static ResourceAccessorR4B newResourceAccessor() throws ReflectiveOperationException {
        Constructor<?>[] constructors = ResourceAccessorR4B.class.getDeclaredConstructors();
        ReflectiveOperationException lastFailure = null;

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }

            try {
                return (ResourceAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException e) {
                lastFailure = e;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("ResourceAccessorR4B does not declare any constructor");
    }

    private static Object sampleValue(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "resource-id";
            }
            if (type.isInterface()) {
                return Mockito.mock(type);
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }
}
