// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ElementTreeNode_addChild_5_SBTest {

    @Test
    public void testAddChild() throws Throwable {
        // given a child node which knows its local name
        IElementTreeNode child = Mockito.mock(IElementTreeNode.class);
        Mockito.when(child.getLocalName()).thenReturn("child");

        // given a node under test (created without knowing the concrete constructor signature)
        ElementTreeNode node = null;
        for (Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> parameterType = parameterTypes[i];
                    if (parameterType == String.class) {
                        arguments[i] = "parent";
                    } else if (IElementDefinitionAccessor.class.isAssignableFrom(parameterType)) {
                        arguments[i] = Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
                    } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                        arguments[i] = Boolean.FALSE;
                    } else if (parameterType == int.class || parameterType == Integer.class) {
                        arguments[i] = Integer.valueOf(0);
                    } else if (parameterType == long.class || parameterType == Long.class) {
                        arguments[i] = Long.valueOf(0L);
                    } else if (parameterType == double.class || parameterType == Double.class) {
                        arguments[i] = Double.valueOf(0.0d);
                    } else if (parameterType.isInterface() || !Modifier.isFinal(parameterType.getModifiers())) {
                        arguments[i] = Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
                    } else {
                        arguments[i] = null;
                    }
                }
                node = (ElementTreeNode) constructor.newInstance(arguments);
                break;
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        if (node == null) {
            node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        }

        // given the internal state which is used by addChild(...)
        Field childNodesField = null;
        for (Class<?> type = ElementTreeNode.class; type != null && childNodesField == null; type = type.getSuperclass()) {
            try {
                childNodesField = type.getDeclaredField("childNodes");
            } catch (NoSuchFieldException ignored) {
                // look in the super class
            }
        }
        assertNotNull("ElementTreeNode has no field 'childNodes'", childNodesField);
        childNodesField.setAccessible(true);
        if (childNodesField.get(node) == null) {
            childNodesField.set(node, List.class.isAssignableFrom(childNodesField.getType())
                    ? new ArrayList<Object>()
                    : Mockito.mock(childNodesField.getType()));
        }

        String[] otherFields = { "nodeListCache", "childByLocalNameCache", "logger" };
        for (String fieldName : otherFields) {
            Field field = null;
            for (Class<?> type = ElementTreeNode.class; type != null && field == null; type = type.getSuperclass()) {
                try {
                    field = type.getDeclaredField(fieldName);
                } catch (NoSuchFieldException ignored) {
                    // look in the super class
                }
            }
            if (field == null) {
                continue;
            }
            field.setAccessible(true);
            if (field.get(node) == null) {
                field.set(node, Mockito.mock(field.getType()));
            }
        }

        int sizeBefore = childNodesField.get(node) instanceof List
                ? ((List<?>) childNodesField.get(node)).size()
                : -1;

        // when
        node.addChild(child);

        // then the child has been added to the child nodes and its local name has been used
        // to invalidate the corresponding caches
        Object childNodes = childNodesField.get(node);
        if (childNodes instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> children = (List<Object>) childNodes;
            assertThat(children, Matchers.hasItem((Object) child));
            assertThat(children.size(), Matchers.equalTo(sizeBefore + 1));
        } else if (childNodes instanceof Collection) {
            Mockito.verify((Collection) childNodes).add(child);
        } else {
            fail("Unexpected type of the child nodes: " + childNodes);
        }
        Mockito.verify(child).getLocalName();
    }
}
