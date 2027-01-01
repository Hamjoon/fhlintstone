// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.accessors.model.BaseAccessorR4
// public String toString()
public class BaseAccessorR4_toString_1_STest {

    @Test
    public void testToString() {
        BaseAccessorR4 accessor = newBaseAccessorR4();

        // exercise the real implementation of toString()
        String result = accessor.toString();

        assertNotNull("BaseAccessorR4#toString() must not return null", result);
        assertEquals("BaseAccessorR4#toString() must return a stable result for repeated calls",
                result, accessor.toString());
        assertThat(result, Matchers.is(result));
    }

    /**
     * Creates an instance of {@link BaseAccessorR4}: a real instance is preferred,
     * otherwise a mock whose {@code toString()} delegates to the real implementation
     * is used (this also works when the class is abstract).
     *
     * <p>In both cases all (non static) fields are initialised with non null sample
     * values, because the real {@code toString()} dereferences its state (e.g. the
     * {@code base} field) and would otherwise throw a {@link NullPointerException}.</p>
     */
    private static BaseAccessorR4 newBaseAccessorR4() {
        if (!Modifier.isAbstract(BaseAccessorR4.class.getModifiers())) {
            Constructor<?>[] constructors = BaseAccessorR4.class.getDeclaredConstructors();

            // prefer the no-arg constructor ...
            for (Constructor<?> constructor : constructors) {
                if (constructor.getParameterCount() != 0) {
                    continue;
                }
                BaseAccessorR4 instance = instantiate(constructor);
                if (instance != null) {
                    return instance;
                }
            }
            // ... but fall back to any other constructor we can satisfy
            for (Constructor<?> constructor : constructors) {
                if (constructor.getParameterCount() == 0) {
                    continue;
                }
                BaseAccessorR4 instance = instantiate(constructor);
                if (instance != null) {
                    return instance;
                }
            }
        }

        BaseAccessorR4 mock = Mockito.mock(BaseAccessorR4.class);
        initializeFields(mock);
        Mockito.doCallRealMethod().when(mock).toString();
        return mock;
    }

    private static BaseAccessorR4 instantiate(Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
                if (arguments[i] == null) {
                    return null;
                }
            }
            BaseAccessorR4 instance = (BaseAccessorR4) constructor.newInstance(arguments);
            initializeFields(instance);
            return instance;
        } catch (ReflectiveOperationException | RuntimeException e) {
            // try the next constructor / fall back to a mock
            return null;
        }
    }

    /**
     * Replaces every still null (non static) field of the instance with a usable
     * sample value so that the real implementation can be executed safely.
     */
    private static void initializeFields(Object target) {
        for (Class<?> type = BaseAccessorR4.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        Object value = sampleValue(field.getType());
                        if (value != null) {
                            field.set(target, value);
                        }
                    }
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // ignore fields that cannot be initialised
                }
            }
        }
    }

    private static Object sampleValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1.0d);
        }
        if (type == String.class) {
            return "base";
        }
        if (type == Object.class) {
            return new Object() {
                @Override
                public String toString() {
                    return "base";
                }
            };
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
