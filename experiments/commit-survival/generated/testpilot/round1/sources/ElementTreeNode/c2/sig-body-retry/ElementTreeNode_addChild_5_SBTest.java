// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addChild(IElementTreeNode node)
// void addChild(IElementTreeNode node) {
//         logger.entry(node);
//         this.childNodes.add(node);
//         this.nodeListCache.invalidate(NodeListKey.CHILDREN);
//         this.childByLocalNameCache.invalidate(node.getLocalName());
//         logger.exit();
//     }
public class ElementTreeNode_addChild_5_SBTest {

    @Test
    public void testAddChild() throws Exception {
        // given
        ElementTreeNode node = newNode();

        IElementTreeNode firstChild = Mockito.mock(IElementTreeNode.class);
        Mockito.when(firstChild.getLocalName()).thenReturn("first");

        IElementTreeNode secondChild = Mockito.mock(IElementTreeNode.class);
        Mockito.when(secondChild.getLocalName()).thenReturn("second");

        // when
        node.addChild(firstChild);
        node.addChild(secondChild);

        // then - both nodes are appended, in insertion order
        List<IElementTreeNode> childNodes = readChildNodes(node);
        assertNotNull("the child node list must not be null", childNodes);
        assertThat(childNodes.size(), Matchers.is(2));
        assertThat(childNodes, Matchers.contains(firstChild, secondChild));

        // then - the local name of every added child is taken into account
        //       (used to invalidate the childByLocalName cache)
        Mockito.verify(firstChild).getLocalName();
        Mockito.verify(secondChild).getLocalName();
    }

    /**
     * Creates an {@link ElementTreeNode} instance.
     * <p>
     * {@code ElementTreeNode} does not provide a no-argument constructor, therefore the
     * declared constructor is resolved reflectively and filled with harmless dummy
     * values (mocks for object/interface parameters, {@link Optional#empty()} for
     * optionals, empty strings/primitives/arrays otherwise). This keeps the test free of
     * any dependency on the concrete parameter types of the production constructor.
     */
    private static ElementTreeNode newNode() throws Exception {
        Constructor<?> constructor = widestConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dummyValue(parameterTypes[i]);
        }

        return (ElementTreeNode) constructor.newInstance(arguments);
    }

    private static Constructor<?> widestConstructor() {
        Constructor<?> result = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (result == null || candidate.getParameterCount() > result.getParameterCount()) {
                result = candidate;
            }
        }
        if (result == null) {
            throw new IllegalStateException("ElementTreeNode does not declare any constructor");
        }
        return result;
    }

    private static Object dummyValue(Class<?> type) {
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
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
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            return null;
        }
    }

    /**
     * Reads the internal child node list of the given tree node.
     */
    @SuppressWarnings("unchecked")
    private static List<IElementTreeNode> readChildNodes(ElementTreeNode node) throws Exception {
        Field childNodesField = ElementTreeNode.class.getDeclaredField("childNodes");
        childNodesField.setAccessible(true);
        return (List<IElementTreeNode>) childNodesField.get(node);
    }
}
