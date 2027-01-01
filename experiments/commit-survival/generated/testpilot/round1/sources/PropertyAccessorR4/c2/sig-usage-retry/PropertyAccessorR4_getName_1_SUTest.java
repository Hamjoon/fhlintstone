package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Unit test for {@link PropertyAccessorR4#getName()}.
 *
 * <p>{@code PropertyAccessorR4} does not provide a no-argument constructor (it requires an
 * {@code IAccessorCache} and a {@code Property}), therefore the instances used here are created
 * reflectively with stubbed dependencies. This keeps the test independent of the concrete
 * constructor signature while still executing the production code.</p>
 */
public class PropertyAccessorR4_getName_1_SUTest {

    private static final String STUB_VALUE = "stub-value";
    private static final int MAX_CREATION_DEPTH = 3;

    @Test
    public void testGetName() {
        final PropertyAccessorR4 accessor = newAccessor();
        assertNotNull("PropertyAccessorR4 must be instantiable", accessor);

        final String name = accessor.getName();

        // the accessor must always report a usable name
        assertThat("PropertyAccessorR4#getName() must not return null", name, Matchers.notNullValue());
        assertThat("PropertyAccessorR4#getName() must not return an empty String", name, Matchers.not(Matchers.is("")));

        // getName() is expected to be stable/independent of any state changes
        assertThat("PropertyAccessorR4#getName() must return the same value on repeated calls",
                accessor.getName(), Matchers.equalTo(name));
        assertThat("PropertyAccessorR4#getName() must return the same value after another call",
                newAccessor().getName(), Matchers.equalTo(name));
    }

    // ------------------------------------------------------------------ helpers

    private static PropertyAccessorR4 newAccessor() {
        final Object instance = instantiate(PropertyAccessorR4.class);
        if (!(instance instanceof PropertyAccessorR4)) {
            throw new AssertionError("Unable to create an instance of PropertyAccessorR4");
        }
        return (PropertyAccessorR4) instance;
    }

    private static Object instantiate(final Class<?> type) {
        for (Constructor<?> constructor : constructorsSortedByArity(type)) {
            final Object instance = tryInstantiate(constructor);
            if (instance != null) {
                return instance;
            }
        }
        return null;
    }

    private static List<Constructor<?>> constructorsSortedByArity(final Class<?> type) {
        final List<Constructor<?>> constructors = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        // simple insertion sort: constructors with fewer parameters are tried first
        for (int i = 1; i < constructors.size(); i++) {
            final Constructor<?> current = constructors.get(i);
            int j = i - 1;
            while (j >= 0 && constructors.get(j).getParameterTypes().length > current.getParameterTypes().length) {
                constructors.set(j + 1, constructors.get(j));
                j--;
            }
            constructors.set(j + 1, current);
        }
        return constructors;
    }

    private static Object tryInstantiate(final Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createValue(parameterTypes[i], 0);
            }
            final Object instance = constructor.newInstance(arguments);
            fillStringFields(instance);
            return instance;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object createValue(final Class<?> type, final int depth) {
        if (type == null || depth > MAX_CREATION_DEPTH) {
            return null;
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == String.class) {
            return STUB_VALUE;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0D);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (type.isInterface()) {
            return createStub(type, depth);
        }
        return instantiate(type);
    }

    private static Object createStub(final Class<?> interfaceType, final int depth) {
        final ClassLoader classLoader = interfaceType.getClassLoader() != null
                ? interfaceType.getClassLoader()
                : PropertyAccessorR4.class.getClassLoader();
        return Proxy.newProxyInstance(classLoader, new Class<?>[] { interfaceType }, new InvocationHandler() {
            @Override
            public Object invoke(final Object proxy, final Method method, final Object[] arguments) {
                final String methodName = method.getName();
                if ("toString".equals(methodName)) {
                    return "stub<" + interfaceType.getName() + ">";
                }
                if ("hashCode".equals(methodName)) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(methodName)) {
                    return Boolean.valueOf(arguments != null && arguments.length > 0 && proxy == arguments[0]);
                }
                return createValue(method.getReturnType(), depth + 1);
            }
        });
    }

    /** Best effort: makes sure no stubbed dependency hands out a {@code null} String. */
    private static void fillStringFields(final Object target) {
        if (target == null) {
            return;
        }
        Class<?> current = target.getClass();
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                try {
                    if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, STUB_VALUE);
                    }
                } catch (Throwable ignored) {
                    // never fail the test because of a stub
                }
            }
            current = current.getSuperclass();
        }
    }
}
