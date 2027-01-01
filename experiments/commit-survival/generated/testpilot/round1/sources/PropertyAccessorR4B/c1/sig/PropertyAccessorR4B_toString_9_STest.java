// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
public class PropertyAccessorR4B_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4B accessor = newPropertyAccessor();

        String result = accessor.toString();

        // toString() must always deliver a usable description of the accessor.
        assertThat("toString() must not return null", result, Matchers.notNullValue());
        assertThat("toString() must not be blank", result.trim(), Matchers.not(Matchers.isEmptyString()));
        // Repeated calls have to deliver the very same description.
        assertThat("toString() must be stable", result, Matchers.equalTo(accessor.toString()));
    }

    /**
     * Creates an instance of the class under test without depending on one concrete
     * constructor signature: every declared constructor is tried, missing collaborators
     * are replaced by mocks / default values.
     */
    private static PropertyAccessorR4B newPropertyAccessor() throws Exception {
        Constructor<?>[] constructors = PropertyAccessorR4B.class.getDeclaredConstructors();
        Exception lastFailure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = argumentFor(parameterTypes[i]);
                }
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception failure) {
                lastFailure = failure;
            }
        }
        throw new AssertionError("Could not create an instance of "
                + PropertyAccessorR4B.class.getName(), lastFailure);
    }

    private static Object argumentFor(Class<?> type) {
        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable notMockable) {
                return type == String.class ? "" : null;
            }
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
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }
}
