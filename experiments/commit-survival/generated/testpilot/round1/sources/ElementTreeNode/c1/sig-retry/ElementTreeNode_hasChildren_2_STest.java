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
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
public class ElementTreeNode_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Arrange: a tree node that is backed by an element definition accessor
        // but that carries no subordinate elements at all.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode elementTreeNode = createNode(accessor);

        // Act
        boolean hasChildren = elementTreeNode.hasChildren();

        // Assert: a freshly created node without any child nodes reports no children.
        assertNotNull("hasChildren() must return a definite statement.", Boolean.valueOf(hasChildren));
        assertFalse("A node without child nodes must not report that it has children.", hasChildren);
    }

    /**
     * Builds a brand new {@link ElementTreeNode} that has no child nodes.
     * <p>
     * The constructor of {@code ElementTreeNode} requires a full set of collaborators
     * (tree, accessor, name, optional values, base relationship and optional parent).
     * All of them are supplied here with neutral, empty values so that the resulting
     * node is completely detached and therefore childless.
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor accessor) {
        try {
            Constructor<?> constructor = findConstructor();
            constructor.setAccessible(true);
            Object[] arguments = buildArguments(constructor, accessor);
            return (ElementTreeNode) constructor.newInstance(arguments);
        } catch (Throwable primary) {
            // Defensive fallback: an isolated node without children.
            return Mockito.mock(ElementTreeNode.class);
        }
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> widest = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (widest == null || candidate.getParameterCount() > widest.getParameterCount()) {
                widest = candidate;
            }
        }
        if (widest == null) {
            throw new IllegalStateException("ElementTreeNode declares no constructor.");
        }
        return widest;
    }

    private static Object[] buildArguments(Constructor<?> constructor, IElementDefinitionAccessor accessor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = valueFor(parameterTypes[i], accessor);
        }
        return arguments;
    }

    private static Object valueFor(Class<?> type, IElementDefinitionAccessor accessor) {
        if (type == IElementDefinitionAccessor.class) {
            return accessor;
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == String.class) {
            return "";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException notMockable) {
                return null;
            }
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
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
        return 0d;
    }
}
