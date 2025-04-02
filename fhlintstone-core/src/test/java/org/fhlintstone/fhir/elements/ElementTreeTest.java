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
package org.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class ElementTreeTest {

    @Mock
    IStructureDefinitionAccessor accessor;

    MockitoSession mockito;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementTree.class)
                .withIgnoredFields("logger", "indexByElementSupplier", "indexByIdSupplier")
                .suppress(Warning.NONFINAL_FIELDS) // because the rootNode field needs to be set once on tree creation
                .verify();
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ForRootNode() {
        final var root = mockNode("root");
        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(root.node, tree.getNode(root.element));
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ForChildren() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node.getChildren()).thenReturn(ImmutableList.of(child1.node, child2.node, child3.node));
        when(child2.node.getChildren()).thenReturn(ImmutableList.of(child21.node, child22.node));

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(child1.node, tree.getNode(child1.element));
        assertEquals(child2.node, tree.getNode(child2.element));
        assertEquals(child21.node, tree.getNode(child21.element));
        assertEquals(child22.node, tree.getNode(child22.element));
        assertEquals(child3.node, tree.getNode(child3.element));
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_ForSlices() {
        final var root = mockNode("root");
        final var slice1 = mockNode("root.slice1");
        final var slice2 = mockNode("root.slice2");
        final var slice21 = mockNode("root.slice2.slice21");
        final var slice22 = mockNode("root.slice2.slice22");
        final var slice3 = mockNode("root.slice3");
        when(root.node.getSlices()).thenReturn(ImmutableList.of(slice1.node, slice2.node, slice3.node));
        when(slice2.node.getSlices()).thenReturn(ImmutableList.of(slice21.node, slice22.node));

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(slice1.node, tree.getNode(slice1.element));
        assertEquals(slice2.node, tree.getNode(slice2.element));
        assertEquals(slice21.node, tree.getNode(slice21.element));
        assertEquals(slice22.node, tree.getNode(slice22.element));
        assertEquals(slice3.node, tree.getNode(slice3.element));
    }

    @Test
    void test_GetNode_IElementDefinitionAccessor_MustThrowException_ForForeignNode() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child3 = mockNode("root.child3");
        when(root.node.getChildren()).thenReturn(ImmutableList.of(child1.node, child2.node, child3.node));

        final var foreign = mockNode("something.else");

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertThrows(IllegalArgumentException.class, () -> tree.getNode(foreign.element));
    }

    @Test
    void test_GetNode_String_ForRootNode() {
        final var root = mockNode("root");
        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(root.node, tree.getNode("root").orElseThrow());
    }

    @Test
    void test_GetNode_String_ForChildren() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node.getChildren()).thenReturn(ImmutableList.of(child1.node, child2.node, child3.node));
        when(child2.node.getChildren()).thenReturn(ImmutableList.of(child21.node, child22.node));

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(child1.node, tree.getNode("root.child1").orElseThrow());
        assertEquals(child2.node, tree.getNode("root.child2").orElseThrow());
        assertEquals(child21.node, tree.getNode("root.child2.child21").orElseThrow());
        assertEquals(child22.node, tree.getNode("root.child2.child22").orElseThrow());
        assertEquals(child3.node, tree.getNode("root.child3").orElseThrow());
    }

    @Test
    void test_GetNode_String_ForSlices() {
        final var root = mockNode("root");
        final var slice1 = mockNode("root.slice1");
        final var slice2 = mockNode("root.slice2");
        final var slice21 = mockNode("root.slice2.slice21");
        final var slice22 = mockNode("root.slice2.slice22");
        final var slice3 = mockNode("root.slice3");
        when(root.node.getSlices()).thenReturn(ImmutableList.of(slice1.node, slice2.node, slice3.node));
        when(slice2.node.getSlices()).thenReturn(ImmutableList.of(slice21.node, slice22.node));

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertEquals(slice1.node, tree.getNode("root.slice1").orElseThrow());
        assertEquals(slice2.node, tree.getNode("root.slice2").orElseThrow());
        assertEquals(slice21.node, tree.getNode("root.slice2.slice21").orElseThrow());
        assertEquals(slice22.node, tree.getNode("root.slice2.slice22").orElseThrow());
        assertEquals(slice3.node, tree.getNode("root.slice3").orElseThrow());
    }

    @Test
    void test_GetNode_String_MustThrowException_ForForeignNode() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child3 = mockNode("root.child3");
        when(root.node.getChildren()).thenReturn(ImmutableList.of(child1.node, child2.node, child3.node));

        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertFalse(tree.getNode("something.else").isPresent());
    }

    private record ElementNodePair(IElementDefinitionAccessor element, IElementTreeNode node) {}

    private ElementNodePair mockNode(final String id) {
        final var element = mock(IElementDefinitionAccessor.class, "element " + id);
        when(element.getId()).thenReturn(Optional.of(id));
        final var node = mock(IElementTreeNode.class, "node " + id);
        when(node.getId()).thenReturn(id);
        when(node.getSnapshotElement()).thenReturn(element);
        when(node.getChildren()).thenReturn(ImmutableList.of());
        when(node.getSlices()).thenReturn(ImmutableList.of());
        return new ElementNodePair(element, node);
    }
}
