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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeNode}.
 */
public class ElementTreeNodeTest {

    private static IElementDefinitionAccessor mockElement(final String id) {
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.ofNullable(id));
        return element;
    }

    private static ElementTreeNode.ElementTreeNodeBuilder builder() {
        return ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withBaseRelationship(ElementBaseRelationship.NO_BASE);
    }

    private static ElementTreeNode node(final String id, final String localName) {
        return builder()
                .withSnapshotElement(mockElement(id))
                .withLocalName(localName)
                .build();
    }

    // ------------------------------------------------------------------
    // Getters / builder defaults
    // ------------------------------------------------------------------

    @Test
    public void testGettersReturnValuesGivenToBuilder() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockElement("Patient.name");
        final IElementDefinitionAccessor differential = mockElement("Patient.name.differential");
        final IElementDefinitionAccessor base = mockElement("Patient.name.base");
        final ElementTreeNode parent = node("Patient", "Patient");
        final IElementDefinitionAccessor sliceSource = mockElement("slice.source");

        final ElementTreeNode cut = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("official"))
                .withDifferentialElement(Optional.of(differential))
                .withBaseElement(Optional.of(base))
                .withBaseRelationship(ElementBaseRelationship.CHANGED)
                .withParent(Optional.of(parent))
                .build();

        assertSame(tree, cut.getTree());
        assertSame(snapshot, cut.getSnapshotElement());
        assertEquals("name", cut.getLocalName());
        assertThat(cut.getSliceName(), is(Optional.of("official")));
        assertThat(cut.getDifferentialElement(), is(Optional.of(differential)));
        assertThat(cut.getBaseElement(), is(Optional.of(base)));
        assertEquals(ElementBaseRelationship.CHANGED, cut.getBaseRelationship());
        assertThat(cut.getParent(), is(Optional.of(parent)));
        assertSame(sliceSource, sliceSource);
    }

    @Test
    public void testOptionalPropertiesDefaultToEmpty() {
        final ElementTreeNode cut = node("Patient.birthDate", "birthDate");

        assertThat(cut.getSliceName(), is(Optional.empty()));
        assertThat(cut.getDifferentialElement(), is(Optional.empty()));
        assertThat(cut.getBaseElement(), is(Optional.empty()));
        assertThat(cut.getParent(), is(Optional.empty()));
        assertFalse(cut.getParent().isPresent());
    }

    // ------------------------------------------------------------------
    // getId
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdOfSnapshotElement() {
        final IElementDefinitionAccessor snapshot = mockElement("Patient.identifier.system");
        final ElementTreeNode cut = builder()
                .withSnapshotElement(snapshot)
                .withLocalName("identifier")
                .build();

        assertEquals("Patient.identifier.system", cut.getId());
        Mockito.verify(snapshot).getId();
    }

    @Test
    public void testGetIdIsMemoized() {
        final IElementDefinitionAccessor snapshot = mockElement("Patient.gender");
        final ElementTreeNode cut = builder()
                .withSnapshotElement(snapshot)
                .withLocalName("gender")
                .build();

        final String first = cut.getId();
        final String second = cut.getId();
        final String third = cut.getId();

        assertEquals("Patient.gender", first);
        assertEquals(first, second);
        assertEquals(second, third);
        Mockito.verify(snapshot, Mockito.times(1)).getId();
    }

    @Test
    public void testGetIdThrowsIllegalStateIfSnapshotIdIsMissing() {
        final IElementDefinitionAccessor snapshot = mockElement(null);
        final ElementTreeNode cut = builder()
                .withSnapshotElement(snapshot)
                .withLocalName("missing")
                .build();

        try {
            cut.getId();
            fail("Expected IllegalStateException");
        } catch (final IllegalStateException e) {
            assertEquals("Element.id is missing", e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Children
    // ------------------------------------------------------------------

    @Test
    public void testNewNodeHasNoChildren() {
        final ElementTreeNode cut = node("Patient", "Patient");

        assertFalse(cut.hasChildren());
        assertThat(cut.getChildren(), is(empty()));
        assertThat(cut.getChildren(), is(notNullValue()));
    }

    @Test
    public void testAddChildMakesHasChildrenTrue() {
        final ElementTreeNode cut = node("Patient", "Patient");
        final ElementTreeNode child = node("Patient.name", "name");

        cut.addChild(child);

        assertTrue(cut.hasChildren());
        assertThat(cut.getChildren(), contains(child));
        assertThat(cut.getChildren().get(0), is(child));
    }

    @Test
    public void testGetChildrenReflectsNodesAddedAfterFirstAccess() {
        final ElementTreeNode cut = node("Patient", "Patient");
        final ElementTreeNode first = node("Patient.name", "name");

        assertThat(cut.getChildren(), is(empty()));

        cut.addChild(first);
        assertThat(cut.getChildren(), contains(first));

        final ElementTreeNode second = node("Patient.birthDate", "birthDate");
        cut.addChild(second);

        assertThat(cut.getChildren(), contains(first, second));
        assertThat(cut.getChildren(), contains(first, second));
    }

    @Test
    public void testGetChildrenReturnsImmutableList() {
        final ElementTreeNode cut = node("Patient", "Patient");
        cut.addChild(node("Patient.name", "name"));

        final ImmutableList<IElementTreeNode> children = cut.getChildren();
        try {
            children.add(node("Patient.other", "other"));
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        assertThat(children, hasSizeOf(1));
    }

    @Test
    public void testGetChildByLocalName() {
        final ElementTreeNode cut = node("Patient", "Patient");
        final ElementTreeNode name = node("Patient.name", "name");
        final ElementTreeNode gender = node("Patient.gender", "gender");
        cut.addChild(name);
        cut.addChild(gender);

        assertThat(cut.getChild("name"), is(Optional.of(name)));
        assertThat(cut.getChild("gender"), is(Optional.of(gender)));
    }

    @Test
    public void testGetChildReturnsFirstMatchForDuplicateLocalNames() {
        final ElementTreeNode cut = node("Patient", "Patient");
        final ElementTreeNode first = node("Patient.name.first", "name");
        final ElementTreeNode second = node("Patient.name.second", "name");
        cut.addChild(first);
        cut.addChild(second);

        assertThat(cut.getChild("name"), is(Optional.of(first)));
    }

    @Test
    public void testGetChildForUnknownLocalNameIsEmpty() {
        final ElementTreeNode cut = node("Patient", "Patient");
        cut.addChild(node("Patient.name", "name"));

        assertThat(cut.getChild("unknown"), is(Optional.empty()));
        assertThat(cut.getChild(""), is(Optional.empty()));
    }

    @Test
    public void testGetChildCacheIsInvalidatedWhenChildIsAdded() {
        final ElementTreeNode cut = node("Patient", "Patient");

        assertThat(cut.getChild("name"), is(Optional.empty()));

        final ElementTreeNode name = node("Patient.name", "name");
        cut.addChild(name);

        assertThat(cut.getChild("name"), is(Optional.of(name)));
    }

    @Test
    public void testGetChildDoesNotLookAtSlices() {
        final ElementTreeNode cut = node("Patient", "Patient");
        final ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(cut.getTree())
                .withSnapshotElement(mockElement("Patient.name.sliced"))
                .withLocalName("name")
                .withSliceName(Optional.of("official"))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();
        cut.addSlice(slice);

        assertThat(cut.getChild("name"), is(Optional.empty()));
        assertThat(cut.getSlices(), contains(slice));
    }

    // ------------------------------------------------------------------
    // Slices
    // ------------------------------------------------------------------

    @Test
    public void testNewNodeHasNoSlices() {
        final ElementTreeNode cut = node("Patient", "Patient");

        assertFalse(cut.hasSlices());
        assertThat(cut.getSlices(), is(empty()));
    }

    @Test
    public void testAddSliceMakesHasSlicesTrue() {
        final ElementTreeNode cut = node("Patient.name", "name");
        final ElementTreeNode slice = ElementTreeNode.builder()
                .withTree(cut.getTree())
                .withSnapshotElement(mockElement("Patient.name.official"))
                .withLocalName("name")
                .withSliceName(Optional.of("official"))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();

        cut.addSlice(slice);

        assertTrue(cut.hasSlices());
        assertThat(cut.getSlices(), contains(slice));
    }

    @Test
    public void testGetSlicesReflectsNodesAddedAfterFirstAccess() {
        final ElementTreeNode cut = node("Patient.name", "name");
        final ElementTreeNode official = slice(cut, "official");

        assertThat(cut.getSlices(), is(empty()));

        cut.addSlice(official);
        assertThat(cut.getSlices(), contains(official));

        final ElementTreeNode temporary = slice(cut, "temporary");
        cut.addSlice(temporary);

        assertThat(cut.getSlices(), contains(official, temporary));
    }

    @Test
    public void testGetSlicesReturnsImmutableList() {
        final ElementTreeNode cut = node("Patient.name", "name");
        cut.addSlice(slice(cut, "official"));

        final ImmutableList<IElementTreeNode> slices = cut.getSlices();
        try {
            slices.add(slice(cut, "other"));
            fail("Expected UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        assertThat(slices, hasSizeOf(1));
    }

    @Test
    public void testGetSliceByName() {
        final ElementTreeNode cut = node("Patient.name", "name");
        final ElementTreeNode official = slice(cut, "official");
        final ElementTreeNode temporary = slice(cut, "temporary");
        cut.addSlice(official);
        cut.addSlice(temporary);

        assertThat(cut.getSlice("official"), is(Optional.of(official)));
        assertThat(cut.getSlice("temporary"), is(Optional.of(temporary)));
    }

    @Test
    public void testGetSliceForUnknownNameIsEmpty() {
        final ElementTreeNode cut = node("Patient.name", "name");
        cut.addSlice(slice(cut, "official"));

        assertThat(cut.getSlice("unknown"), is(Optional.empty()));
        assertThat(cut.getSlice(""), is(Optional.empty()));
    }

    @Test
    public void testGetSliceCacheIsInvalidatedWhenSliceIsAdded() {
        final ElementTreeNode cut = node("Patient.name", "name");

        assertThat(cut.getSlice("official"), is(Optional.empty()));

        final ElementTreeNode official = slice(cut, "official");
        cut.addSlice(official);

        assertThat(cut.getSlice("official"), is(Optional.of(official)));
    }

    @Test
    public void testAddSliceWithoutSliceNameThrowsIllegalArgument() {
        final ElementTreeNode cut = node("Patient.name", "name");
        final ElementTreeNode sliceWithoutName = ElementTreeNode.builder()
                .withTree(cut.getTree())
                .withSnapshotElement(mockElement("Patient.name.anonymous"))
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();

        try {
            cut.addSlice(sliceWithoutName);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("Nodes added as slice must have a slice name set", e.getMessage());
        }

        assertFalse(cut.hasSlices());
        assertThat(cut.getSlices(), is(empty()));
    }

    // ------------------------------------------------------------------
    // toString
    // ------------------------------------------------------------------

    @Test
    public void testToStringContainsSnapshotElementLocalNameAndSliceName() {
        final IElementDefinitionAccessor snapshot = mockElement("Patient.name");
        final ElementTreeNode cut = ElementTreeNode.builder()
                .withTree(Mockito.mock(IElementTree.class))
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("official"))
                .withBaseRelationship(ElementBaseRelationship.CHANGED)
                .build();

        final String representation = cut.toString();

        assertNotNull(representation);
        assertTrue(representation.startsWith("ElementTreeNode [snapshotElement="));
        assertTrue(representation.contains(", localName=name"));
        assertTrue(representation.contains(", sliceName=" + Optional.of("official")));
        assertTrue(representation.endsWith("]"));
    }

    @Test
    public void testToStringUsesEmptyOptionalForMissingSliceName() {
        final ElementTreeNode cut = node("Patient", "Patient");

        assertEquals("ElementTreeNode [snapshotElement=" + cut.getSnapshotElement()
                + ", localName=Patient, sliceName=" + Optional.empty() + "]", cut.toString());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualNodesWithIdenticalPropertyValues() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockElement("Patient.name");

        final ElementTreeNode left = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        final ElementTreeNode right = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
        assertEquals(left, left);
        assertNotEquals(left, null);
        assertNotEquals(left, new Object());
    }

    @Test
    public void testNodesWithDifferentLocalNameAreNotEqual() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockElement("Patient.name");

        final ElementTreeNode left = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        final ElementTreeNode right = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("birthDate")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void testNodesWithDifferentSnapshotElementAreNotEqual() {
        final IElementTree tree = Mockito.mock(IElementTree.class);

        final ElementTreeNode left = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(mockElement("Patient.name"))
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        final ElementTreeNode right = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(mockElement("Patient.name"))
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        assertNotEquals(left, right);
    }

    @Test
    public void testNodesWithDifferentSliceNameAreNotEqual() {
        final IElementTree tree = Mockito.mock(IElementTree.class);
        final IElementDefinitionAccessor snapshot = mockElement("Patient.name");

        final ElementTreeNode left = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withSliceName(Optional.of("official"))
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();
        final ElementTreeNode right = ElementTreeNode.builder()
                .withTree(tree)
                .withSnapshotElement(snapshot)
                .withLocalName("name")
                .withBaseRelationship(ElementBaseRelationship.UNCHANGED)
                .build();

        assertNotEquals(left, right);
        assertEquals(left, left);
    }

    private static ElementTreeNode slice(final ElementTreeNode parent, final String sliceName) {
        return ElementTreeNode.builder()
                .withTree(parent.getTree())
                .withSnapshotElement(mockElement("Patient.name." + sliceName))
                .withLocalName("name")
                .withSliceName(Optional.of(sliceName))
                .withBaseRelationship(ElementBaseRelationship.ADDED)
                .build();
    }

    private static org.hamcrest.Matcher<ImmutableList<IElementTreeNode>> hasSizeOf(final int size) {
        return org.hamcrest.Matchers.hasSize(size);
    }
}
