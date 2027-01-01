package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

/**
 * Verifies that {@link ElementTree#getNode(IElementDefinitionAccessor)} rejects elements which are
 * not part of the element tree.
 */
public class ElementTree_getNode_1_SBTest {

    private static final String NOT_PART_OF_THE_ELEMENT_TREE = "Element is not part of the element tree";

    @Test
    public void testGetNode() throws Exception {
        // given: an element tree that does not contain any element at all
        final IElementDefinitionAccessor foreignElement = Mockito.mock(IElementDefinitionAccessor.class);
        final ElementTree elementTree = emptyElementTree();

        // when / then: asking for an element that is not part of the tree
        //              must result in an IllegalArgumentException
        try {
            elementTree.getNode(foreignElement);
            fail("Expected an IllegalArgumentException, because the element is not part of the element tree.");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), is(NOT_PART_OF_THE_ELEMENT_TREE));
        }

        // the failing lookup must not change the state of the tree:
        // a second call with the very same element behaves identically
        try {
            elementTree.getNode(foreignElement);
            fail("Expected an IllegalArgumentException on the repeated lookup as well.");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), is(NOT_PART_OF_THE_ELEMENT_TREE));
        }
    }

    /**
     * Creates an {@link ElementTree} which is backed by an empty element index.
     * <p>
     * The instance is created without running the constructor of {@link ElementTree}, because that
     * constructor derives the content of the tree from the given structure definition. A structure
     * definition which is only a mock does not provide any elements, therefore the tree cannot be
     * built (this is what caused the {@link NullPointerException} on
     * {@code IElementTreeNode.getChildren()} in the former version of this test). Supplying an
     * empty index keeps the test focused on {@link ElementTree#getNode(IElementDefinitionAccessor)}
     * and on elements which are not part of the tree.
     */
    private static ElementTree emptyElementTree() throws Exception {
        final ElementTree elementTree = Mockito.mock(ElementTree.class, Mockito.CALLS_REAL_METHODS);
        for (final Field field : instanceFields(elementTree.getClass())) {
            if (!isRelevant(field)) {
                continue;
            }
            field.setAccessible(true);
            field.set(elementTree, replacementFor(field));
        }
        return elementTree;
    }

    private static List<Field> instanceFields(final Class<?> type) {
        final List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && !field.getType().isPrimitive()) {
                    fields.add(field);
                }
            }
        }
        return fields;
    }

    /**
     * The element index (a supplier providing the element to node mapping) and the logger are the
     * only collaborators used by {@code getNode(...)}.
     */
    private static boolean isRelevant(final Field field) {
        return field.getType().isInterface() || field.getName().toLowerCase().contains("logger");
    }

    private static Object replacementFor(final Field field) {
        final Class<?> type = field.getType();
        if (type.isInterface()) {
            final boolean elementIndex = declaresNoArgGet(type);
            return Proxy.newProxyInstance(ElementTree.class.getClassLoader(), new Class<?>[] { type },
                    (proxy, method, arguments) -> elementIndex && isNoArgGet(method)
                            ? new HashMap<IElementDefinitionAccessor, IElementTreeNode>()
                            : neutralValue(proxy, method, arguments));
        }
        try {
            final Answer<Object> answer = new Answer<Object>() {
                @Override
                public Object answer(final InvocationOnMock invocation) {
                    return neutralValue(invocation.getMock(), invocation.getMethod(), invocation.getArguments());
                }
            };
            return Mockito.mock(type, answer);
        } catch (final RuntimeException exception) {
            return null;
        }
    }

    private static boolean declaresNoArgGet(final Class<?> type) {
        for (final Method method : type.getMethods()) {
            if (isNoArgGet(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNoArgGet(final Method method) {
        return "get".equals(method.getName()) && method.getParameterCount() == 0;
    }

    private static Object neutralValue(final Object proxy, final Method method, final Object[] arguments) {
        final Class<?> returnType = method.getReturnType();
        if (returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class || returnType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class || returnType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class || returnType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == char.class || returnType == Character.class) {
            return Character.valueOf('\u0000');
        }
        if (returnType == int.class || returnType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class || returnType == Long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class || returnType == Float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class || returnType == Double.class) {
            return Double.valueOf(0d);
        }
        if (returnType.isArray()) {
            return Array.newInstance(returnType.getComponentType(), 0);
        }
        if (returnType.isEnum()) {
            final Object[] constants = returnType.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        // e.g. Logger.throwing(Throwable) returns the throwable which is thrown afterwards
        if (arguments != null && arguments.length == 1 && returnType.isInstance(arguments[0])) {
            return arguments[0];
        }
        // fluent APIs return the receiver itself
        if (returnType.isInstance(proxy)) {
            return proxy;
        }
        return null;
    }
}
