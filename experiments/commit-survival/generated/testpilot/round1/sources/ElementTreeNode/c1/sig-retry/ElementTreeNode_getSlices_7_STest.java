// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public ImmutableList<IElementTreeNode> getSlices()
public class ElementTreeNode_getSlices_7_STest {

    /**
     * Builds a node through its documented constructor
     * (IElementTree, IElementDefinitionAccessor, String, Optional&lt;String&gt;,
     * Optional&lt;IElementDefinitionAccessor&gt;, Optional&lt;IElementDefinitionAccessor&gt;,
     * ElementBaseRelationship, Optional&lt;ElementTreeNode&gt;).
     *
     * The signature is resolved reflectively so that the test does not depend on
     * the concrete location/type of the surrounding model types; every parameter
     * receives a neutral value (empty Optional, empty String, mock for interfaces,
     * first enum constant for enums).
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor definition) throws Exception {
        Constructor<?> constructor = null;
        Constructor<?> fallback = null;

        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 8) {
                if (fallback == null) {
                    fallback = candidate;
                }
                if (parameters[1] == IElementDefinitionAccessor.class) {
                    constructor = candidate;
                    break;
                }
            }
        }

        if (constructor == null) {
            constructor = fallback;
        }

        assertNotNull("ElementTreeNode must expose the constructor taking the element definition",
                constructor);
        constructor.setAccessible(true);

        Class<?>[] parameters = constructor.getParameterTypes();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = neutralValue(parameters[i], definition);
        }

        return (ElementTreeNode) constructor.newInstance(arguments);
    }

    private static Object neutralValue(Class<?> type, IElementDefinitionAccessor definition) {
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
        }
        if (definition != null && type.isInstance(definition)) {
            return definition;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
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
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    @Test
    public void testGetSlices() throws Exception {
        // A tree node is driven by its element definition. A plain mock definition
        // carries no slicing information at all (Mockito returns empty collections
        // for collection typed accessors), so the node must not report any slices.
        IElementDefinitionAccessor definition = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = createNode(definition);

        // The contract of getSlices(): it never returns null, it always hands out
        // a (possibly empty) immutable list of slice nodes.
        assertThat("getSlices() must never return null",
                node.getSlices(), Matchers.notNullValue());

        // Without any slicing configuration the slice list has to stay empty.
        assertTrue("A node without slicing configuration must not report slices",
                node.getSlices().isEmpty());

        // Repeated access must be stable and must not modify the node.
        assertThat("getSlices() must return a stable, empty result on repeated calls",
                node.getSlices(), Matchers.empty());
        assertTrue("getSlices() must not change the state of the node",
                node.getSlices().isEmpty());
    }
}
