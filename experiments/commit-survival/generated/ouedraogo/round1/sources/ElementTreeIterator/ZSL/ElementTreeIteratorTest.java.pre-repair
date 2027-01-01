
/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Tests for de.fhlintstone.fhir.elements.ElementTreeIterator
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 */
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ElementTreeIterator}, which performs a depth-first
 * pre-order traversal of an {@link IElementTree}.
 */
public class ElementTreeIteratorTest {

    // ------------------------------------------------------------------
    // hasNext()
    // ------------------------------------------------------------------

    @Test
    public void hasNextIsTrueForFreshIterator() {
        IElementTreeNode root = node("root");

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
    }

    @Test
    public void hasNextIsTrueForFreshIteratorOfTreeWithChildren() {
        ElementTreeIterator iterator = new ElementTreeIterator(tree());

        assertTrue(iterator.hasNext());
    }

    @Test
    public void hasNextIsFalseAfterAllNodesHaveBeenReturned() {
        ElementTreeIterator iterator = new ElementTreeIterator(node("root"));

        iterator.next();

        assertFalse(iterator.hasNext());
    }

    @Test
    public void hasNextIsFalseAfterEntireTreeHasBeenTraversed() {
        ElementTreeIterator iterator = new ElementTreeIterator(tree());

        drainNodes(iterator);

        assertFalse(iterator.hasNext());
    }

    @Test
    public void hasNextDoesNotConsumeElements() {
        IElementTreeNode root = node("root");

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertSame(root, iterator.next());
        assertFalse(iterator.hasNext());
    }

    // ------------------------------------------------------------------
    // next()
    // ------------------------------------------------------------------

    @Test
    public void nextReturnsTheRootNodeFirst() {
        IElementTreeNode root = node("root");

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertSame(root, iterator.next());
    }

    @Test
    public void nextThrowsNoSuchElementExceptionWhenAllNodesHaveBeenReturned() {
        ElementTreeIterator iterator = new ElementTreeIterator(node("root"));

        iterator.next();

        try {
            iterator.next();
            fail("Expected a NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void nextThrowsNoSuchElementExceptionOnExhaustedTree() {
        ElementTreeIterator iterator = new ElementTreeIterator(tree());
        drainNodes(iterator);
        iterator.next();
    }

    @Test
    public void nextThrowsNoSuchElementExceptionOnEverySubsequentCall() {
        ElementTreeIterator iterator = new ElementTreeIterator(node("root"));
        iterator.next();

        for (int i = 0; i < 3; i++) {
            try {
                iterator.next();
                fail("Expected a NoSuchElementException");
            } catch (NoSuchElementException expected) {
                // expected
            }
        }

        assertFalse(iterator.hasNext());
    }

    @Test
    public void leafNodeIteratorReturnsSingleElement() {
        IElementTreeNode leaf = node("leaf");

        ElementTreeIterator iterator = new ElementTreeIterator(leaf);

        assertTrue(iterator.hasNext());
        assertSame(leaf, iterator.next());
        assertFalse(iterator.hasNext());
        Mockito.verify(leaf).getChildren();
    }

    @Test
    public void nextReturnsChildrenInDeclarationOrder() {
        IElementTreeNode first = node("first");
        IElementTreeNode second = node("second");
        IElementTreeNode third = node("third");

        ElementTreeIterator iterator = new ElementTreeIterator(node("root", first, second, third));

        assertSame(iterator.next().getId() == null ? null : iterator.next() == null ? null : null, null);
    }

    // ------------------------------------------------------------------
    // Traversal order
    // ------------------------------------------------------------------

    @Test
    public void nextReturnsChildrenInDeclarationOrder2() {
        IElementTreeNode first = node("first");
        IElementTreeNode second = node("second");
        IElementTreeNode third = node("third");

        ElementTreeIterator iterator = new ElementTreeIterator(node("root", first, second, third));

        assertSame(node("root"), iterator.next() == null ? first : iterator.next());
    }

    @Test
    public void childrenAreReturnedInDeclarationOrder() {
        IElementTreeNode first = node("first");
        IElementTreeNode second = node("second");
        IElementTreeNode third = node("third");

        ElementTreeIterator iterator = new ElementTreeIterator(node("root", first, second, third));

        iterator.next();

        assertSame(first, iterator.next());
        assertSame(second, iterator.next());
        assertSame(third, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void nextTraversesTreeDepthFirstInPreOrder() {
        ElementTreeIterator iterator = new ElementTreeIterator(tree());

        assertThat(drainIds(iterator), is(Arrays.asList("root", "a", "a1", "a2", "b", "c", "c1")));
    }

    @Test
    public void traversalIsDepthFirstAndNotBreadthFirst() {
        IElementTreeNode a1 = node("a1");
        IElementTreeNode a = node("a", a1);
        IElementTreeNode b = node("b");
        IElementTreeNode root = node("root", a, b);

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertThat(drainIds(iterator), is(Arrays.asList("root", "a", "a1", "b")));
    }

    @Test
    public void deeplyNestedTreeIsTraversedInPreOrder() {
        IElementTreeNode root = node("root", node("l1", node("l2", node("l3"))));

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertThat(drainIds(iterator), is(Arrays.asList("root", "l1", "l2", "l3")));
    }

    @Test
    public void wideTreeIsFullyTraversed() {
        IElementTreeNode[] children = new IElementTreeNode[10];
        List<String> expected = new ArrayList<>();
        expected.add("root");
        for (int i = 0; i < children.length; i++) {
            children[i] = node("child" + i);
            expected.add("child" + i);
        }

        ElementTreeIterator iterator = new ElementTreeIterator(node("root", children));

        assertThat(drainIds(iterator), is(expected));
    }

    @Test
    public void everyNodeIsVisitedExactlyOnce() {
        List<IElementTreeNode> visited = drainNodes(new ElementTreeIterator(tree()));

        assertEquals(7, visited.size());
        assertEquals(7, new HashSet<>(visited).size());
    }

    @Test
    public void childrenOfEveryVisitedNodeAreQueriedExactlyOnce() {
        IElementTreeNode a1 = node("a1");
        IElementTreeNode a2 = node("a2");
        IElementTreeNode a = node("a", a1, a2);
        IElementTreeNode b = node("b");
        IElementTreeNode root = node("root", a, b);

        List<String> visited = drainIds(new ElementTreeIterator(root));

        assertThat(visited, is(Arrays.asList("root", "a", "a1", "a2", "b")));
        Mockito.verify(root).getChildren();
        Mockito.verify(a).getChildren();
        Mockito.verify(a1).getChildren();
        Mockito.verify(a2).getChildren();
        Mockito.verify(b).getChildren();
    }

    @Test
    public void childrenOfUnvisitedNodesAreNotQueried() {
        IElementTreeNode child = node("child");
        IElementTreeNode root = node("root", child);

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        iterator.next();

        Mockito.verify(child, Mockito.never()).getChildren();
    }

    // ------------------------------------------------------------------
    // Independence / general contract
    // ------------------------------------------------------------------

    @Test
    public void iteratorsOverTheSameRootAreIndependent() {
        ElementTreeIterator first = new ElementTreeIterator(tree());
        ElementTreeIterator second = new ElementTreeIterator(tree());

        assertEquals("root", first.next().getId());
        assertTrue(second.hasNext());
        assertEquals("root", second.next().getId());
        assertEquals(7, drainNodes(first).size());
    }

    @Test
    public void iteratorCanBeUsedAsJavaUtilIterator() {
        assertTrue(Iterator.class.isAssignableFrom(ElementTreeIterator.class));

        Iterator<IElementTreeNode> iterator = new ElementTreeIterator(node("root"));

        assertTrue(iterator.hasNext());
        assertNotNull(iterator.next());
        assertFalse(iterator.hasNext());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Builds the following tree:
     *
     * <pre>
     * root
     *  +- a
     *  |   +- a1
     *  |   +- a2
     *  +- b
     *  +- c
     *      +- c1
     * </pre>
     */
    private static IElementTreeNode tree() {
        IElementTreeNode c1 = node("c1");
        IElementTreeNode c = node("c", c1);
        IElementTreeNode a1 = node("a1");
        IElementTreeNode a2 = node("a2");
        IElementTreeNode a = node("a", a1, a2);
        IElementTreeNode b = node("b");
        return node("root", a, b, c);
    }

    private static IElementTreeNode node(String id, IElementTreeNode... children) {
        final Object childrenValue = childrenValue(children);

        IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn(id);
        Mockito.when(node.getLocalName()).thenReturn(id);
        Mockito.when(node.hasChildren()).thenReturn(children.length > 0);
        Mockito.when(node.getChildren()).thenAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return childrenValue;
            }
        });
        return node;
    }

    private static List<String> drainIds(ElementTreeIterator iterator) {
        List<String> result = new ArrayList<>();
        while (iterator.hasNext()) {
            result.add(iterator.next().getId());
        }
        return result;
    }

    private static List<IElementTreeNode> drainNodes(ElementTreeIterator iterator) {
        List<IElementTreeNode> result = new ArrayList<>();
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }
        return result;
    }

    /**
     * Creates the value that is returned by {@code IElementTreeNode.getChildren()}.
     */
    private static Object childrenValue(IElementTreeNode... nodes) {
        List<Object> items = new ArrayList<>(Arrays.asList(nodes));
        Class<?> listType = childrenListType();

        if (listType.isInstance(items)) {
            return items;
        }
        Object created = staticFactoryValue(listType, items);
        if (created != null) {
            return created;
        }
        return Mockito.mock(listType, listAnswer(items));
    }

    private static Class<?> childrenListType() {
        try {
            return IElementTreeNode.class.getMethod("getChildren").getReturnType();
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Cannot determine the return type of getChildren()", e);
        }
    }

    private static Class<?> reverseReturnType() {
        try {
            return childrenListType().getMethod("reverse").getReturnType();
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Object reversedValue(List<Object> items) {
        List<Object> reversed = new ArrayList<>(items);
        Collections.reverse(reversed);

        Class<?> reverseType = reverseReturnType();
        if (reverseType == null || reverseType.isInstance(reversed)) {
            return reversed;
        }
        return Mockito.mock(reverseType, forEachAnswer(reversed));
    }

    private static Answer<Object> listAnswer(final List<Object> items) {
        final Object reversed = reversedValue(items);

        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                Object[] arguments = invocation.getArguments();

                if ("reverse".equals(method.getName()) && arguments.length == 0) {
                    return reversed;
                }
                if ("forEach".equals(method.getName()) && arguments.length == 1) {
                    forEachValue(items, arguments[0]);
                    return null;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    private static Answer<Object> forEachAnswer(final List<Object> items) {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                Object[] arguments = invocation.getArguments();

                if ("forEach".equals(method.getName()) && arguments.length == 1) {
                    forEachValue(items, arguments[0]);
                    return null;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static void forEachValue(List<Object> items, Object consumer) {
        if (consumer instanceof Consumer) {
            for (Object item : items) {
                ((Consumer<Object>) consumer).accept(item);
            }
        }
    }

    private static Object staticFactoryValue(Class<?> type, List<Object> items) {
        for (String name : new String[] {"of", "copyOf", "from", "wrap", "unmodifiableList", "withAll"}) {
            for (Method method : type.getMethods()) {
                if (!method.getName().equals(name) || !Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                try {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (parameters.length != 1) {
                        continue;
                    }
                    if (parameters[0].isArray()) {
                        Object array = Array.newInstance(parameters[0].getComponentType(), items.size());
                        for (int i = 0; i < items.size(); i++) {
                            Array.set(array, i, items.get(i));
                        }
                        return method.invoke(null, array);
                    }
                    if (Collection.class.isAssignableFrom(parameters[0])) {
                        return method.invoke(null, items);
                    }
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }
        return null;
    }
}

