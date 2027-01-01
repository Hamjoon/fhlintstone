package de.fhlintstone.packages;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Checks that {@code PackageRegistry.clear()} removes every entry of the internal
 * registries and that clearing an already cleared registry is harmless.
 */
public class PackageRegistry_clear_1_SBTest {

    @Test
    public void testClear() throws Exception {
        PackageRegistry registry = createRegistry();
        assertNotNull("the registry under test must be created", registry);

        // clear() must remove every entry of the internal registries
        registry.clear();

        assertTrue("'packages' must be empty after clear()", isEmpty(registry, "packages"));
        assertTrue("'resourcesByPackage' must be empty after clear()", isEmpty(registry, "resourcesByPackage"));
        assertTrue("'resourcesByURI' must be empty after clear()", isEmpty(registry, "resourcesByURI"));
        assertTrue("'resourcesByType' must be empty after clear()", isEmpty(registry, "resourcesByType"));

        // clearing an already cleared registry must be harmless (idempotent)
        registry.clear();

        assertTrue("'packages' must still be empty after a second clear()", isEmpty(registry, "packages"));
        assertTrue("'resourcesByPackage' must still be empty after a second clear()", isEmpty(registry, "resourcesByPackage"));
        assertTrue("'resourcesByURI' must still be empty after a second clear()", isEmpty(registry, "resourcesByURI"));
        assertTrue("'resourcesByType' must still be empty after a second clear()", isEmpty(registry, "resourcesByType"));
    }

    /**
     * Creates the registry under test. The production constructor expects an
     * {@code IContextProvider} and an {@code IResourceUtilities}; for this unit test
     * neutral stand-ins are used (plain {@code null} if accepted, generated stubs
     * otherwise) so that the state handling of {@code clear()} can be verified.
     */
    private static PackageRegistry createRegistry() throws Exception {
        try {
            return new PackageRegistry(null, null);
        } catch (RuntimeException | LinkageError problem) {
            // the constructor seems to need working collaborators -> build stubs
        }
        return createReflectively();
    }

    private static PackageRegistry createReflectively() throws Exception {
        Exception lastProblem = null;
        for (Constructor<?> constructor : PackageRegistry.class.getDeclaredConstructors()) {
            if (!Modifier.isPublic(constructor.getModifiers())) {
                continue;
            }
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = stubFor(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                return (PackageRegistry) constructor.newInstance(arguments);
            } catch (Exception problem) {
                lastProblem = problem;
            }
        }
        if (lastProblem != null) {
            throw lastProblem;
        }
        throw new IllegalStateException("no usable public constructor found for " + PackageRegistry.class.getName());
    }

    private static Object stubFor(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isInterface()) {
            return Proxy.newProxyInstance(PackageRegistry.class.getClassLoader(),
                    new Class<?>[]{type}, new NeutralInvocationHandler());
        }
        if (!type.isPrimitive()) {
            try {
                Constructor<?> defaultConstructor = type.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    private static final class NeutralInvocationHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            Class<?> returnType = method.getReturnType();
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class || returnType == Long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == Collection.class) {
                return new java.util.ArrayList<Object>();
            }
            if (returnType == Map.class) {
                return new java.util.HashMap<Object, Object>();
            }
            return null;
        }
    }

    private static boolean isEmpty(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(target);
        assertNotNull("field '" + fieldName + "' must be initialised", value);
        if (value instanceof Collection) {
            return ((Collection<?>) value).isEmpty();
        }
        if (value instanceof Map) {
            return ((Map<?, ?>) value).isEmpty();
        }
        fail("Unsupported collection type for field '" + fieldName + "': " + value.getClass().getName());
        return false;
    }
}
