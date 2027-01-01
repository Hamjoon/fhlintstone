// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Arrays;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public boolean hasValues()
public class PropertyAccessorR4B_hasValues_7_STest {

    @Test
    public void testHasValues() {
        PropertyAccessorR4B accessor = newPropertyAccessor();

        // A freshly created accessor does not carry any values yet.
        assertFalse("A newly created PropertyAccessorR4B must not report any values.",
                accessor.hasValues());

        // The result has to stay stable for repeated queries.
        assertEquals("hasValues() must return a consistent result.",
                accessor.hasValues(), accessor.hasValues());
    }

    /**
     * Creates an instance of the class under test by using the constructor with the
     * smallest number of parameters and filling every parameter with a sensible
     * default (mocks for interfaces / accessor collaborators, {@code null} or the
     * primitive default otherwise).
     */
    private static PropertyAccessorR4B newPropertyAccessor() {
        Constructor<?>[] constructors = PropertyAccessorR4B.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4B) constructor
                        .newInstance(defaultArguments(constructor.getParameterTypes()));
            } catch (ReflectiveOperationException | LinkageError ignored) {
                // try the next candidate constructor
            }
        }

        fail("Unable to create an instance of " + PropertyAccessorR4B.class.getName());
        return null;
    }

    private static Object[] defaultArguments(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(final Class<?> type) {
        if (type.isInterface() || type == Accessor.class || type == IAccessorCache.class) {
            return Mockito.mock(type);
        }
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
