// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getName()
public class PropertyAccessorR5_getName_1_STest {

    private static final String EXPECTED_PROPERTY_NAME = "name";
    private static final int MAX_DEPTH = 4;

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newAccessor();
        assertNotNull("the accessor under test must be created", accessor);

        String name = accessor.getName();

        // The accessor must always expose the name of the property it accesses.
        assertNotNull("getName() must not return null", name);
        assertThat("getName() returns the accessed property name",
                name, Matchers.equalTo(EXPECTED_PROPERTY_NAME));

        // The result must be stable for repeated calls (no side effects).
        assertThat("getName() must return the same value on repeated calls",
                accessor.getName(), Matchers.equalTo(name));
    }

    // ------------------------------------------------------------------
    // helpers used to build the object under test independently of the
    // exact signature of the PropertyAccessorR5 constructor
    // ------------------------------------------------------------------

    private static PropertyAccessorR5 newAccessor() throws Exception {
        Constructor<?> constructor = shortestConstructor(PropertyAccessorR5.class);
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createValue(parameterTypes[i], 0);
        }

        constructor.setAccessible(true);
        PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor.newInstance(arguments);

        // make sure every referenced collaborator carries a usable name
        for (Field field : fieldsOf(accessor.getClass())) {
            try {
                field.setAccessible(true);
                Object value = field.get(accessor);
                if (value != null && !value.getClass().isPrimitive()
                        && !(value instanceof String) && !value.getClass().isArray()) {
                    fillName(value);
                }
            } catch (Throwable ignored) {
                // best effort only
            }
        }
        return accessor;
    }

    private static Constructor<?> shortestConstructor(Class<?> type) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new IllegalStateException("no constructor found for " + type);
        }
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });
        return constructors[0];
    }

    private static Object createValue(Class<?> type, int depth) {
        if (depth > MAX_DEPTH) {
            return null;
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type.isPrimitive()) {
            return primitiveDefault(type);
        }
        if (type == String.class) {
            return EXPECTED_PROPERTY_NAME;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return proxyFor(type, depth);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createValue(parameterTypes[i], depth + 1);
            }
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(arguments);
                fillName(instance);
                return instance;
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static Object proxyFor(Class<?> interfaceType, int depth) {
        ClassLoader classLoader = interfaceType.getClassLoader();
        if (classLoader == null) {
            classLoader = ClassLoader.getSystemClassLoader();
        }
        return Proxy.newProxyInstance(classLoader, new Class<?>[]{interfaceType},
                new StubHandler(depth));
    }

    private static Object primitiveDefault(Class<?> type) {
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
        return null;
    }

    private static void fillName(Object target) {
        if (target == null) {
            return;
        }
        for (Method method : target.getClass().getMethods()) {
            if ("setName".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class) {
                try {
                    method.invoke(target, EXPECTED_PROPERTY_NAME);
                } catch (Throwable ignored) {
                    // best effort only
                }
            }
        }
        for (Field field : fieldsOf(target.getClass())) {
            if (field.getType() != String.class) {
                continue;
            }
            String fieldName = field.getName().toLowerCase();
            if (!"name".equals(fieldName) && !"propertyname".equals(fieldName)) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (field.get(target) == null) {
                    field.set(target, EXPECTED_PROPERTY_NAME);
                }
            } catch (Throwable ignored) {
                // best effort only
            }
        }
    }

    private static List<Field> fieldsOf(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            fields.addAll(Arrays.asList(current.getDeclaredFields()));
            current = current.getSuperclass();
        }
        return fields;
    }

    private static class StubHandler implements InvocationHandler {

        private final int depth;

        StubHandler(int depth) {
            this.depth = depth;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                String methodName = method.getName();
                if ("hashCode".equals(methodName)) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(methodName)) {
                    return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
                }
                if ("toString".equals(methodName)) {
                    return "stub<" + proxy.getClass().getName() + ">";
                }
            }
            return createValue(method.getReturnType(), depth + 1);
        }
    }
}
