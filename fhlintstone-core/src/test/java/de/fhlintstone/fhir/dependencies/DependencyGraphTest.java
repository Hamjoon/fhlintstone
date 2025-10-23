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
package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class DependencyGraphTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(DependencyGraph.class)
                .withIgnoredFields(
                        "logger",
                        "indexByResourceURISupplier",
                        "nodeDependenciesCache",
                        "nodeDependentsCache",
                        "nodeDependentsOriginsCache",
                        "orderedListSupplier")
                .verify();
    }

    @Test
    void test_GetNode_ForExistingResource() {
        final var uri1 = mock(URI.class, "resource 1");
        final var node1 = mock(IDependencyNode.class, "node 1");
        when(node1.getResourceURI()).thenReturn(uri1);

        final var uri2 = mock(URI.class, "resource 2");
        final var node2 = mock(IDependencyNode.class, "node 2");
        when(node2.getResourceURI()).thenReturn(uri2);

        final var graph = new DependencyGraph(List.of(node1, node2), List.of());

        final var result1 = graph.getNode(uri1);
        assertTrue(result1.isPresent());
        assertSame(node1, result1.get());

        final var result2 = graph.getNode(uri2);
        assertTrue(result2.isPresent());
        assertSame(node2, result2.get());
    }

    @Test
    void test_GetNode_ForNonexistentResource() {
        final var uri1 = mock(URI.class, "resource 1");
        final var node1 = mock(IDependencyNode.class, "node 1");
        when(node1.getResourceURI()).thenReturn(uri1);

        final var uri2 = mock(URI.class, "resource 2");

        final var graph = new DependencyGraph(List.of(node1), List.of());

        final var result2 = graph.getNode(uri2);
        assertFalse(result2.isPresent());
    }

    @Test
    void test_GetNode_MustThrowException_ForDuplicateNode() {
        final var uri = mock(URI.class, "resource 1");

        final var node1 = mock(IDependencyNode.class, "node 1");
        when(node1.getResourceURI()).thenReturn(uri);

        final var node2 = mock(IDependencyNode.class, "node 2");
        when(node2.getResourceURI()).thenReturn(uri);

        final var graph = new DependencyGraph(List.of(node1, node2), List.of());

        assertThrows(IllegalStateException.class, () -> graph.getNode(uri));
    }

    @Test
    void test_GetOrderedNodeList_ForEmptyGraph() {
        final var graph = new DependencyGraph(List.of(), List.of());
        final var list = graph.getOrderedNodeList();
        assertTrue(list.isEmpty());
    }

    @Test
    void test_GetOrderedNodeList_WithoutDependencies() {
        final var node1 = mockNodeWithResource("1");
        final var node2 = mockNodeWithResource("2");
        final var node3 = mockNodeWithResource("3");
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of());
        final var list = graph.getOrderedNodeList();
        // position does not matter for unrelated nodes, but all nodes must be present
        assertTrue(list.contains(node1));
        assertTrue(list.contains(node2));
        assertTrue(list.contains(node3));
    }

    @Test
    void test_GetOrderedNodeList_WithDependencyTree() {
        final var node1 = mockNodeWithResource("1"); // unrelated
        final var node2 = mockNodeWithResource("2"); // parent
        final var node21 = mockNodeWithResource("2.1"); // sub w/o children
        final var node22 = mockNodeWithResource("2.2"); // sub w/ children
        final var node221 = mockNodeWithResource("2.2.1"); // sub sub child
        final var node222 = mockNodeWithResource("2.2.2"); // sub sub child
        final var node23 = mockNodeWithResource("2.2"); // sub w/o children
        final var node3 = mockNodeWithResource("3"); // unrelated

        final var dep21 = mockDependency(node21, node2);
        final var dep22 = mockDependency(node22, node2);
        final var dep23 = mockDependency(node23, node2);
        final var dep221 = mockDependency(node221, node22);
        final var dep222 = mockDependency(node222, node22);

        final var graph = new DependencyGraph(
                List.of(node1, node2, node3, node21, node22, node23, node221, node222),
                List.of(dep21, dep22, dep23, dep221, dep222));
        final var list = graph.getOrderedNodeList();

        assertEquals(8, list.size());

        // absolute positions do not matter, but some order has to be observed

        assertTrue(list.indexOf(node221) > list.indexOf(node22));
        assertTrue(list.indexOf(node222) > list.indexOf(node22));
        assertTrue(list.indexOf(node21) > list.indexOf(node2));
        assertTrue(list.indexOf(node22) > list.indexOf(node2));
        assertTrue(list.indexOf(node23) > list.indexOf(node2));
    }

    @Test
    void test_GetOrderedNodeList_MustThrowException_ForCyclicGraph() {
        final var node1 = mockNodeWithResource("1");
        final var node2 = mockNodeWithResource("2");
        final var node3 = mockNodeWithResource("3");
        final var dep1 = mockDependency(node1, node2);
        final var dep2 = mockDependency(node2, node3);
        final var dep3 = mockDependency(node3, node1);
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2, dep3));
        assertThrows(IllegalStateException.class, graph::getOrderedNodeList);
    }

    private IDependencyNode mockNodeWithResource(String name) {
        final var uri = mock(URI.class, "resource " + name);
        final var node = mock(IDependencyNode.class, "node " + name);
        when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private IDependency mockDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode) {
        final var dep = mock(IDependency.class);
        when(dep.getDependent()).thenReturn(dependentNode);
        when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }
}
