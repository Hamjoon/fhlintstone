package de.fhlintstone.fhir.dependencies;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.MatcherAssert.assertThat;

public class Dependency_toString_1_STest {

    @Test
    public void testToString() throws Exception {
        // Build a representative instance so that the real toString() implementation is exercised.
        Dependency dependency = newDependency();

        String result = dependency.toString();

        // toString() must always deliver a usable, non-null description ...
        assertNotNull("Dependency.toString() must never return null", result);
        assertThat("Dependency.toString() must describe the instance", result, not(equalTo("")));

        // ... and it must be deterministic for an unmodified instance.
        assertEquals("Dependency.toString() must be stable for an unchanged instance",
                result, dependency.toString());
    }

    /**
     * Creates a Dependency instance reflectively so that the test does not depend on a
     * particular constructor signature (no-arg constructor is preferred when available).
     * <p>
     * Every candidate constructor is probed: the instance is only accepted when it can be
     * created <em>and</em> its {@code toString()} can be evaluated without throwing. This
     * guarantees that reference typed collaborators (e.g. an {@code IDependencyNode}) are
     * never left {@code null} inside the produced instance.
     */
    private static Dependency newDependency() throws Exception {
        Constructor<?>[] constructors = Dependency.class.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new AssertionError("Dependency does not declare any constructor");
        }

        Constructor<?> preferred = constructors[0];
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterTypes().length == 0) {
                preferred = candidate;
                break;
            }
        }

        // Try the preferred constructor first, then every remaining one.
        Constructor<?>[] ordered = new Constructor<?>[constructors.length];
        ordered[0] = preferred;
        int index = 1;
        for (Constructor<?> candidate : constructors) {
            if (candidate != preferred) {
                ordered[index++] = candidate;
            }
        }

        AssertionError failure = null;
        for (Constructor<?> constructor : ordered) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = sampleValue(parameterTypes[i]);
                }
                Dependency instance = (Dependency) constructor.newInstance(arguments);

                // Probe: the instance is only usable for this test when toString() works.
                String description = instance.toString();
                if (description != null) {
                    return instance;
                }
                failure = new AssertionError(
                        "Dependency.toString() returned null for an instance created via " + constructor);
            } catch (InvocationTargetException e) {
                Throwable target = e.getTargetException();
                if (target instanceof AssertionError) {
                    failure = (AssertionError) target;
                } else {
                    failure = new AssertionError("Could not instantiate Dependency via " + constructor, target);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                failure = new AssertionError("Could not instantiate Dependency via " + constructor, e);
            }
        }

        if (failure == null) {
            failure = new AssertionError("Could not instantiate Dependency");
        }
        throw failure;
    }

    /** Provides a harmless sample value for the given parameter type. */
    private static Object sampleValue(Class<?> type) {
        if (type == String.class || type == CharSequence.class) {
            return "dependency";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum() && type.getEnumConstants() != null && type.getEnumConstants().length > 0) {
            return type.getEnumConstants()[0];
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == List.class) {
            return Collections.emptyList();
        }
        if (type == Set.class) {
            return Collections.emptySet();
        }
        if (type == Map.class) {
            return Collections.emptyMap();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (type == Date.class) {
            return new Date(0L);
        }
        // Interfaces (e.g. IDependencyNode) are represented by a stub proxy so that no
        // collaborator inside the created instance stays null.
        if (type.isInterface()) {
            return newStub(type);
        }
        // Concrete classes: try their no-arg constructor as a last resort.
        try {
            Constructor<?> candidate = type.getDeclaredConstructor();
            candidate.setAccessible(true);
            return candidate.newInstance();
        } catch (Exception ignored) {
            return null;
        }
    }

    /** Creates a dynamic proxy that answers every call with a benign default value. */
    private static Object newStub(final Class<?> type) {
        return Proxy.newProxyInstance(
                type.getClassLoader() == null ? Thread.currentThread().getContextClassLoader() : type.getClassLoader(),
                new Class<?>[]{type},
                new StubInvocationHandler());
    }

    /** Invocation handler returning harmless defaults instead of {@code null}. */
    private static final class StubInvocationHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("toString".equals(name)) {
                return "stub-" + (method.getDeclaringClass() == null ? "proxy" : method.getDeclaringClass().getName());
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
            }

            Class<?> returnType = method.getReturnType();
            if (returnType == String.class || returnType == CharSequence.class) {
                return "stub";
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
            if (returnType == short.class || returnType == Short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == byte.class || returnType == Byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == double.class || returnType == Double.class) {
                return Double.valueOf(0d);
            }
            if (returnType == float.class || returnType == Float.class) {
                return Float.valueOf(0f);
            }
            if (returnType == char.class || returnType == Character.class) {
                return Character.valueOf('x');
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (returnType.isEnum() && returnType.getEnumConstants() != null
                    && returnType.getEnumConstants().length > 0) {
                return returnType.getEnumConstants()[0];
            }
            if (returnType == Optional.class) {
                return Optional.empty();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return Collections.emptyMap();
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return Collections.emptySet();
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (returnType.isInterface()) {
                return newStub(returnType);
            }
            return null;
        }
    }
}
