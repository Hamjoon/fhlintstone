// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getChild(String localName)
public class ElementTreeNode_getChild_4_SBTest {

    private static final String CACHE_FIELD_NAME = "childByLocalNameCache";
    private static final String KNOWN_LOCAL_NAME = "knownChild";
    private static final String UNKNOWN_LOCAL_NAME = "unknownChild";

    @Test
    public void testGetChild() throws Throwable {
        final Object knownChild = new Object();

        final ElementTreeNode node = createNode();

        // Both look-ups are served from the node's cache of children, so that the resolution of
        // the given local name - and nothing else - is being verified.
        seedChildCache(node, KNOWN_LOCAL_NAME, Optional.of(knownChild));
        seedChildCache(node, UNKNOWN_LOCAL_NAME, Optional.empty());

        final Optional<?> resolvedChild = node.getChild(KNOWN_LOCAL_NAME);
        assertThat("The child registered for the local name must be returned",
                resolvedChild.isPresent(), Matchers.is(true));
        assertThat(resolvedChild.get(), Matchers.sameInstance(knownChild));

        final Optional<?> unresolvedChild = node.getChild(UNKNOWN_LOCAL_NAME);
        assertThat("A local name without a child must resolve to an empty Optional",
                unresolvedChild.isPresent(), Matchers.is(false));
    }

    /**
     * Creates a node instance by using whichever declared constructor can be satisfied.
     */
    private static ElementTreeNode createNode() throws Throwable {
        Throwable failure = null;
        for (final Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                return (ElementTreeNode) constructor.newInstance(argumentsFor(constructor));
            } catch (final Throwable throwable) {
                failure = throwable;
            }
        }
        if (failure != null) {
            throw failure;
        }
        throw new IllegalStateException("ElementTreeNode does not declare any usable constructor");
    }

    private static Object[] argumentsFor(final Constructor<?> constructor) {
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argumentFor(final Class<?> parameterType) {
        if (parameterType == String.class) {
            return "element";
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0d);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            return parameterType.getEnumConstants()[0];
        }
        if (parameterType.isInterface()) {
            return Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
        }
        try {
            final Constructor<?> defaultConstructor = parameterType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (final Throwable throwable) {
            return null;
        }
    }

    /**
     * Registers the given value in the node's cache of children by local name.
     */
    private static void seedChildCache(final ElementTreeNode node, final String localName, final Object child)
            throws Throwable {
        final Field cacheField = findField(node.getClass(), CACHE_FIELD_NAME);
        final Object cache = cacheField.get(node);
        final Method putMethod = cache.getClass().getMethod("put", Object.class, Object.class);
        putMethod.setAccessible(true);
        putMethod.invoke(cache, localName, child);
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (final NoSuchFieldException ignored) {
                // Continue with the next class of the hierarchy.
            }
        }
        throw new NoSuchFieldException(name);
    }
}
