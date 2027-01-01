// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Verifies {@link Dependency#toString()}.
 *
 * <p>The original variant of this test failed with</p>
 * <pre>
 * java.lang.NullPointerException: Cannot invoke
 * "de.fhlintstone.fhir.dependencies.IDependencyNode.getResourceURI()"
 * because "&lt;local2&gt;.dependent" is null
 * </pre>
 * <p>because a bare partial mock ({@code CALLS_REAL_METHODS}) executes the real rendering
 * code while every node reference of the instance is still {@code null}. The references are
 * therefore seeded with stubs before the real implementation is exercised.</p>
 */
public class Dependency_toString_1_SUTest {

    private static final int MAX_NESTING_DEPTH = 3;

    @Test
    public void testToString() {
        // A partially mocked instance so that the real Dependency#toString() implementation
        // is executed instead of a stubbed one.
        final Dependency dependency =
                Mockito.mock(Dependency.class, Mockito.CALLS_REAL_METHODS);

        // Seed all node references so that the real toString() can walk the graph
        // without running into uninitialized (null) state.
        seedNodeReferences(dependency, 0);

        final String actual = dependency.toString();

        // The string representation must always be available ...
        assertThat("Dependency#toString() must never return null",
                actual, Matchers.notNullValue(String.class));

        // ... and it must actually describe the dependency (i.e. it is not blank).
        assertThat("Dependency#toString() must return a non-empty representation",
                actual.isEmpty(), Matchers.is(false));

        // toString() is expected to be a pure, deterministic rendering of the state.
        assertThat("Dependency#toString() must be stable across invocations",
                dependency.toString(), Matchers.is(actual));
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IDependencyNode newNodeStub() {
        return Mockito.mock(IDependencyNode.class,
                Dependency_toString_1_SUTest::renderFriendlyAnswer);
    }

    /**
     * Answers every invocation with a non-null, harmless value so that the rendering
     * under test never trips over a missing collaborator.
     */
    private static Object renderFriendlyAnswer(final InvocationOnMock invocation) {
        return nonNullDefaultValue(invocation.getMethod().getReturnType());
    }

    private static Object nonNullDefaultValue(final Class<?> type) {
        if (type == String.class) {
            return "urn:stub:resource";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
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
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.empty();
        }
        if (type.isInterface() && type != Object.class) {
            return Mockito.mock(type, Dependency_toString_1_SUTest::renderFriendlyAnswer);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static void seedNodeReferences(final Object target, final int depth) {
        if (target == null || depth > MAX_NESTING_DEPTH) {
            return;
        }
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            for (final Field field : type.getDeclaredFields()) {
                seedField(target, field, depth);
            }
            type = type.getSuperclass();
        }
    }

    @SuppressWarnings("unchecked")
    private static void seedField(final Object target, final Field field, final int depth) {
        try {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                return;
            }
            final Class<?> owner = field.getDeclaringClass();
            if (owner.getName().startsWith("org.mockito.")
                    || owner.getName().startsWith("net.bytebuddy.")
                    || owner.getName().startsWith("org.hamcrest.")) {
                return;
            }

            final Class<?> fieldType = field.getType();
            field.setAccessible(true);
            Object value = field.get(target);

            // direct node reference (e.g. the "dependent" field)
            if (IDependencyNode.class.isAssignableFrom(fieldType)) {
                if (value == null) {
                    field.set(target, fieldType.isInterface()
                            ? Mockito.mock(fieldType,
                            Dependency_toString_1_SUTest::renderFriendlyAnswer)
                            : newNodeStub());
                }
                return;
            }

            // array of nodes
            if (fieldType.isArray()
                    && IDependencyNode.class.isAssignableFrom(fieldType.getComponentType())) {
                if (value == null) {
                    value = Array.newInstance(fieldType.getComponentType(), 1);
                    field.set(target, value);
                }
                if (Array.getLength(value) > 0) {
                    Array.set(value, 0, newNodeStub());
                }
                return;
            }

            // collection of nodes
            if (Collection.class.isAssignableFrom(fieldType)
                    && nodeTypeArgument(field.getGenericType()) != null) {
                Collection<Object> collection;
                if (value == null) {
                    collection = new ArrayList<Object>();
                    field.set(target, collection);
                } else {
                    collection = (Collection<Object>) value;
                }
                if (collection.isEmpty()) {
                    collection.add(newNodeStub());
                }
                return;
            }

            // map keyed by nodes
            if (Map.class.isAssignableFrom(fieldType)) {
                final Type[] arguments = typeArguments(field.getGenericType());
                if (arguments.length > 0
                        && !(arguments[0] instanceof Class)
                        || (arguments.length > 0
                        && !IDependencyNode.class.isAssignableFrom((Class<?>) arguments[0]))) {
                    return;
                }
                Map<Object, Object> map;
                if (value == null) {
                    map = new HashMap<Object, Object>();
                    field.set(target, map);
                } else {
                    map = (Map<Object, Object>) value;
                }
                if (map.isEmpty()) {
                    final Object entryValue = (arguments.length > 1 && arguments[1] instanceof Class)
                            ? nonNullDefaultValue((Class<?>) arguments[1])
                            : newNodeStub();
                    map.put(newNodeStub(), entryValue);
                }
                return;
            }

            if (isOpaque(fieldType)) {
                return;
            }

            if (value == null) {
                value = instantiate(fieldType);
                if (value == null) {
                    return;
                }
                field.set(target, value);
            }
            seedNodeReferences(value, depth + 1);
        } catch (final Throwable ignored) {
            // Seeding is best effort - the assertions below decide whether the
            // rendering of the dependency succeeded.
        }
    }

    private static Class<?> nodeTypeArgument(final Type genericType) {
        for (final Type argument : typeArguments(genericType)) {
            if (argument instanceof Class
                    && IDependencyNode.class.isAssignableFrom((Class<?>) argument)) {
                return (Class<?>) argument;
            }
        }
        return null;
    }

    private static Type[] typeArguments(final Type genericType) {
        if (genericType instanceof ParameterizedType) {
            return ((ParameterizedType) genericType).getActualTypeArguments();
        }
        return new Type[0];
    }

    private static boolean isOpaque(final Class<?> type) {
        if (type.isPrimitive() || type.isArray() || type.isEnum()
                || type.isInterface() || type.isAnnotation()) {
            return true;
        }
        final String name = type.getName();
        return name.startsWith("java.")
                || name.startsWith("javax.")
                || name.startsWith("jakarta.")
                || name.startsWith("sun.")
                || name.startsWith("org.mockito.")
                || name.startsWith("net.bytebuddy.")
                || name.startsWith("org.hamcrest.")
                || name.startsWith("kotlin.");
    }

    private static Object instantiate(final Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final Throwable ignored) {
            return null;
        }
    }
}
