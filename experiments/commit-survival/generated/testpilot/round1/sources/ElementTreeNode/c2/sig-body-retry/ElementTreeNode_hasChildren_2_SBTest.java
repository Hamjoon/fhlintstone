// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
// @Override
//     public boolean hasChildren() {
//         return !this.childNodes.isEmpty();
//     }
public class ElementTreeNode_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() throws Exception {
        // A freshly created tree node has no child nodes yet,
        // therefore hasChildren() must report false.
        ElementTreeNode node = createEmptyNode();

        assertFalse("A newly created ElementTreeNode must not report any children.",
                node.hasChildren());
    }

    /**
     * Builds a brand new (childless) ElementTreeNode.
     * <p>
     * The public constructor of ElementTreeNode needs a full set of collaborators
     * (tree, accessor, name, id, further accessors, relationship and optional parent).
     * All of them are supplied here with harmless default values so that the node is
     * created in its initial state - without any child nodes.
     */
    private static ElementTreeNode createEmptyNode() throws Exception {
        Constructor<?> constructor = findConstructor(ElementTreeNode.class);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createValue(parameterTypes[i]);
        }

        try {
            return (ElementTreeNode) constructor.newInstance(arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }

    private static Constructor<?> findConstructor(Class<?> type) {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == 8) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("No constructor found for " + type.getName());
        }
        return fallback;
    }

    private static Object createValue(Class<?> parameterType) {
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == Optional.class) {
            return Optional.empty();
        }
        if (parameterType == IElementDefinitionAccessor.class) {
            return Mockito.mock(IElementDefinitionAccessor.class);
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return (byte) 0;
        }
        if (parameterType == short.class) {
            return (short) 0;
        }
        if (parameterType == int.class) {
            return 0;
        }
        if (parameterType == long.class) {
            return 0L;
        }
        if (parameterType == float.class) {
            return 0f;
        }
        if (parameterType == double.class) {
            return 0d;
        }
        if (parameterType == char.class) {
            return (char) 0;
        }
        return Mockito.mock(parameterType);
    }
}
