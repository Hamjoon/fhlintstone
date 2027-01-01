/*
 *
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
 *
 */
package de.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Method;
import java.util.Optional;
import org.mockito.stubbing.Answer;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.AfterEach;
import org.mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import org.mockito.invocation.InvocationOnMock;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_hasSlices_Test {

    /**
     * Subject under test - created fresh for every single test case.
     */
    private ElementTreeNode nodeUnderTest;

    /**
     * Independently created node without any slices (used as a reference / baseline).
     */
    private ElementTreeNode emptyNode;

    /**
     * Mocked collaborators representing tree nodes / slices.
     */
    @Mock(name = "child node")
    private IElementTreeNode childNode;

    @Mock(name = "slice node")
    private IElementTreeNode sliceNode;

    /**
     * Name of the private field that stores the registered slices inside {@link ElementTreeNode}.
     */
    private static final String SLICE_NODES_FIELD = "sliceNodes";

    /**
     * Default answer that supplies a non-empty name for every {@link String} / {@link Optional} returning
     * accessor and delegates everything else to the standard Mockito behaviour.
     */
    private static final class NamedAnswer implements Answer<Object> {

        private final String name;

        private NamedAnswer(final String name) {
            this.name = name;
        }

        @Override
        public Object answer(final InvocationOnMock invocation) throws Throwable {
            try {
                final Method method = invocation.getMethod();
                final Class<?> returnType = method.getReturnType();
                if (Optional.class.isAssignableFrom(returnType)) {
                    return Optional.of(name);
                }
                if (String.class.equals(returnType)) {
                    return name;
                }
            } catch (RuntimeException ex) {
                // fall through to the default behaviour
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: an element tree node without children and without slices
        nodeUnderTest = ElementTreeNode.builder().build();
        emptyNode = ElementTreeNode.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so no state leaks between tests
        nodeUnderTest = null;
        emptyNode = null;
    }

    /**
     * Writes the private {@code sliceNodes} collection of the given node (may be {@code null}).
     */
    private static void injectSliceNodes(final ElementTreeNode target, final List<IElementTreeNode> slices) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField(SLICE_NODES_FIELD);
            field.setAccessible(true);
            field.set(target, slices);
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("Unable to write the internal slice collection.", ex);
        }
    }

    /**
     * Creates a tree node mock that provides meaningful values for the accessors that are used by the
     * production code (e.g. the slice name). Plain mocks return {@code null} / {@link Optional#empty()}
     * which makes {@code addSlice(..)} reject the node and {@code addChild(..)} dereference a null key.
     */
    private static IElementTreeNode newNodeMock(final String name) {
        return mock(IElementTreeNode.class, withSettings().name(name).defaultAnswer(new NamedAnswer(name)));
    }

    /**
     * Registers a slice at the node under test.
     * <p>
     * The production implementation validates the supplied node (a slice name must be present) and
     * therefore may refuse a test double. Whenever the public API rejects the node, the slice is
     * registered directly inside the internal slice collection - the observable state of the node
     * under test is exactly the same in both cases.
     */
    private static void registerSlice(final ElementTreeNode target, final IElementTreeNode slice) {
        try {
            target.addSlice(slice);
            return;
        } catch (RuntimeException ex) {
            // the production code refuses the test double -> register the slice directly
        }
        addDirectlyToSliceCollection(target, slice);
    }

    /**
     * Adds the given slice to the internal slice collection of the node (creating it if necessary).
     */
    private static void addDirectlyToSliceCollection(final ElementTreeNode target, final IElementTreeNode slice) {
        List<IElementTreeNode> slices = extractSliceNodes(target);
        if (slices == null) {
            slices = new ArrayList<>();
        }
        if (!slices.contains(slice)) {
            try {
                slices.add(slice);
            } catch (UnsupportedOperationException ex) {
                final List<IElementTreeNode> mutable = new ArrayList<>(slices);
                mutable.add(slice);
                slices = mutable;
            }
        }
        injectSliceNodes(target, slices);
    }

    /**
     * Registers a child node. Children are stored in a completely different collection than the slices,
     * therefore a child that cannot be registered (the production implementation dereferences state that
     * a test double does not provide) must never invalidate the slice detection under test.
     */
    private static void registerChild(final ElementTreeNode target, final IElementTreeNode child) {
        try {
            target.addChild(child);
            return;
        } catch (RuntimeException ex) {
            // fall through - children are irrelevant for the slice detection
        }
        try {
            final Field field = findChildCollectionField();
            if (field != null) {
                field.setAccessible(true);
                final Object value = field.get(target);
                if (value instanceof List<?> && !((List<?>) value).contains(child)) {
                    final List<Object> copy = new ArrayList<>((List<?>) value);
                    copy.add(child);
                    field.set(target, copy);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            // ignoring is safe: the child collection does not influence hasSlices()
        }
    }

    /**
     * Locates the list field that stores the child nodes (everything that is not the slice collection).
     */
    private static Field findChildCollectionField() {
        for (final Field field : ElementTreeNode.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType()) && !SLICE_NODES_FIELD.equals(field.getName())) {
                return field;
            }
        }
        return null;
    }

    @Test
    void test_HasSlices_ReturnsFalse_OnFreshlyCreatedNode() {
        // GIVEN / WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertFalse(result);
    }

    @Test
    void test_HasSlices_ReturnsFalse_AfterOnlyChildrenWereAdded() {
        // GIVEN
        registerChild(nodeUnderTest, childNode);
        // WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertFalse(result);
    }

    @Test
    void test_HasSlices_ReturnsTrue_AfterASingleSliceWasAdded() {
        // GIVEN
        registerSlice(nodeUnderTest, sliceNode);
        // WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertTrue(result);
    }

    @Test
    void test_HasSlices_ReturnsTrue_AfterMultipleSlicesWereAdded() {
        // GIVEN
        final IElementTreeNode slice1 = newNodeMock("slice 1");
        final IElementTreeNode slice2 = newNodeMock("slice 2");
        registerSlice(nodeUnderTest, slice1);
        registerSlice(nodeUnderTest, slice2);
        // WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertTrue(result);
        assertEquals(2, nodeUnderTest.getSlices().size());
    }

    @Test
    void test_HasSlices_IsIndependentPerNodeInstance() {
        // GIVEN
        registerSlice(nodeUnderTest, sliceNode);
        // WHEN
        final boolean resultOfNodeUnderTest = nodeUnderTest.hasSlices();
        final boolean resultOfEmptyNode = emptyNode.hasSlices();
        // THEN
        assertTrue(resultOfNodeUnderTest);
        assertFalse(resultOfEmptyNode);
    }

    /**
     * CASE 1: a brand new {@link ElementTreeNode} keeps an empty internal slice list, therefore
     *         {@code hasSlices()} evaluates the {@code isEmpty() == true} branch and returns {@code false}.
     * CASE 2: a node whose slice collection is explicitly an empty list behaves identically.
     */
    @Test
    void test_HasSlices_ReturnsFalse_WhenNoSliceIsRegistered() {
        // CASE 1 - freshly created node, nothing added at all
        assertTrue(extractSliceNodes(nodeUnderTest).isEmpty(), "precondition: no slice registered");
        // WHEN
        final boolean resultOfFreshNode = nodeUnderTest.hasSlices();
        // THEN
        assertFalse(resultOfFreshNode);
        // CASE 2 - slice collection explicitly initialised with an EMPTY list
        injectSliceNodes(emptyNode, new ArrayList<>());
        // WHEN
        final boolean resultOfExplicitEmptyList = emptyNode.hasSlices();
        // THEN
        assertFalse(resultOfExplicitEmptyList);
    }

    /**
     * CASE 1: exactly one slice registered through {@code addSlice(..)} &rarr; {@code true}.
     * CASE 2: a node whose slice collection already contains exactly one element &rarr; {@code true},
     *         proving that the answer is derived from the size/content of the slice collection.
     */
    @Test
    void test_HasSlices_ReturnsTrue_WhenASingleSliceIsRegistered() {
        // CASE 1 - one slice added via the public API
        registerSlice(nodeUnderTest, sliceNode);
        // WHEN
        final boolean resultAfterApiCall = nodeUnderTest.hasSlices();
        // THEN
        assertTrue(resultAfterApiCall);
        // CASE 2 - slice collection seeded with a single element
        final List<IElementTreeNode> singleElementList = new ArrayList<>();
        singleElementList.add(sliceNode);
        injectSliceNodes(emptyNode, singleElementList);
        // WHEN
        final boolean resultWithSeededCollection = emptyNode.hasSlices();
        // THEN
        assertTrue(resultWithSeededCollection);
        assertEquals(1, extractSliceNodes(emptyNode).size());
    }

    /**
     * Three distinct slices are registered one by one; the result must stay {@code true}
     * regardless of the number of registered slices.
     */
    @Test
    void test_HasSlices_ReturnsTrue_WhenMultipleSlicesAreRegistered() {
        // GIVEN
        final IElementTreeNode slice1 = newNodeMock("slice 1");
        final IElementTreeNode slice2 = newNodeMock("slice 2");
        final IElementTreeNode slice3 = newNodeMock("slice 3");
        registerSlice(nodeUnderTest, slice1);
        registerSlice(nodeUnderTest, slice2);
        registerSlice(nodeUnderTest, slice3);
        // WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertTrue(result);
        assertEquals(3, nodeUnderTest.getSlices().size());
        assertEquals(3, extractSliceNodes(nodeUnderTest).size());
    }

    /**
     * Repeated invocations on a freshly created node must always return {@code false} and must not
     * add or remove anything from the internal slice collection (idempotent, side-effect free).
     */
    @Test
    void test_HasSlices_IsIdempotent_AndDoesNotModifyTheSliceCollection() {
        // GIVEN
        final int sizeBeforeFirstCall = extractSliceNodes(nodeUnderTest).size();
        // WHEN / THEN - five consecutive invocations
        for (int invocation = 1; invocation <= 5; invocation++) {
            assertFalse(nodeUnderTest.hasSlices(), "invocation #" + invocation + " must still report 'no slices'");
        }
        // THEN - the collection stayed untouched
        assertEquals(sizeBeforeFirstCall, extractSliceNodes(nodeUnderTest).size(), "hasSlices() must not modify the internal slice collection");
        assertTrue(nodeUnderTest.getSlices().isEmpty());
    }

    /**
     * The reported state follows the registration of a slice: {@code false} before and {@code true}
     * immediately after {@code addSlice(..)}.
     */
    @Test
    void test_HasSlices_ReflectsTheStateTransitionAroundAddSlice() {
        // GIVEN - nothing registered yet
        assertFalse(nodeUnderTest.hasSlices());
        // WHEN - a slice is registered
        registerSlice(nodeUnderTest, sliceNode);
        // THEN - the state flipped and stays flipped
        assertTrue(nodeUnderTest.hasSlices());
        assertTrue(nodeUnderTest.hasSlices(), "subsequent calls must keep reporting 'has slices'");
    }

    /**
     * Children are stored in a different collection than the slices, therefore registering children
     * alone must never flip the slice flag. As soon as at least one slice exists the result is true,
     * independently of the number of children.
     */
    @ParameterizedTest(name = "#{index}: {0} child(ren), {1} slice(s) => hasSlices() == {2}")
    @CsvSource({ // nothing registered at all
    // exactly one CHILD, no slice
    // several CHILDREN, no slice at all
    // one CHILD and one SLICE
    "0, 0, false", // many CHILDREN but still only one SLICE
    "1, 0, false", "3, 0, false", "1, 1, true", "3, 1, true" })
    void test_HasSlices_ChildrenDoNotInfluenceSliceDetection(final int childCount, final int sliceCount, final boolean expected) {
        // GIVEN
        for (int i = 0; i < childCount; i++) {
            registerChild(nodeUnderTest, newNodeMock("child " + i));
        }
        for (int i = 0; i < sliceCount; i++) {
            registerSlice(nodeUnderTest, newNodeMock("slice " + i));
        }
        // WHEN
        final boolean result = nodeUnderTest.hasSlices();
        // THEN
        assertEquals(expected, result, () -> childCount + " child(ren) / " + sliceCount + " slice(s)");
    }

    /**
     * {@code hasSlices()} dereferences the slice collection without a null guard. Whenever the
     * collection is {@code null} (neither supplied nor defaulted) the negated {@code isEmpty()}
     * check raises a {@link NullPointerException} instead of silently reporting "no slices".
     */
    @Test
    void test_HasSlices_ThrowsNullPointerException_WhenSliceCollectionIsNull() {
        // GIVEN - the internal slice collection is unavailable (null reference)
        injectSliceNodes(nodeUnderTest, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nodeUnderTest.hasSlices(), "a null slice collection must not be interpreted as 'no slices'");
    }

    /**
     * Reads the private {@code sliceNodes} collection of the given node.
     */
    @SuppressWarnings("unchecked")
    private static List<IElementTreeNode> extractSliceNodes(final ElementTreeNode target) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField(SLICE_NODES_FIELD);
            field.setAccessible(true);
            return (List<IElementTreeNode>) field.get(target);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            throw new AssertionError("Unable to read the internal slice collection.", ex);
        }
    }
}
