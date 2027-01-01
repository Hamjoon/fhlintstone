// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getTypeCode()
// @Override
//     public String getTypeCode() {
//         return this.property.getTypeCode();
//     }
public class PropertyAccessorR5_getTypeCode_2_SBTest {

    private static final String EXPECTED_TYPE_CODE = "R5-TYPE-CODE";

    @Test
    public void testGetTypeCode() throws Throwable {
        final Class<?> accessorType = PropertyAccessorR5.class;

        // Locate the wrapped property (the collaborator getTypeCode() delegates to).
        Field propertyField = findPropertyField(accessorType);
        assertNotNull("PropertyAccessorR5 does not expose a usable 'property' field", propertyField);

        final Class<?> propertyType = propertyField.getType();
        assertTrue("The wrapped property must provide getTypeCode()", hasGetTypeCode(propertyType));

        // A stand-in for the wrapped property that answers getTypeCode() with a known value.
        final List<String> invokedMethods = new ArrayList<String>();
        Object property = newPropertyMock(propertyType, invokedMethods);

        // Create the accessor under test (constructor injection or field injection).
        Object accessor = newAccessor(accessorType, propertyType, property, propertyField);
        assertNotNull("Could not create an instance of " + accessorType.getName(), accessor);

        // Exercise the method under test.
        Method getTypeCode = accessorType.getMethod("getTypeCode");
        Object actual = invoke(getTypeCode, accessor);

        // getTypeCode() must hand through the type code of the wrapped property.
        assertEquals(EXPECTED_TYPE_CODE, actual);
        assertThat(invokedMethods, Matchers.hasItem("getTypeCode"));
    }

    // ------------------------------------------------------------------ helpers

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Object newPropertyMock(final Class<?> propertyType, final List<String> invokedMethods) {
        Answer answer = new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Method invoked = invocation.getMethod();
                invokedMethods.add(invoked.getName());
                if ("getTypeCode".equals(invoked.getName()) && invoked.getParameterTypes().length == 0) {
                    return EXPECTED_TYPE_CODE;
                }
                return defaultValue(invoked.getReturnType());
            }
        };
        return Mockito.mock((Class) propertyType, answer);
    }

    private static Object newAccessor(Class<?> accessorType, Class<?> propertyType, Object property,
                                      Field propertyField) {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(accessorType.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                int diff = score(left, propertyType) - score(right, propertyType);
                if (diff != 0) {
                    return -diff;
                }
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            Object[] args = argumentsFor(constructor.getParameterTypes(), propertyType, property);
            if (args == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(args);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        try {
            Constructor<?> noArg = accessorType.getDeclaredConstructor();
            noArg.setAccessible(true);
            Object instance = noArg.newInstance();
            propertyField.setAccessible(true);
            propertyField.set(instance, property);
            return instance;
        } catch (Throwable ignored) {
            // fall through to failure below
        }

        fail("Unable to instantiate " + accessorType.getName());
        return null;
    }

    private static int score(Constructor<?> constructor, Class<?> propertyType) {
        int score = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (!parameterType.isPrimitive() && propertyType.isAssignableFrom(parameterType)) {
                score++;
            }
        }
        return score;
    }

    private static Object[] argumentsFor(Class<?>[] parameterTypes, Class<?> propertyType, Object property) {
        Object[] args = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive()) {
                args[i] = defaultValue(parameterType);
            } else if (propertyType.isAssignableFrom(parameterType)) {
                args[i] = property;
            } else if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                args[i] = Mockito.mock(parameterType);
            } else if (parameterType == String.class) {
                args[i] = "";
            } else {
                return null;
            }
        }
        return args;
    }

    private static Field findPropertyField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if ("property".equals(field.getName())) {
                    return field;
                }
            }
        }
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (hasGetTypeCode(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean hasGetTypeCode(Class<?> type) {
        try {
            Method method = type.getMethod("getTypeCode");
            return Modifier.isPublic(method.getModifiers()) && method.getReturnType() == String.class;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }

    private static Object invoke(Method method, Object target) throws Throwable {
        method.setAccessible(true);
        try {
            return method.invoke(target);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            throw (cause == null ? exception : cause);
        }
    }

    private static Object defaultValue(Class<?> type) {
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
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == String.class) {
            return "";
        }
        return null;
    }
}
