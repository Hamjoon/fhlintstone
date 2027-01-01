// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link PropertyAccessorR4#getMinCardinality()}, which simply delegates to the
 * minimum cardinality of the wrapped property.
 */
public class PropertyAccessorR4_getMinCardinality_4_SBTest {

    private static final int MIN_CARDINALITY = 3;

    @Test
    public void testGetMinCardinality() throws Exception {
        PropertyAccessorR4 accessor = accessorWrapping(MIN_CARDINALITY);

        int minCardinality = accessor.getMinCardinality();

        assertEquals("getMinCardinality() has to return the cardinality of the wrapped property",
                MIN_CARDINALITY, minCardinality);
        assertThat(minCardinality, Matchers.equalTo(MIN_CARDINALITY));

        // the result must follow the wrapped property and must not be a hard coded value
        assertEquals(0, accessorWrapping(0).getMinCardinality());
        assertEquals(7, accessorWrapping(7).getMinCardinality());
    }

    /**
     * Creates a {@link PropertyAccessorR4} whose wrapped property reports the given minimum cardinality.
     */
    private static PropertyAccessorR4 accessorWrapping(int minCardinality) throws Exception {
        PropertyAccessorR4 accessor = createAccessor();

        Field propertyField = findField(PropertyAccessorR4.class, "property");
        assertNotNull("PropertyAccessorR4 is expected to provide a 'property' field", propertyField);
        propertyField.setAccessible(true);
        propertyField.set(accessor, propertyStub(minCardinality, propertyField.getType()));

        return accessor;
    }

    /**
     * Builds an accessor instance without knowing the concrete constructor signature: every constructor
     * is tried with generated dummy arguments, otherwise a partial mock (real methods) is used.
     */
    private static PropertyAccessorR4 createAccessor() {
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyValue(parameterTypes[i]);
                if (arguments[i] == null && parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        return Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object dummyValue(Class<?> type) {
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
            return Character.valueOf(' ');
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
        if (type == String.class) {
            return "";
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * A mock of the wrapped property that answers {@code getMinCardinality()} with the given value.
     */
    private static Object propertyStub(final int minCardinality, final Class<?> propertyType) {
        return Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if ("getMinCardinality".equals(method.getName())) {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == int.class || returnType == Integer.class) {
                        return Integer.valueOf(minCardinality);
                    }
                    if (returnType == long.class || returnType == Long.class) {
                        return Long.valueOf(minCardinality);
                    }
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        return null;
    }
}
