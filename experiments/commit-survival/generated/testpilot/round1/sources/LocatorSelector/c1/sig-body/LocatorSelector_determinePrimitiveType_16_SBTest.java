package de.fhlintstone.accessors.implementations;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
// @Override
//     public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
//         return this.locatorSupplier.get().determinePrimitiveType(frameworkType);
//     }
public class LocatorSelector_determinePrimitiveType_16_SBTest {

    /** Stands in for the {@code TypeName} the located locator answers with. */
    private static final Object PRIMITIVE_TYPE = new Object() {
        @Override
        public String toString() {
            return "primitive-type";
        }
    };

    @Test
    public void testDeterminePrimitiveType() throws Exception {
        // LocatorSelector#determinePrimitiveType merely forwards the call to the locator that is
        // handed out by its locatorSupplier, therefore a stubbed supplier/locator pair is enough.
        Field locatorSupplierField = findField(LocatorSelector.class, "locatorSupplier");
        locatorSupplierField.setAccessible(true);

        final Class<?> supplierType = locatorSupplierField.getType();
        final Class<?> locatorType = resolveLocatorType(locatorSupplierField);

        Object stubLocator = stub(locatorType, method ->
                "determinePrimitiveType".equals(method.getName()) ? Optional.of(PRIMITIVE_TYPE) : null);
        Object stubSupplier = stub(supplierType, method -> stubLocator);

        LocatorSelector locatorSelector = createLocatorSelector(supplierType, stubSupplier);
        locatorSupplierField.set(locatorSelector, stubSupplier);

        Method determinePrimitiveType = findMethod(LocatorSelector.class, "determinePrimitiveType", 1);
        assertNotNull("LocatorSelector#determinePrimitiveType(TypeName) is missing", determinePrimitiveType);
        determinePrimitiveType.setAccessible(true);

        Object frameworkType = createArgument(determinePrimitiveType.getParameterTypes()[0]);
        Object result = determinePrimitiveType.invoke(locatorSelector, new Object[]{frameworkType});

        assertTrue("Expected an Optional, but was: " + result, result instanceof Optional);
        Optional<?> primitiveType = (Optional<?>) result;
        assertTrue("Expected the delegated Optional to be present", primitiveType.isPresent());
        assertSame("Expected the locator's answer to be returned unchanged",
                PRIMITIVE_TYPE, primitiveType.get());
    }

    private static Object stub(final Class<?> type, final Function<Method, Object> answer) {
        ClassLoader classLoader = type.getClassLoader();
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        return Proxy.newProxyInstance(classLoader, new Class<?>[]{type}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString":
                        return "stub of " + type.getName();
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return proxy == (args != null && args.length > 0 ? args[0] : null);
                    default:
                        return null;
                }
            }
            return answer.apply(method);
        });
    }

    private static Class<?> resolveLocatorType(Field locatorSupplierField) {
        Type genericType = locatorSupplierField.getGenericType();
        if (genericType instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) genericType).getActualTypeArguments()) {
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
        }
        for (Method method : locatorSupplierField.getType().getMethods()) {
            Class<?> returnType = method.getReturnType();
            if (method.getParameterCount() == 0 && !returnType.isPrimitive()
                    && returnType != void.class && returnType != Object.class
                    && returnType != String.class) {
                return returnType;
            }
        }
        throw new IllegalStateException("Cannot determine the locator type of "
                + locatorSupplierField.getType().getName());
    }

    private static LocatorSelector createLocatorSelector(Class<?> supplierType, Object stubSupplier) {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = parameterTypes[i] == supplierType
                        ? stubSupplier
                        : createArgument(parameterTypes[i]);
            }
            try {
                return (LocatorSelector) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next available constructor
            }
        }
        throw new IllegalStateException("Cannot instantiate " + LocatorSelector.class.getName());
    }

    private static Object createArgument(Class<?> type) {
        if (type.isPrimitive()) {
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
                return 0.0f;
            }
            if (type == double.class) {
                return 0.0d;
            }
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            if (type.isInterface()) {
                return stub(type, method -> null);
            }
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new IllegalStateException(type.getName() + " has no field '" + name + "'");
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                return method;
            }
        }
        return null;
    }
}
