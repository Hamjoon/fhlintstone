/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeIterator}, which performs a depth-first pre-order
 * (NLR) traversal of an element tree.
 *
 * <p>The test lives in {@code de.fhlintstone.fhir.elements} because the iterator's
 * constructor is package private. No concrete {@link IElementTreeNode} implementation is
 * reachable from the given API surface, therefore the tree nodes are supplied as Mockito
 * stubs restricted to the two members the iterator actually consults: {@code getId()}
 * (to identify emitted nodes) and {@code getChildren()} (the traversal input).</p>
 */
public class ElementTreeIteratorTest {

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Creates a stub node exposing the given identifier and children.
     */
    private static IElementTreeNode node(String id, IElementTreeNode... children) {
        final IElementTreeNode stub = Mockito.mock(IElementTreeNode.class);
        Mockito.when(stub.getId()).thenReturn(id);
        Mockito.when(stub.getChildren()).thenReturn(ImmutableList.of(children));
        return stub;
    }

    /**
     * Drains the iterator, returning the identifiers of the visited nodes in visit order,
     * separated by commas. Uses only {@code hasNext()} / {@code next()}.
     */
    private static String drainIds(ElementTreeIterator iterator) {
        final StringBuilder visited = new StringBuilder();
        while (iterator.hasNext()) {
            if (visited.length() > 0) {
                visited.append(',');
            }
            visited.append(iterator.next().getId());
        }
        return visited.toString();
    }

    /* ------------------------------------------------------------------ */
    /* constructor                                                         */
    /* ------------------------------------------------------------------ */

    /**
     * The constructor seeds the traversal stack with the given root, so the very first
     * {@code hasNext()} must be {@code true} and the first {@code next()} must hand back
     * that exact root instance.
     */
    @Test
    public void constructorSeedsStackWithGivenRootNode() {
        final IElementTreeNode root = node("R", node("A"), node("B"));

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue("iterator must be primed with the root node", iterator.hasNext());
        assertSame("first element must be the root node", root, iterator.next());
        assertFalse("two remaining nodes must still be queued", iterator.hasNext());
    }

    /**
     * Error scenario: the backing {@code ArrayDeque} does not accept {@code null}
     * elements, so a {@code null} root is rejected during construction.
     */
    @Test
    public void constructorRejectsNullRootNode() {
        try {
            new ElementTreeIterator(null);
            fail("expected a NullPointerException for a null root node");
        } catch (final NullPointerException expected) {
            // expected: ArrayDeque does not permit null elements
        }
    }

    /* ------------------------------------------------------------------ */
    /* hasNext()                                                           */
    /* ------------------------------------------------------------------ */

    /**
     * {@code hasNext()} mirrors "the stack is not empty" for the whole life cycle of a
     * three node tree.
     */
    @Test
    public void hasNextReportsWhetherAnyNodeIsLeft() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("R", node("A"), node("B")));

        assertTrue("root is pending", iterator.hasNext());
        assertEquals("R", iterator.next().getId());

        assertTrue("first child is pending", iterator.hasNext());
        assertEquals("A", iterator.next().getId());

        assertTrue("second child is pending", iterator.hasNext());
        assertEquals("B", iterator.next().getId());

        assertFalse("nothing is pending anymore", iterator.hasNext());
    }

    /**
     * Boundary: {@code hasNext()} is a pure query - repeated calls neither consume nor
     * reorder anything.
     */
    @Test
    public void hasNextIsIdempotentAndDoesNotConsumeElements() {
        final IElementTreeNode root = node("R", node("A"));
        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());

        assertSame(root, iterator.next());

        assertFalse(iterator.hasNext());
        assertFalse(iterator.hasNext());
    }

    /* ------------------------------------------------------------------ */
    /* next()                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * Typical use case: nodes are emitted in depth-first pre-order (NLR) - a subtree is
     * completed before the following sibling is visited.
     */
    @Test
    public void nextVisitsNodesInDepthFirstPreOrder() {
        final IElementTreeNode a1 = node("A1");
        final IElementTreeNode a2 = node("A2");
        final IElementTreeNode a = node("A", a1, a2);
        final IElementTreeNode b1 = node("B1");
        final IElementTreeNode b = node("B", b1);
        final IElementTreeNode root = node("R", a, b);

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertEquals("R", iterator.next().getId());
        assertEquals("A", iterator.next().getId());
        assertEquals("A1", iterator.next().getId());
        assertEquals("A2", iterator.next().getId());
        assertEquals("B", iterator.next().getId());
        assertEquals("B1", iterator.next().getId());
        assertFalse(iterator.hasNext());
    }

    /**
     * Minimal case: a tree without children yields exactly the root instance.
     */
    @Test
    public void nextReturnsRootOfChildlessTree() {
        final IElementTreeNode root = node("R");

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
        assertSame(root, iterator.next());
        assertFalse(iterator.hasNext());
    }

    /**
     * Error scenario: once the traversal is exhausted, {@code next()} signals the end with
     * {@link NoSuchElementException}.
     */
    @Test
    public void nextThrowsNoSuchElementExceptionWhenExhausted() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("R"));

        assertNotNull(iterator.next());
        assertFalse(iterator.hasNext());

        try {
            iterator.next();
            fail("expected a NoSuchElementException once the tree is exhausted");
        } catch (final NoSuchElementException expected) {
            // expected
        }
    }

    /**
     * Error scenario repeated: failing calls stay idempotent and never corrupt the
     * iterator state.
     */
    @Test
    public void nextKeepsThrowingNoSuchElementExceptionOnRepeatedCalls() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("R"));
        iterator.next();

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                iterator.next();
                fail("expected a NoSuchElementException on call #" + attempt);
            } catch (final NoSuchElementException expected) {
                // expected
            }
        }

        assertFalse("the iterator must stay exhausted", iterator.hasNext());
    }

    /**
     * Completeness: every node of a wider tree is visited exactly once and siblings keep
     * their declaration order.
     */
    @Test
    public void everyNodeOfAWideTreeIsVisitedExactlyOnce() {
        final IElementTreeNode[] firstLevel = new IElementTreeNode[5];
        for (int i = 0; i < firstLevel.length; i++) {
            firstLevel[i] = node("C" + i, node("C" + i + "_0"), node("C" + i + "_1"));
        }
        final IElementTreeNode root = node("R", firstLevel);

        final String visited = drainIds(new ElementTreeIterator(root));

        assertEquals("R,C0,C0_0,C0_1,"
                + "C1,C1_0,C1_1,"
                + "C2,C2_0,C2_1,"
                + "C3,C3_0,C3_1,"
                + "C4,C4_0,C4_1", visited);
        assertEquals("exactly one visit per node", 16, visited.split(",").length);
    }

    /**
     * Boundary: a deeply nested chain is walked top-down (the traversal is driven by an
     * explicit stack, not by recursion).
     */
    @Test
    public void deeplyNestedChainIsTraversedTopDown() {
        final int depth = 50;

        IElementTreeNode current = node("N" + depth);
        for (int level = depth - 1; level >= 0; level--) {
            current = node("N" + level, current);
        }

        final StringBuilder expected = new StringBuilder();
        for (int level = 0; level <= depth; level++) {
            if (level > 0) {
                expected.append(',');
            }
            expected.append('N').append(level);
        }

        assertEquals(expected.toString(), drainIds(new ElementTreeIterator(current)));
    }

    /**
     * Each iterator owns its own stack: draining one iterator must not affect another
     * iterator created from the same root node.
     */
    @Test
    public void twoIteratorsOnTheSameRootAreIndependent() {
        final IElementTreeNode root = node("R", node("A"), node("B"));

        final ElementTreeIterator first = new ElementTreeIterator(root);
        final ElementTreeIterator second = new ElementTreeIterator(root);

        assertEquals("R,A,B", drainIds(first));
        assertTrue("the untouched iterator must still be primed", second.hasNext());
        assertEquals("R,A,B", drainIds(second));
    }

    /**
     * Contract: the iterator is read-only, so {@link java.util.Iterator#remove()} is not
     * supported and must not disturb the pending nodes.
     */
    @Test
    public void removeIsNotSupported() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("R", node("A")));

        assertEquals("R", iterator.next().getId());

        try {
            iterator.remove();
            fail("expected an UnsupportedOperationException from remove()");
        } catch (final UnsupportedOperationException expected) {
            // expected: the iterator is read-only
        }

        assertTrue("removal is not supported, so nothing may be dropped", iterator.hasNext());
        assertEquals("A", iterator.next().getId());
        assertFalse(iterator.hasNext());
    }
}
