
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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;

import java.util.Optional;

import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementTreeNode}.
 *
 * <p>The class under test is always built for real through the Lombok builder. Only the collaborator
 * interfaces that have no public implementation in the supplied API surface ({@link IElementTree} and
 * {@link IElementDefinitionAccessor}) are stubbed with Mockito.</p>
 *
 * <p>Note: {@code addChild(..)} and {@code addSlice(..)} are package private, therefore this test lives in
 * {@code de.fhlintstone.fhir.elements}.</p>
 */
public class ElementTreeNodeTest {

    private static final String ROOT_LOCAL_NAME = "Patient";
    private static final String CHILD_LOCAL_NAME = "Patient.name";
    private static final String MISSING_ELEMENT_ID_MESSAGE = "Element.id is missing";
    private static final String MISSING_SLICE_NAME_MESSAGE = "Nodes added as slice must have a slice name set";

    private IElementTree tree;
    private IElementDefinitionAccessor snapshotElement;
    private ElementTreeNode node;

    @Before
    public void setUp() {
        this.tree = mock(IElementTree.class);
        this.snapshotElement = elementDefinition(ROOT_LOCAL_NAME);
        this.node = nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.empty());
    }

    // ---------------------------------------------------------------------------------------------
    // fixtures
    // ---------------------------------------------------------------------------------------------

    private static IElementDefinitionAccessor elementDefinition(final String id) {
        final IElementDefinitionAccessor accessor = mock(IElementDefinitionAccessor.class);
        when(accessor.getId()).thenReturn(Optional.ofNullable(id));
        return accessor;
    }

    private ElementTreeNode nodeWith(final IElementDefinitionAccessor snapshot,
                                     final String localName,
                                     final Optional<String> sliceName) {
        return ElementTreeNode.builder()
                .withTree(this.tree)
                .withSnapshotElement(snapshot)
                .withLocalName(localName)
                .withBaseRelationship(ElementBaseRelationship.CHANGED)
                .withSliceName(sliceName)
                .build();
    }

    private ElementTreeNode child(final String localName) {
        return nodeWith(this.snapshotElement, localName, Optional.empty());
    }

    /** A child with its own snapshot element, hence structurally unique. */
    private ElementTreeNode identifiedChild(final String localName, final String id) {
        return nodeWith(elementDefinition(id), localName, Optional.empty());
    }

    private ElementTreeNode slice(final String sliceName) {
        return nodeWith(elementDefinition(CHILD_LOCAL_NAME + "." + sliceName), CHILD_LOCAL_NAME,
                Optional.of(sliceName));
    }

    // ---------------------------------------------------------------------------------------------
    // builder + simple getters
    // ---------------------------------------------------------------------------------------------

    @Test
    public void builderPopulatesAllDeclaredProperties() {
        final IElementDefinitionAccessor snapshot = elementDefinition(CHILD_LOCAL_NAME);
        final IElementDefinitionAccessor differential = elementDefinition(CHILD_LOCAL_NAME + ".given");
        final IElementDefinitionAccessor base = elementDefinition("Patient.name.family");
        final ElementTreeNode parent = identifiedChild(ROOT_LOCAL_NAME, ROOT_LOCAL_NAME);

        final ElementTreeNode sliced = ElementTreeNode.builder()
                .withTree(this.tree)
                .withSnapshotElement(snapshot)
                .withLocalName(CHILD_LOCAL_NAME)
                .withBaseRelationship(ElementBaseRelationship.NO_BASE)
                .withSliceName(Optional.of("official"))
                .withDifferentialElement(Optional.of(differential))
                .withBaseElement(Optional.of(base))
                .withParent(Optional.of(parent))
                .build();

        assertSame(this.tree, sliced.getTree());
        assertSame(snapshot, sliced.getSnapshotElement());
        assertThat(sliced.getLocalName(), is(CHILD_LOCAL_NAME));
        assertEquals(Optional.of("official"), sliced.getSliceName());
        assertEquals(Optional.of(differential), sliced.getDifferentialElement());
        assertEquals(Optional.of(base), sliced.getBaseElement());
        assertEquals(ElementBaseRelationship.NO_BASE, sliced.getBaseRelationship());
        assertEquals(Optional.of(parent), sliced.getParent());
    }

    @Test
    public void builderDefaultsLeaveOptionalPropertiesEmpty() {
        assertEquals(Optional.empty(), this.node.getSliceName());
        assertEquals(Optional.empty(), this.node.getDifferentialElement());
        assertEquals(Optional.empty(), this.node.getBaseElement());
        assertEquals(Optional.empty(), this.node.getParent());
        assertEquals(ElementBaseRelationship.CHANGED, this.node.getBaseRelationship());
        assertFalse(this.node.hasChildren());
        assertFalse(this.node.hasSlices());
        assertTrue(this.node.getChildren().isEmpty());
        assertTrue(this.node.getSlices().isEmpty());
    }

    // ---------------------------------------------------------------------------------------------
    // getId()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void getIdReturnsSnapshotElementIdAndMemoizesTheResult() {
        assertEquals(ROOT_LOCAL_NAME, this.node.getId());
        assertEquals(ROOT_LOCAL_NAME, this.node.getId());

        verify(this.snapshotElement, times(1)).getId();
    }

    @Test
    public void getIdMemoizesEvenIfTheSnapshotElementChanges() {
        final IElementDefinitionAccessor changing = elementDefinition("Patient.name.first");
        final ElementTreeNode target = nodeWith(changing, CHILD_LOCAL_NAME, Optional.empty());

        assertEquals("Patient.name.first", target.getId());
        when(changing.getId()).thenReturn(Optional.of("Patient.name.second"));

        assertEquals("Patient.name.first", target.getId());
        verify(changing, times(1)).getId();
    }

    @Test
    public void getIdThrowsIllegalStateExceptionWhenSnapshotElementHasNoId() {
        final IElementDefinitionAccessor anonymous = elementDefinition(null);
        final ElementTreeNode orphan = nodeWith(anonymous, CHILD_LOCAL_NAME, Optional.empty());

        try {
            orphan.getId();
            fail("Expected an IllegalStateException for a missing element id");
        } catch (final IllegalStateException e) {
            assertEquals(MISSING_ELEMENT_ID_MESSAGE, e.getMessage());
        }

        verify(anonymous, times(1)).getId();
    }

    // ---------------------------------------------------------------------------------------------
    // children
    // ---------------------------------------------------------------------------------------------

    @Test
    public void hasChildrenIsFalseAndGetChildrenIsEmptyUntilAChildIsAdded() {
        assertFalse(this.node.hasChildren());
        assertTrue(this.node.getChildren().isEmpty());
        assertEquals(0, this.node.getChildren().size());
    }

    @Test
    public void getChildrenReturnsAddedChildrenInInsertionOrder() {
        final ElementTreeNode given = child("Patient.name.given");
        final ElementTreeNode family = child("Patient.name.family");

        this.node.addChild(given);
        assertTrue(this.node.hasChildren());
        this.node.addChild(family);

        final ImmutableList<IElementTreeNode> children = this.node.getChildren();
        assertEquals(2, children.size());
        assertSame(given, children.get(0));
        assertSame(family, children.get(1));
    }

    @Test
    public void getChildrenReturnsAnImmutableSnapshotThatIsNotUpdatedInPlace() {
        final ImmutableList<IElementTreeNode> beforeAddition = this.node.getChildren();

        this.node.addChild(child(CHILD_LOCAL_NAME));
        final ImmutableList<IElementTreeNode> afterAddition = this.node.getChildren();

        assertNotSame(beforeAddition, afterAddition);
        assertEquals(0, beforeAddition.size());
        assertEquals(1, afterAddition.size());

        try {
            afterAddition.add(child("Patient.name.use"));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void getChildrenReturnsTheSameCachedInstanceWhileNothingChanges() {
        this.node.addChild(child(CHILD_LOCAL_NAME));

        assertSame(this.node.getChildren(), this.node.getChildren());
        assertEquals(1, this.node.getChildren().size());
    }

    @Test
    public void getChildReturnsTheChildMatchingTheGivenLocalName() {
        final ElementTreeNode given = child("Patient.name.given");
        this.node.addChild(given);

        final Optional<IElementTreeNode> result = this.node.getChild("Patient.name.given");
        assertTrue(result.isPresent());
        assertSame(given, result.get());

        assertEquals(Optional.empty(), this.node.getChild("Patient.name.family"));
    }

    @Test
    public void getChildSeesChildrenAddedAfterAMissHasBeenCached() {
        assertEquals(Optional.empty(), this.node.getChild(CHILD_LOCAL_NAME));

        final ElementTreeNode late = identifiedChild(CHILD_LOCAL_NAME, "Patient.name.late");
        this.node.addChild(late);

        final Optional<IElementTreeNode> result = this.node.getChild(CHILD_LOCAL_NAME);
        assertTrue(result.isPresent());
        assertSame(late, result.get());
    }

    @Test
    public void getChildReturnsTheFirstChildWhenLocalNamesCollide() {
        final ElementTreeNode first = identifiedChild(CHILD_LOCAL_NAME, "Patient.name.first");
        final ElementTreeNode second = identifiedChild(CHILD_LOCAL_NAME, "Patient.name.second");

        this.node.addChild(first);
        this.node.addChild(second);

        assertNotEquals(first, second);
        final Optional<IElementTreeNode> result = this.node.getChild(CHILD_LOCAL_NAME);
        assertTrue(result.isPresent());
        assertSame(first, result.get());
    }

    @Test
    public void addChildDoesNotCreateABackReferenceToTheParent() {
        final ElementTreeNode child = child(CHILD_LOCAL_NAME);

        this.node.addChild(child);

        assertEquals(Optional.empty(), child.getParent());
        assertEquals(1, this.node.getChildren().size());
        assertTrue(this.node.hasChildren());
    }

    @Test
    public void getChildRejectsANullLocalName() {
        try {
            this.node.getChild(null);
            fail("Expected a NullPointerException for a null localName");
        } catch (final NullPointerException e) {
            // expected: the backing Guava LoadingCache does not accept null keys
        }
    }

    // ---------------------------------------------------------------------------------------------
    // slices
    // ---------------------------------------------------------------------------------------------

    @Test
    public void hasSlicesIsFalseAndGetSlicesIsEmptyUntilASliceIsAdded() {
        assertFalse(this.node.hasSlices());
        assertTrue(this.node.getSlices().isEmpty());
        assertEquals(0, this.node.getSlices().size());
    }

    @Test
    public void getSlicesReturnsAddedSlicesInInsertionOrder() {
        final ElementTreeNode official = slice("official");
        final ElementTreeNode nickname = slice("nickname");

        this.node.addSlice(official);
        assertTrue(this.node.hasSlices());
        this.node.addSlice(nickname);

        final ImmutableList<IElementTreeNode> slices = this.node.getSlices();
        assertEquals(2, slices.size());
        assertSame(official, slices.get(0));
        assertSame(nickname, slices.get(1));
    }

    @Test
    public void getSlicesReturnsAnImmutableSnapshot() {
        this.node.addSlice(slice("official"));

        final ImmutableList<IElementTreeNode> slices = this.node.getSlices();
        assertEquals(1, slices.size());

        try {
            slices.set(0, this.node);
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void addSliceRejectsNodesWithoutASliceNameAndKeepsTheStateUntouched() {
        final ElementTreeNode unnamed = nodeWith(this.snapshotElement, CHILD_LOCAL_NAME, Optional.empty());

        try {
            this.node.addSlice(unnamed);
            fail("Expected an IllegalArgumentException for a slice without a slice name");
        } catch (final IllegalArgumentException e) {
            assertEquals(MISSING_SLICE_NAME_MESSAGE, e.getMessage());
        }

        assertFalse(this.node.hasSlices());
        assertTrue(this.node.getSlices().isEmpty());
        assertEquals(Optional.empty(), this.node.getSlice("official"));
    }

    @Test
    public void getSliceReturnsTheSliceMatchingTheGivenName() {
        final ElementTreeNode official = slice("official");
        this.node.addSlice(official);

        final Optional<IElementTreeNode> result = this.node.getSlice("official");
        assertTrue(result.isPresent());
        assertSame(official, result.get());

        assertEquals(Optional.empty(), this.node.getSlice("nickname"));
    }

    @Test
    public void getSliceSeesSlicesAddedAfterAMissHasBeenCached() {
        assertEquals(Optional.empty(), this.node.getSlice("nickname"));

        final ElementTreeNode nickname = slice("nickname");
        this.node.addSlice(nickname);

        final Optional<IElementTreeNode> result = this.node.getSlice("nickname");
        assertTrue(result.isPresent());
        assertSame(nickname, result.get());
    }

    @Test
    public void getSliceRejectsANullName() {
        try {
            this.node.getSlice(null);
            fail("Expected a NullPointerException for a null slice name");
        } catch (final NullPointerException e) {
            // expected: the backing Guava LoadingCache does not accept null keys
        }
    }

    @Test
    public void childrenAndSlicesAreTrackedIndependently() {
        final ElementTreeNode child = child(CHILD_LOCAL_NAME);
        final ElementTreeNode slice = slice("official");

        this.node.addChild(child);
        this.node.addSlice(slice);

        assertTrue(this.node.hasChildren());
        assertTrue(this.node.hasSlices());
        assertEquals(1, this.node.getChildren().size());
        assertEquals(1, this.node.getSlices().size());
        assertSame(child, this.node.getChildren().get(0));
        assertSame(slice, this.node.getSlices().get(0));

        assertFalse(this.node.getChild("official").isPresent());
        assertFalse(this.node.getSlice(CHILD_LOCAL_NAME).isPresent());
    }

    // ---------------------------------------------------------------------------------------------
    // value semantics + toString
    // ---------------------------------------------------------------------------------------------

    @Test
    public void equalsAndHashCodeUseStructuralStateOnly() {
        final ElementTreeNode equivalent = nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.empty());

        assertEquals(this.node, this.node);
        assertEquals(this.node, equivalent);
        assertEquals(this.node.hashCode(), equivalent.hashCode());

        assertFalse(this.node.equals(null));
        assertFalse(this.node.equals(new Object()));

        assertNotEquals(this.node, nodeWith(this.snapshotElement, "Patient.birthDate", Optional.empty()));
        assertNotEquals(this.node,
                nodeWith(elementDefinition("Other.id"), ROOT_LOCAL_NAME, Optional.empty()));
        assertNotEquals(this.node, nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.of("official")));
        assertNotEquals(this.node, ElementTreeNode.builder()
                .withTree(this.tree)
                .withSnapshotElement(this.snapshotElement)
                .withLocalName(ROOT_LOCAL_NAME)
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build());
    }

    @Test
    public void equalsIsSensitiveToMutableChildAndSliceCollections() {
        final ElementTreeNode untouched = nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.empty());

        final ElementTreeNode withChild = nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.empty());
        withChild.addChild(child(CHILD_LOCAL_NAME));
        assertNotEquals(withChild, untouched);
        assertNotEquals(untouched, withChild);

        final ElementTreeNode withSlice = nodeWith(this.snapshotElement, ROOT_LOCAL_NAME, Optional.empty());
        withSlice.addSlice(slice("official"));
        assertNotEquals(withSlice, untouched);
        assertNotEquals(untouched, withSlice);
    }

    @Test
    public void toStringReportsSnapshotElementLocalNameAndSliceName() {
        final ElementTreeNode sliced = slice("official");

        final String representation = sliced.toString();

        assertTrue(representation.startsWith("ElementTreeNode [snapshotElement="));
        assertTrue(representation.contains(", localName=" + CHILD_LOCAL_NAME));
        assertTrue(representation.contains(", sliceName=Optional[official]"));
        assertTrue(representation.endsWith("]"));
    }
}

