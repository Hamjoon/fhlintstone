// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.fhir.elements.ElementTreeBuilder
// public IElementTree buildElementTree(
//             IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure)
// @Override
//     public IElementTree buildElementTree(
//             IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure) {
//         logger.entry(structureDefinition, baseStructure);
//         final var tree = new ElementTree(structureDefinition, baseStructure);
//         final var rootNode = buildTreeInternal(tree, structureDefinition, Optional.of(baseStructure));
//         tree.setRootNode(rootNode);
//         return logger.exit(tree);
//     }
public class ElementTreeBuilder_buildElementTree_2_SBTest {

    @Test
    public void testBuildElementTree() {
        // given - a structure definition and its base structure, both without any content
        final IStructureDefinitionAccessor structureDefinition = emptyStructureDefinition();
        final IStructureDefinitionAccessor baseStructure = emptyStructureDefinition();

        // ElementTreeBuilder does not offer a no-argument constructor - it expects its services
        // (e.g. an accessor provider and a framework type locator) to be injected, therefore the
        // instance is created through the available constructor using mocks for all parameters.
        final ElementTreeBuilder elementTreeBuilder = createElementTreeBuilder();

        // when - the element tree is built out of the structure definition and its base structure
        final var elementTree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        // then - a tree is returned and it owns a root node built from the given structure definition
        assertNotNull("buildElementTree() has to return an element tree", elementTree);
        assertNotNull("the returned element tree has to provide a root node", elementTree.getRootNode());
    }

    /**
     * Creates an {@code ElementTreeBuilder} instance by using the constructor that expects the most
     * arguments (the one with the injected services) and supplying a mock (or a sensible default
     * value) for every single parameter. This keeps the test independent of the exact signatures and
     * locations of the injected service types.
     *
     * @return an {@code ElementTreeBuilder} ready to be used by the test
     */
    private static ElementTreeBuilder createElementTreeBuilder() {
        final List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementTreeBuilder.class.getDeclaredConstructors()));

        // the constructor with the most parameters is the one expecting the injected services
        constructors.sort(Comparator.comparingInt(Constructor::getParameterCount).reversed());

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
            }

            try {
                return (ElementTreeBuilder) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next available constructor
            }
        }

        throw new IllegalStateException("Unable to create an ElementTreeBuilder instance for the test.");
    }

    /**
     * Creates a value that can be passed to a constructor parameter of the given type: default values
     * for primitives, empty values for strings and arrays and mocks for everything else.
     *
     * @param type the type of the constructor parameter
     * @return a value usable for the given parameter type
     */
    private static Object createArgument(final Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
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
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        try {
            return mock(type);
        } catch (Throwable throwable) {
            // some types cannot be mocked - fall back to null in that case
            return null;
        }
    }

    /**
     * Creates a structure definition mock that behaves like an empty structure definition: every
     * collection, iterable, stream, optional, map or array it is asked for is empty and every scalar
     * value is the according default value. This keeps {@code buildElementTree(..)} on the safe side,
     * no matter which details of the structure definition it inspects while walking the tree.
     *
     * @return an "empty" structure definition mock
     */
    private static IStructureDefinitionAccessor emptyStructureDefinition() {
        return mock(IStructureDefinitionAccessor.class, invocation -> {
            // never interfere with the object methods of the mock itself
            if (invocation.getMethod().getDeclaringClass() == Object.class) {
                return RETURNS_DEFAULTS.answer(invocation);
            }

            final Class<?> returnType = invocation.getMethod().getReturnType();

            if (Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType)) {
                return new ArrayList<>();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return new HashMap<>();
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (Stream.class.isAssignableFrom(returnType)) {
                return Stream.empty();
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (returnType == String.class) {
                return "";
            }
            if (returnType == boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == char.class) {
                return Character.valueOf('\0');
            }
            if (returnType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == float.class) {
                return Float.valueOf(0.0f);
            }
            if (returnType == double.class) {
                return Double.valueOf(0.0d);
            }

            return RETURNS_DEFAULTS.answer(invocation);
        });
    }
}
