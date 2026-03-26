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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ElementTreeNodeTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementTreeNode.class)
                .withIgnoredFields("logger", "idSupplier", "nodeListCache", "childByLocalNameCache", "sliceByNameCache")
                .verify();
    }

    @Test
    void test_GetElementId() {
        final var snapshotElement = mock(IElementDefinitionAccessor.class);
        when(snapshotElement.getId()).thenReturn(Optional.of("foo.bar.baz"));
        final var node =
                ElementTreeNode.builder().withSnapshotElement(snapshotElement).build();
        assertEquals("foo.bar.baz", node.getId());
    }

    @Test
    void test_GetElementId_MustThrowException_OnMissingId() {
        final var snapshotElement = mock(IElementDefinitionAccessor.class);
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        final var node =
                ElementTreeNode.builder().withSnapshotElement(snapshotElement).build();
        assertThrows(IllegalStateException.class, node::getId);
    }

    @Test
    void test_AddChildren_GetChildren() {
        final var node = ElementTreeNode.builder().build();

        final var list0 = node.getChildren();
        assertTrue(list0.isEmpty());

        final var child1 = mockNode("node 1", "child1");
        final var child2 = mockNode("node 2", "child2");
        final var child3 = mockNode("node 3", "child3");

        node.addChild(child1);

        final var list1 = node.getChildren();
        assertEquals(1, list1.size());
        assertEquals(child1, list1.get(0));
        assertSame(child1, node.getChild("child1").orElseThrow());
        assertFalse(node.getChild("child2").isPresent());
        assertFalse(node.getChild("child3").isPresent());

        node.addChild(child2);
        node.addChild(child3);

        final var list3 = node.getChildren();
        assertEquals(3, list3.size());
        assertEquals(child1, list3.get(0));
        assertEquals(child2, list3.get(1));
        assertEquals(child3, list3.get(2));
        assertSame(child1, node.getChild("child1").orElseThrow());
        assertSame(child2, node.getChild("child2").orElseThrow());
        assertSame(child3, node.getChild("child3").orElseThrow());
    }

    @Test
    void test_AddSlices_GetSlices() {
        final var node = ElementTreeNode.builder().build();

        final var list0 = node.getSlices();
        assertTrue(list0.isEmpty());

        final var slice1 = mockNode("node 1", "child1", "slice1");
        final var slice2 = mockNode("node 2", "child2", "slice2");
        final var slice3 = mockNode("node 3", "child3", "slice3");

        node.addSlice(slice1);

        final var list1 = node.getSlices();
        assertEquals(1, list1.size());
        assertEquals(slice1, list1.get(0));
        assertSame(slice1, node.getSlice("slice1").orElseThrow());
        assertFalse(node.getChild("slice2").isPresent());
        assertFalse(node.getChild("slice3").isPresent());

        node.addSlice(slice2);
        node.addSlice(slice3);

        final var list3 = node.getSlices();
        assertEquals(3, list3.size());
        assertEquals(slice1, list3.get(0));
        assertEquals(slice2, list3.get(1));
        assertEquals(slice3, list3.get(2));
        assertSame(slice1, node.getSlice("slice1").orElseThrow());
        assertSame(slice2, node.getSlice("slice2").orElseThrow());
        assertSame(slice3, node.getSlice("slice3").orElseThrow());
    }

    @Test
    void test_IsExtensionElement() {
        final var extensionNode =
                ElementTreeNode.builder().withLocalName("extension").build();
        assertTrue(extensionNode.isExtensionElement());
        assertFalse(extensionNode.isModifierExtensionElement());
    }

    @Test
    void test_IsModifierExtensionElement() {
        final var modifierExtensionNode =
                ElementTreeNode.builder().withLocalName("modifierExtension").build();
        assertFalse(modifierExtensionNode.isExtensionElement());
        assertTrue(modifierExtensionNode.isModifierExtensionElement());
    }

    @Test
    void test_IsExtensionElement_RegularElement() {
        final var regularNode = ElementTreeNode.builder().withLocalName("name").build();
        assertFalse(regularNode.isExtensionElement());
        assertFalse(regularNode.isModifierExtensionElement());
    }

    @Test
    void test_IsExtensionUrlElement_ExtensionRootUrl() {
        final var extensionRoot =
                ElementTreeNode.builder().withLocalName("Extension").build();
        final var urlNode = ElementTreeNode.builder()
                .withLocalName("url")
                .withParent(Optional.of(extensionRoot))
                .build();
        assertTrue(urlNode.isExtensionUrlElement());
    }

    @Test
    void test_IsExtensionUrlElement_ExtensionSliceUrl() {
        final var extensionSlice = ElementTreeNode.builder()
                .withLocalName("extension")
                .withSliceName(Optional.of("myExt"))
                .build();
        final var urlNode = ElementTreeNode.builder()
                .withLocalName("url")
                .withParent(Optional.of(extensionSlice))
                .build();
        assertTrue(urlNode.isExtensionUrlElement());
    }

    @Test
    void test_IsExtensionUrlElement_ModifierExtensionSliceUrl() {
        final var modifierExtensionSlice = ElementTreeNode.builder()
                .withLocalName("modifierExtension")
                .withSliceName(Optional.of("myModExt"))
                .build();
        final var urlNode = ElementTreeNode.builder()
                .withLocalName("url")
                .withParent(Optional.of(modifierExtensionSlice))
                .build();
        assertTrue(urlNode.isExtensionUrlElement());
    }

    @Test
    void test_IsExtensionUrlElement_NonExtensionUrl() {
        final var bundleLink = ElementTreeNode.builder().withLocalName("link").build();
        final var urlNode = ElementTreeNode.builder()
                .withLocalName("url")
                .withParent(Optional.of(bundleLink))
                .build();
        assertFalse(urlNode.isExtensionUrlElement());
    }

    @Test
    void test_IsExtensionUrlElement_NonUrlElement() {
        final var extensionSlice = ElementTreeNode.builder()
                .withLocalName("extension")
                .withSliceName(Optional.of("myExt"))
                .build();
        final var valueNode = ElementTreeNode.builder()
                .withLocalName("value")
                .withParent(Optional.of(extensionSlice))
                .build();
        assertFalse(valueNode.isExtensionUrlElement());
    }

    private IElementTreeNode mockNode(String mockDescription, String localName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        when(result.getLocalName()).thenReturn(localName);
        return result;
    }

    private IElementTreeNode mockNode(String mockDescription, String localName, String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        when(result.getLocalName()).thenReturn(localName);
        when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }
}
