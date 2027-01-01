// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean hasValues()
// @Override
//     public boolean hasValues() {
//         return this.property.hasValues();
//     }
public class PropertyAccessorR5_hasValues_7_SBTest {

    @Test
    public void testHasValues() throws Exception {
        // The accessor delegates to its wrapped property, so the property is replaced
        // by a stub whose hasValues() result can be controlled by the test.
        Field propertyField = findPropertyField(PropertyAccessorR5.class);
        propertyField.setAccessible(true);

        // Instance is created without invoking a constructor (Objenesis), therefore the
        // test does not depend on the concrete constructor signature of the accessor.
        PropertyAccessorR5 accessor =
                Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        propertyField.set(accessor, propertyStub(propertyField.getType(), true));
        assertTrue("hasValues() must return true when the wrapped property has values",
                accessor.hasValues());

        propertyField.set(accessor, propertyStub(propertyField.getType(), false));
        assertFalse("hasValues() must return false when the wrapped property has no values",
                accessor.hasValues());
    }

    /**
     * Creates a stub of the given property type whose no-arg {@code hasValues()} method
     * returns the given value.
     */
    private static Object propertyStub(final Class<?> propertyType, final boolean hasValues) {
        return Mockito.mock(propertyType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if ("hasValues".equals(method.getName()) && method.getParameterTypes().length == 0) {
                    return Boolean.valueOf(hasValues);
                }
                return defaultValue(method, invocation);
            }
        });
    }

    /**
     * Locates the field holding the wrapped property (a field named "property" whose type
     * declares a no-arg {@code hasValues()} method).
     */
    private static Field findPropertyField(Class<?> owner) {
        Field fallback = null;
        for (Class<?> type = owner; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!declaresHasValues(field.getType())) {
                    continue;
                }
                if ("property".equals(field.getName())) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("No property field found in " + owner.getName());
    }

    private static boolean declaresHasValues(Class<?> type) {
        for (Method method : type.getMethods()) {
            if ("hasValues".equals(method.getName()) && method.getParameterTypes().length == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValue(Method method, InvocationOnMock invocation) {
        String name = method.getName();
        if ("toString".equals(name)) {
            return "PropertyStub";
        }
        if ("hashCode".equals(name)) {
            return Integer.valueOf(System.identityHashCode(invocation.getMock()));
        }
        if ("equals".equals(name)) {
            Object[] arguments = invocation.getArguments();
            return Boolean.valueOf(arguments.length == 1 && arguments[0] == invocation.getMock());
        }
        Class<?> returnType = method.getReturnType();
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class) {
            return Float.valueOf(0F);
        }
        if (returnType == double.class) {
            return Double.valueOf(0D);
        }
        if (returnType == char.class) {
            return Character.valueOf((char) 0);
        }
        return null;
    }
}
