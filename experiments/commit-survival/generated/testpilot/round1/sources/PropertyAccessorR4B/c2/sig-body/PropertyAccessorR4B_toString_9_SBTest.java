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

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests {@link PropertyAccessorR4B#toString()}, which simply delegates to the
 * {@code toString()} of the wrapped property.
 */
public class PropertyAccessorR4B_toString_9_SBTest {

    private static final String PROPERTY_DESCRIPTION = "sample.property.value";

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4B accessor = newAccessor();

        Field propertyField = findPropertyField();
        assertNotNull("PropertyAccessorR4B must expose a 'property' field", propertyField);

        Object property = readProperty(accessor);
        if (property == null) {
            property = newValueOf(propertyField.getType());
            writeProperty(accessor, property);
        }

        String expected = property.toString();
        String actual = accessor.toString();

        assertNotNull("toString() must not return null", actual);
        assertThat("toString() must delegate to the wrapped property", actual, Matchers.equalTo(expected));
    }

    /**
     * Creates an instance of the class under test using whichever declared constructor
     * can be fed with suitable dummy values (the wrapped property value is reused when
     * a constructor parameter matches its type).
     */
    private static PropertyAccessorR4B newAccessor() throws Exception {
        Class<?> accessorType = PropertyAccessorR4B.class;
        Field propertyField = findPropertyField();
        Object propertyValue = (propertyField == null) ? null : newValueOf(propertyField.getType());

        Exception lastFailure = null;
        for (Constructor<?> constructor : accessorType.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (propertyValue != null && parameterTypes[i].isInstance(propertyValue)) {
                    arguments[i] = propertyValue;
                } else {
                    try {
                        arguments[i] = newValueOf(parameterTypes[i]);
                    } catch (RuntimeException cannotCreate) {
                        usable = false;
                        break;
                    }
                }
            }
            if (!usable) {
                continue;
            }
            try {
                return (PropertyAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception e) {
                lastFailure = e;
            }
        }
        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("No usable constructor found for " + accessorType.getName());
    }

    private static Field findPropertyField() {
        for (Class<?> current = PropertyAccessorR4B.class; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        return null;
    }

    private static Object readProperty(PropertyAccessorR4B accessor) throws Exception {
        Field field = findPropertyField();
        if (field == null) {
            return null;
        }
        field.setAccessible(true);
        return field.get(accessor);
    }

    private static void writeProperty(PropertyAccessorR4B accessor, Object value) throws Exception {
        Field field = findPropertyField();
        assertNotNull(field);
        field.setAccessible(true);
        field.set(accessor, value);
    }

    /**
     * Builds a usable value for the given type: plain values for simple types, a freshly
     * created instance or a mock for complex types.
     */
    private static Object newValueOf(Class<?> type) {
        if (type == String.class || type == Object.class || type == CharSequence.class) {
            return PROPERTY_DESCRIPTION;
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
            return Float.valueOf(0.0f);
        }
        if (type == double.class) {
            return Double.valueOf(0.0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type);
        }
        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (Exception ignored) {
            // fall back to a mock below
        }
        return Mockito.mock(type);
    }
}
