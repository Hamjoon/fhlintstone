package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class PropertyAccessorR5_getDefinition_3_SBTest {

    private static final String DEFINITION = "the property definition";

    @Test
    public void testGetDefinition() throws Exception {
        // The concrete type of the wrapped property is resolved from the production
        // code itself, so that no (possibly missing) import of that type is required.
        Constructor<?> constructor = shortestConstructor(PropertyAccessorR5.class);
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        Object property = null;
        Method definitionGetter = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (isMockable(parameterType)) {
                Object mock = Mockito.mock(parameterType);
                arguments[i] = mock;
                if (definitionGetter == null) {
                    Method candidate = findNoArgMethod(parameterType, "getDefinition");
                    if (candidate != null) {
                        property = mock;
                        definitionGetter = candidate;
                    }
                }
            } else {
                arguments[i] = defaultValue(parameterType);
            }
        }

        assertNotNull("No parameter with a getDefinition() method could be mocked.", property);

        Mockito.when(definitionGetter.invoke(property)).thenReturn(DEFINITION);

        PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor.newInstance(arguments);

        assertThat(accessor.getDefinition(), Matchers.is(DEFINITION));
    }

    private static Constructor<?> shortestConstructor(Class<?> type) {
        Constructor<?> shortest = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (shortest == null || candidate.getParameterCount() < shortest.getParameterCount()) {
                shortest = candidate;
            }
        }
        if (shortest == null) {
            throw new IllegalStateException("No constructor found for " + type.getName());
        }
        shortest.setAccessible(true);
        return shortest;
    }

    private static boolean isMockable(Class<?> type) {
        if (type.isPrimitive() || type.isArray()) {
            return false;
        }
        return !type.getName().startsWith("java.");
    }

    private static Object defaultValue(Class<?> type) {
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

    private static Method findNoArgMethod(Class<?> type, String name) {
        if (type == null || type == Object.class) {
            return null;
        }
        try {
            Method method = type.getDeclaredMethod(name);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException ignored) {
            // keep searching the type hierarchy
        }
        for (Class<?> implementedInterface : type.getInterfaces()) {
            Method method = findNoArgMethod(implementedInterface, name);
            if (method != null) {
                return method;
            }
        }
        return findNoArgMethod(type.getSuperclass(), name);
    }
}
