// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tests the delegation of {@link PropertyAccessorR5#getName()} to the wrapped property.
 */
public class PropertyAccessorR5_getName_1_SBTest {

    private static final String PROPERTY_NAME = "customerNumber";

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newAccessorDelegatingToPropertyNamed(PROPERTY_NAME);

        assertThat(accessor.getName(), Matchers.equalTo(PROPERTY_NAME));
    }

    /**
     * Builds a {@link PropertyAccessorR5} whose wrapped property reports {@code propertyName},
     * so that the delegation performed by {@code getName()} can be verified.
     */
    private static PropertyAccessorR5 newAccessorDelegatingToPropertyNamed(String propertyName) throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterTypes().length, right.getParameterTypes().length);
            }
        });

        Throwable failure = null;
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                PropertyAccessorR5 accessor =
                        (PropertyAccessorR5) constructor.newInstance(newArguments(constructor, propertyName));
                injectProperty(accessor, propertyName);
                if (propertyName.equals(accessor.getName())) {
                    return accessor;
                }
                failure = new AssertionError("getName() does not return the name of the wrapped property");
            } catch (Throwable error) {
                failure = error;
            }
        }
        throw new IllegalStateException("Unable to create a PropertyAccessorR5 instance", failure);
    }

    private static Object[] newArguments(Constructor<?> constructor, String propertyName) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = newArgument(parameterTypes[i], propertyName);
        }
        return arguments;
    }

    private static Object newArgument(Class<?> parameterType, String propertyName) {
        if (parameterType.isPrimitive()) {
            return defaultValueOf(parameterType);
        }
        if (parameterType.isArray() || Modifier.isFinal(parameterType.getModifiers())) {
            return null;
        }
        if (!hasStringGetName(parameterType)) {
            return Mockito.mock(parameterType);
        }
        return Mockito.mock(parameterType, nameAnswer(propertyName));
    }

    private static Answer<Object> nameAnswer(final String propertyName) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("getName".equals(invocation.getMethod().getName())) {
                    return propertyName;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    private static void injectProperty(PropertyAccessorR5 accessor, String propertyName) {
        try {
            for (Class<?> type = PropertyAccessorR5.class;
                 type != null && !Object.class.equals(type);
                 type = type.getSuperclass()) {
                Field field;
                try {
                    field = type.getDeclaredField("property");
                } catch (NoSuchFieldException notFound) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive()
                        || fieldType.isArray()
                        || Modifier.isFinal(fieldType.getModifiers())
                        || !hasStringGetName(fieldType)) {
                    continue;
                }
                field.setAccessible(true);
                field.set(accessor, Mockito.mock(fieldType, nameAnswer(propertyName)));
                return;
            }
        } catch (Throwable ignored) {
            // Best effort only - the constructor normally wires the property itself.
        }
    }

    private static boolean hasStringGetName(Class<?> type) {
        try {
            Method method = type.getMethod("getName");
            return String.class.equals(method.getReturnType());
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    private static Object defaultValueOf(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\u0000');
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0.0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
