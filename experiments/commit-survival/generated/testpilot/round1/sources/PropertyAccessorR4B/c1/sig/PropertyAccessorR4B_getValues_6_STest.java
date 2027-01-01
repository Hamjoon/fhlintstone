// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.mockito.Mockito;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR4B_getValues_6_STest {

    @Test
    public void testGetValues() {
        PropertyAccessorR4B accessor = newAccessor();
        assertNotNull("Could not create a PropertyAccessorR4B instance for the test", accessor);

        @SuppressWarnings("rawtypes")
        List values = accessor.getValues();

        // the accessor must always hand out a (possibly empty) list, never null
        assertNotNull("getValues() must never return null", values);

        // the delivered snapshot is stable: repeated calls return the same content
        @SuppressWarnings("rawtypes")
        List valuesAgain = accessor.getValues();
        assertEquals("getValues() must deliver a consistent result", values, valuesAgain);

        // the result is an immutable list, therefore modifications have to be rejected
        try {
            values.add("this is no accessor");
            fail("getValues() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }
    }

    /**
     * Creates an instance of the class under test by trying all declared constructors,
     * starting with the one having the fewest parameters. Missing dependencies are
     * replaced by Mockito stubs resp. primitive default values.
     */
    private static PropertyAccessorR4B newAccessor() {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(PropertyAccessorR4B.class.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = stub(parameterTypes[i]);
            }
            try {
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | ClassCastException ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static Object stub(Class<?> type) {
        if (type.isPrimitive()) {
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
                return 0f;
            }
            if (type == double.class) {
                return 0d;
            }
            return null;
        }
        if (type == String.class) {
            return "";
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            return null;
        }
    }
}
