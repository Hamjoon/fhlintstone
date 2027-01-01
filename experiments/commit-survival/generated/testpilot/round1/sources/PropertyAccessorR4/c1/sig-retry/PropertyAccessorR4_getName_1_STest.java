// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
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
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getName()
public class PropertyAccessorR4_getName_1_STest {

    private static final String EXPECTED_NAME = "name";

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR4 accessor = createAccessor();

        String name = accessor.getName();

        // getName() must deliver a usable property name ...
        assertThat(name, Matchers.notNullValue());

        // ... and it must be stable, i.e. repeated calls return the same value.
        assertThat(accessor.getName(), Matchers.equalTo(name));
    }

    /**
     * PropertyAccessorR4 requires an IAccessorCache and a Property instance, therefore
     * suitable collaborators are created reflectively so that this test does not depend
     * on the concrete Property API (only on the constructor signature).
     */
    private static PropertyAccessorR4 createAccessor() throws Exception {
        Class<?> propertyType = propertyType();

        List<Object> candidates = new ArrayList<Object>();
        Object mocked = mockProperty(propertyType);
        if (mocked != null) {
            candidates.add(mocked);
        }
        Object real = realProperty(propertyType);
        if (real != null) {
            candidates.add(real);
        }

        Throwable lastError = null;
        PropertyAccessorR4 fallback = null;
        for (Object property : candidates) {
            try {
                PropertyAccessorR4 accessor = newAccessor(propertyType, property);
                if (accessor.getName() != null) {
                    return accessor;
                }
                if (fallback == null) {
                    fallback = accessor;
                }
            } catch (Throwable t) {
                lastError = t;
            }
        }

        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("Unable to create a PropertyAccessorR4 instance", lastError);
    }

    private static PropertyAccessorR4 newAccessor(Class<?> propertyType, Object property) throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, new NameAnswer());
        Constructor<?> constructor =
                PropertyAccessorR4.class.getDeclaredConstructor(IAccessorCache.class, propertyType);
        constructor.setAccessible(true);
        return (PropertyAccessorR4) constructor.newInstance(cache, property);
    }

    private static Class<?> propertyType() {
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && IAccessorCache.class.isAssignableFrom(parameterTypes[0])) {
                return parameterTypes[1];
            }
        }
        throw new IllegalStateException(
                "PropertyAccessorR4 provides no (IAccessorCache, Property) constructor");
    }

    private static Object mockProperty(Class<?> propertyType) {
        try {
            return Mockito.mock(propertyType, new NameAnswer());
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object realProperty(Class<?> propertyType) {
        Object instance = null;
        try {
            instance = propertyType.getConstructor(String.class).newInstance(EXPECTED_NAME);
        } catch (Throwable ignored) {
            try {
                Constructor<?> constructor = propertyType.getDeclaredConstructor();
                constructor.setAccessible(true);
                instance = constructor.newInstance();
            } catch (Throwable ignoredAgain) {
                return null;
            }
        }

        try {
            Method setter = propertyType.getMethod("setName", String.class);
            setter.invoke(instance, EXPECTED_NAME);
        } catch (Throwable ignored) {
            // no such setter - not a problem
        }

        try {
            for (Field field : propertyType.getDeclaredFields()) {
                if (field.getType() == String.class) {
                    try {
                        field.setAccessible(true);
                        field.set(instance, EXPECTED_NAME);
                    } catch (Throwable ignored) {
                        // ignore unreadable fields
                    }
                }
            }
        } catch (Throwable ignored) {
            // ignore inaccessible fields
        }

        return instance;
    }

    /**
     * Delivers sensible (mostly non-null) values for every invoked method, so that
     * getName() always receives a usable collaborator.
     */
    private static final class NameAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();

            if (returnType == String.class || CharSequence.class.isAssignableFrom(returnType)) {
                return EXPECTED_NAME;
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class || returnType == Long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == double.class || returnType == Double.class) {
                return Double.valueOf(0d);
            }
            if (returnType == float.class || returnType == Float.class) {
                return Float.valueOf(0f);
            }
            if (returnType == short.class || returnType == Short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == byte.class || returnType == Byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == char.class || returnType == Character.class) {
                return Character.valueOf(' ');
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return new HashMap<Object, Object>();
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return new HashSet<Object>();
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }
            if (returnType.isEnum()) {
                Object[] constants = returnType.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }
            return null;
        }
    }
}
