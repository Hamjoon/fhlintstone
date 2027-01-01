// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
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

        final ElementTreeBuilder elementTreeBuilder = new ElementTreeBuilder();

        // when - the element tree is built out of the structure definition and its base structure
        final var elementTree = elementTreeBuilder.buildElementTree(structureDefinition, baseStructure);

        // then - a tree is returned and it owns a root node built from the given structure definition
        assertNotNull("buildElementTree() has to return an element tree", elementTree);
        assertNotNull("the returned element tree has to provide a root node", elementTree.getRootNode());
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
