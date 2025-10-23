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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.ArrayList;
import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class ElementTreeTest {

    @Mock
    IStructureDefinitionAccessor accessor;

    MockitoSession mockito;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
    }

    @AfterEach
    void tearDown() {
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
        assertThat(tree.getNode(root.element)).isEqualTo(root.node);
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
        assertThat(tree.getNode(child1.element)).isEqualTo(child1.node);
        assertThat(tree.getNode(child2.element)).isEqualTo(child2.node);
        assertThat(tree.getNode(child21.element)).isEqualTo(child21.node);
        assertThat(tree.getNode(child22.element)).isEqualTo(child22.node);
        assertThat(tree.getNode(child3.element)).isEqualTo(child3.node);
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
        assertThat(tree.getNode(slice1.element)).isEqualTo(slice1.node);
        assertThat(tree.getNode(slice2.element)).isEqualTo(slice2.node);
        assertThat(tree.getNode(slice21.element)).isEqualTo(slice21.node);
        assertThat(tree.getNode(slice22.element)).isEqualTo(slice22.node);
        assertThat(tree.getNode(slice3.element)).isEqualTo(slice3.node);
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
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> tree.getNode(foreign.element));
    }

    @Test
    void test_GetNode_String_ForRootNode() {
        final var root = mockNode("root");
        final var tree = new ElementTree(this.accessor);
        tree.setRootNode(root.node);
        assertThat(tree.getNode("root")).contains(root.node);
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
        assertThat(tree.getNode("root.child1")).contains(child1.node);
        assertThat(tree.getNode("root.child2")).contains(child2.node);
        assertThat(tree.getNode("root.child2.child21")).contains(child21.node);
        assertThat(tree.getNode("root.child2.child22")).contains(child22.node);
        assertThat(tree.getNode("root.child3")).contains(child3.node);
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
        assertThat(tree.getNode("root.slice1")).contains(slice1.node);
        assertThat(tree.getNode("root.slice2")).contains(slice2.node);
        assertThat(tree.getNode("root.slice2.slice21")).contains(slice21.node);
        assertThat(tree.getNode("root.slice2.slice22")).contains(slice22.node);
        assertThat(tree.getNode("root.slice3")).contains(slice3.node);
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
        assertThat(tree.getNode("something.else")).isEmpty();
    }

    @Test
    void test_Iterator() {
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

        final var entries = new ArrayList<IElementTreeNode>();
        for (final var entry : tree) {
            entries.add(entry);
        }
        assertThat(entries)
                .containsExactly(root.node, child1.node, child2.node, child21.node, child22.node, child3.node);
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
