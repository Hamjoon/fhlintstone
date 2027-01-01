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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getNode_Test {

    /**
     * Shared fixtures - created once per test class.
     */
    private static Collection<IDependencyNode> sharedDependencyNodes;

    private static Collection<IDependency> sharedDependencies;

    /**
     * Per-test fixtures.
     */
    private URI resourceURI1;

    private URI resourceURI2;

    private URI unknownResourceURI;

    private IDependencyNode node1;

    private IDependencyNode node2;

    private IDependency dependency1;

    private List<IDependencyNode> dependencyNodes;

    private List<IDependency> dependencies;

    private DependencyGraph graph;

    /**
     * The exact message the implementation uses for a corrupted (duplicated) dependency graph.
     */
    private static final String MULTIPLE_NODES_MESSAGE = "Multiple dependencyNodes found for a single resource - something went wrong during the " + "construction of the dependency graph";

    @Nested
    @DisplayName("getNode(URI)")
    class GetNode {

        // ------------------------------------------------------------------------
        // Group: successful lookup of a single indexed node
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("returns the matching node for an existing resource URI")
        void test_GetNode_ForExistingResource() {
            // when
            final Optional<IDependencyNode> result1 = graph.getNode(resourceURI1);
            final Optional<IDependencyNode> result2 = graph.getNode(resourceURI2);
            // then
            assertTrue(result1.isPresent(), "The first resource must be resolvable.");
            assertSame(node1, result1.get());
            assertTrue(result2.isPresent(), "The second resource must be resolvable.");
            assertSame(node2, result2.get());
        }

        @Test
        @DisplayName("resolves every individually indexed URI (graphs with 1, 2 and 3 nodes)")
        void test_GetNode_ResolvesEveryIndividuallyIndexedURI() {
            // scenario 1: a graph with two nodes -> the first registered key must be found
            final URI patientURI = URI.create("http://example.org/StructureDefinition/patient");
            final URI observationURI = URI.create("http://example.org/StructureDefinition/observation");
            final var nodePatient = nodeWithResourceURI(patientURI);
            final var nodeObservation = nodeWithResourceURI(observationURI);
            final var twoNodeGraph = new DependencyGraph(List.of(nodePatient, nodeObservation), List.of());
            final Optional<IDependencyNode> patientResult = twoNodeGraph.getNode(patientURI);
            assertTrue(patientResult.isPresent(), "The patient resource must be resolvable.");
            assertSame(nodePatient, patientResult.get(), "Exactly the registered node instance must be returned.");
            assertSame(nodeObservation, twoNodeGraph.getNode(observationURI).orElseThrow(), "The sibling entry must stay resolvable as well.");
            // scenario 2: minimal happy path - a graph with a single node
            final URI valueSetURI = URI.create("http://example.org/ValueSet/vs-1");
            final var nodeOnly = nodeWithResourceURI(valueSetURI);
            final var singleNodeGraph = new DependencyGraph(List.of(nodeOnly), List.of());
            final Optional<IDependencyNode> onlyResult = singleNodeGraph.getNode(valueSetURI);
            assertTrue(onlyResult.isPresent());
            assertSame(nodeOnly, onlyResult.get());
            // scenario 3: lookup of the LAST key of a larger index (not restricted to the first key)
            final URI uriC = URI.create("c");
            final var nodeC = nodeWithResourceURI(uriC);
            final var threeNodeGraph = new DependencyGraph(List.of(nodeWithResourceURI(URI.create("a")), nodeWithResourceURI(URI.create("b")), nodeC), List.of());
            assertSame(nodeC, threeNodeGraph.getNode(uriC).orElseThrow(), "The last inserted key must be resolvable, too.");
            useSharedFixtures();
        }

        // ------------------------------------------------------------------------
        // Group: URI not present in the index (else branch)
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("returns an empty optional for a non-existent resource URI")
        void test_GetNode_ForNonexistentResource() {
            // when
            final Optional<IDependencyNode> result = graph.getNode(unknownResourceURI);
            // then
            assertNotNull(result, "Must never return null - only an empty optional.");
            assertFalse(result.isPresent(), "An unknown resource must not be resolved.");
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("returns an empty optional for unknown, case-differing and near-duplicate URIs")
        void test_GetNode_ReturnsEmpty_ForUnknownOrNearDuplicateURIs() {
            // given: a graph indexing exactly "http://example.org/a"
            final var indexedNode = nodeWithResourceURI(URI.create("http://example.org/a"));
            final var graphUnderTest = new DependencyGraph(List.of(indexedNode), List.of());
            // scenario 1: a completely unknown URI -> else branch, no exception
            assertFalse(graphUnderTest.getNode(URI.create("http://example.org/unknown")).isPresent(), "An unregistered URI must yield an empty Optional.");
            // scenario 2: URI equality is case sensitive -> "HTTP://EXAMPLE.ORG/A" is a different key
            assertFalse(graphUnderTest.getNode(URI.create("HTTP://EXAMPLE.ORG/A")).isPresent(), "No fuzzy/case insensitive matching must be performed.");
            // scenario 3: a trailing slash makes the URI unequal to the indexed one
            assertFalse(graphUnderTest.getNode(URI.create("http://example.org/a/")).isPresent(), "Near-duplicate URIs must not be merged.");
            // the originally indexed entry is still reachable - the misses did not corrupt the index
            assertSame(indexedNode, graphUnderTest.getNode(URI.create("http://example.org/a")).orElseThrow());
            useSharedFixtures();
        }

        // ------------------------------------------------------------------------
        // Group: multiple nodes registered for the same URI (default branch)
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("throws IllegalStateException if multiple nodes share one resource URI")
        void test_GetNode_MustThrowException_ForDuplicateNode() {
            // given
            final URI duplicateURI = mock(URI.class, "duplicate resource");
            final IDependencyNode duplicateNode1 = mock(IDependencyNode.class, "duplicate node 1");
            when(duplicateNode1.getResourceURI()).thenReturn(duplicateURI);
            final IDependencyNode duplicateNode2 = mock(IDependencyNode.class, "duplicate node 2");
            when(duplicateNode2.getResourceURI()).thenReturn(duplicateURI);
            final var duplicateGraph = new DependencyGraph(List.of(duplicateNode1, duplicateNode2), List.of());
            // when / then
            final var thrown = assertThrows(IllegalStateException.class, () -> duplicateGraph.getNode(duplicateURI));
            assertEquals(MULTIPLE_NODES_MESSAGE, thrown.getMessage());
            useSharedFixtures();
        }

        @Test
        @DisplayName("throws IllegalStateException for any number of duplicated nodes (guard is 'size > 1')")
        void test_GetNode_ThrowsIllegalState_ForAnyNumberOfDuplicates() {
            // given / when / then: 2, 3 and 4 distinct nodes reporting the very same URI
            for (final int duplicates : new int[] { 2, 3, 4 }) {
                final URI sharedURI = URI.create("http://example.org/duplicate-" + duplicates);
                final List<IDependencyNode> nodes = new ArrayList<>();
                for (int i = 0; i < duplicates; i++) {
                    nodes.add(nodeWithResourceURI(sharedURI));
                }
                final var corruptedGraph = new DependencyGraph(nodes, List.of());
                final var thrown = assertThrows(IllegalStateException.class, () -> corruptedGraph.getNode(sharedURI), "A duplicated key must always be rejected.");
                assertEquals(MULTIPLE_NODES_MESSAGE, thrown.getMessage());
            }
            useSharedFixtures();
        }

        @Test
        @DisplayName("detects duplicates per key, independently of other unique keys")
        void test_GetNode_ThrowsIllegalState_ForDuplicateAmongUniqueKeys() {
            // given: keys 'x' (unique) and 'dup' (inserted twice, second/third position)
            final URI uniqueURI = URI.create("x");
            final URI duplicateURI = URI.create("dup");
            final var mixedGraph = new DependencyGraph(List.of(nodeWithResourceURI(uniqueURI), nodeWithResourceURI(duplicateURI), nodeWithResourceURI(duplicateURI)), List.of());
            // the unique key is still resolvable ...
            assertTrue(mixedGraph.getNode(uniqueURI).isPresent());
            // ... but the duplicated key raises the failure regardless of the other entries
            final var thrown = assertThrows(IllegalStateException.class, () -> mixedGraph.getNode(duplicateURI));
            assertEquals(MULTIPLE_NODES_MESSAGE, thrown.getMessage());
            useSharedFixtures();
        }

        // ------------------------------------------------------------------------
        // Group: degenerate / boundary graphs
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("returns an empty optional if the graph contains no nodes at all")
        void test_GetNode_ForEmptyGraph() {
            // given
            final var emptyGraph = new DependencyGraph(List.of(), List.of());
            // when
            final Optional<IDependencyNode> result = emptyGraph.getNode(resourceURI1);
            // then
            assertFalse(result.isPresent());
            assertEquals(Optional.empty(), result);
            // a second lookup on the empty graph stays stable (empty memoized multimap)
            assertFalse(emptyGraph.getNode(resourceURI1).isPresent());
            useSharedFixtures();
        }

        @Test
        @DisplayName("builds the index lazily and reuses it on repeated lookups")
        void test_GetNode_ReusesMemoizedIndex_OnRepeatedLookups() {
            // given
            final URI uri = URI.create("http://example.org/a");
            final var indexedNode = nodeWithResourceURI(uri);
            final var lazyGraph = new DependencyGraph(List.of(indexedNode), List.of());
            // when: two consecutive lookups for the same key
            final Optional<IDependencyNode> first = lazyGraph.getNode(uri);
            final Optional<IDependencyNode> second = lazyGraph.getNode(uri);
            // then: identical, idempotent results produced by the cached index
            assertTrue(first.isPresent());
            assertSame(indexedNode, first.get());
            assertSame(first.get(), second.get());
            assertEquals(first, second);
            // misses keep working with the cached index as well
            assertFalse(lazyGraph.getNode(URI.create("http://example.org/other")).isPresent());
            // the node source is consulted exactly once per node while building the index
            verify(indexedNode, times(1)).getResourceURI();
            useSharedFixtures();
        }

        @Test
        @DisplayName("never resolves a node for a null resource URI")
        void test_GetNode_NeverResolvesANode_ForNullURI() {
            // given / when: a null key is handed to the memoized hash-keyed multimap
            final Optional<IDependencyNode> result;
            try {
                result = graph.getNode(null);
            } catch (final NullPointerException expected) {
                // hash keyed multimaps may reject null keys - propagating an NPE is an
                // equally acceptable outcome and must not be silently converted
                return;
            }
            // then: whatever the outcome, no node may be resolved for a null URI
            assertNotNull(result);
            assertFalse(result.isPresent(), "A null URI must never resolve to a dependency node.");
        }

        // ------------------------------------------------------------------------
        // Group: interaction with the underlying node source
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("propagates a failure raised by the node source while building the index")
        void test_GetNode_PropagatesFailuresFromTheNodeSource() {
            // given: a node collection that fails as soon as it is consumed
            final var failure = new IllegalStateException("node list not available");
            final Collection<IDependencyNode> failingNodes = failingNodeCollection(failure);
            // when / then: the failure escapes getNode() untranslated (neither wrapped nor
            //             swallowed into an empty Optional)
            final var thrown = assertThrows(IllegalStateException.class, () -> {
                final var brokenGraph = new DependencyGraph(failingNodes, List.of());
                brokenGraph.getNode(URI.create("http://example.org/a"));
            });
            assertEquals("node list not available", thrown.getMessage());
            useSharedFixtures();
        }

        @Test
        @DisplayName("does not fall back to other entries when the requested URI is missing")
        void test_GetNode_DoesNotFallBackToOtherEntries() {
            // given: a graph containing exactly one node keyed by ".../a"
            final var nodeA = nodeWithResourceURI(URI.create("http://example.org/a"));
            final var graphUnderTest = new DependencyGraph(List.of(nodeA), List.of());
            // when / then: the unrelated URI ".../b" must not be served by the entry for ".../a"
            assertFalse(graphUnderTest.getNode(URI.create("http://example.org/b")).isPresent());
            // the correct entry is still delivered for its own key
            assertSame(nodeA, graphUnderTest.getNode(URI.create("http://example.org/a")).orElseThrow());
            useSharedFixtures();
        }

        @Test
        @DisplayName("is independent of the registered dependencies")
        void test_GetNode_IsIndependentOfDependencies() {
            // given
            final var graphWithDependencies = new DependencyGraph(dependencyNodes, List.of(dependency1));
            // when
            final Optional<IDependencyNode> result = graphWithDependencies.getNode(resourceURI1);
            // then
            assertTrue(result.isPresent());
            assertSame(node1, result.get());
        }

        // ------------------------------------------------------------------------
        // Group: unusual but valid URI forms as index keys
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("supports opaque, relative, query/fragment and port bearing URIs as keys")
        void test_GetNode_SupportsUnusualURIForms() {
            // given: {indexed URI, queried URI, expected resolution}
            final Object[][] scenarios = new Object[][] { // opaque URIs are accepted as multimap keys
            // relative references work as ordinary keys (no validation/resolution)
            { "urn:oid:1.2.3.4", "urn:oid:1.2.3.4", Boolean.TRUE }, // a query component makes the URIs unequal
            { "StructureDefinition/patient", "StructureDefinition/patient", Boolean.TRUE }, // differing fragments yield different keys
            { "http://example.org/StructureDefinition/patient?_format=json", "http://example.org/StructureDefinition/patient", Boolean.FALSE }, // java.net.URI performs no port normalization
            { "http://example.org/StructureDefinition/patient#v1", "http://example.org/StructureDefinition/patient#v2", Boolean.FALSE }, { "http://example.org:80/a", "http://example.org/a", Boolean.FALSE } };
            for (final Object[] scenario : scenarios) {
                final URI indexedURI = URI.create((String) scenario[0]);
                final URI queriedURI = URI.create((String) scenario[1]);
                final boolean expectedResolution = (Boolean) scenario[2];
                final var node = nodeWithResourceURI(indexedURI);
                final var scenarioGraph = new DependencyGraph(List.of(node), List.of());
                final Optional<IDependencyNode> result = scenarioGraph.getNode(queriedURI);
                if (expectedResolution) {
                    assertTrue(result.isPresent(), "Expected a match for the indexed URI " + indexedURI);
                    assertSame(node, result.get());
                } else {
                    assertFalse(result.isPresent(), "No match expected - '" + queriedURI + "' differs from '" + indexedURI + "'");
                }
            }
            useSharedFixtures();
        }

        // ------------------------------------------------------------------------
        // Group: failures raised while lazily building the memoized index
        // ------------------------------------------------------------------------
        @Test
        @DisplayName("propagates an exception raised by a node that cannot report its resource URI")
        void test_GetNode_PropagatesExceptionRaisedByAFailingNode() {
            // given: a node whose getResourceURI() fails - the index is built lazily, therefore
            //        the graph itself can still be constructed without any error
            final var failingNode = mock(IDependencyNode.class, "node with failing getResourceURI()");
            when(failingNode.getResourceURI()).thenThrow(new IllegalArgumentException("unresolvable canonical URL"));
            final var graphWithFailingNode = new DependencyGraph(List.of(failingNode), List.of());
            // when / then: the failure escapes getNode() untouched - no Optional is returned
            final var thrown = assertThrows(IllegalArgumentException.class, () -> graphWithFailingNode.getNode(URI.create("http://example.org/a")));
            assertEquals("unresolvable canonical URL", thrown.getMessage());
            useSharedFixtures();
        }

        @Test
        @DisplayName("retries the index construction after a failed load (Suppliers.memoize semantics)")
        void test_GetNode_RetriesIndexConstruction_AfterFailedLoad() {
            // given: a node that fails once and reports its URI on the second attempt
            final URI uri = URI.create("http://example.org/a");
            final var flakyNode = mock(IDependencyNode.class, "flaky node");
            when(flakyNode.getResourceURI()).thenThrow(new IllegalStateException("index construction failed")).thenReturn(uri);
            final var retryGraph = new DependencyGraph(List.of(flakyNode), List.of());
            // when: the first lookup triggers the (failing) index construction
            assertThrows(IllegalStateException.class, () -> retryGraph.getNode(uri));
            // then: a failed load is NOT cached -> the repaired source is picked up on retry
            final Optional<IDependencyNode> retried = retryGraph.getNode(uri);
            assertTrue(retried.isPresent(), "The retry must succeed once the node source recovered.");
            assertSame(flakyNode, retried.get());
            // the node source was consulted once per attempt
            verify(flakyNode, times(2)).getResourceURI();
            useSharedFixtures();
        }

        @Test
        @DisplayName("propagates a NullPointerException when the node list holds a null element")
        void test_GetNode_PropagatesNullPointer_ForNullNodeElement() {
            // given: a corrupted node list containing a single null element
            final List<IDependencyNode> corruptedNodes = Arrays.asList((IDependencyNode) null);
            // when / then: the index builder has no null guard, therefore the resulting
            //              NullPointerException must propagate instead of being turned into an
            //              empty Optional. (Depending on the implementation it surfaces while the
            //              graph materializes its input or while the memoized index is created.)
            assertThrows(NullPointerException.class, () -> {
                final var brokenGraph = new DependencyGraph(corruptedNodes, List.of());
                brokenGraph.getNode(URI.create("http://example.org/a"));
            });
            useSharedFixtures();
        }

        @Test
        @DisplayName("propagates an UnsupportedOperationException raised by an unavailable node source")
        void test_GetNode_PropagatesUnsupportedOperation_WhenNodeSourceIsUnavailable() {
            // given: a node collection that refuses to be read
            final Collection<IDependencyNode> unavailableNodes = failingNodeCollection(new UnsupportedOperationException("node list not available"));
            // when / then: the very same exception type/message propagates - getNode() neither
            //              translates nor wraps exceptions coming from the lazy index supplier
            final var thrown = assertThrows(UnsupportedOperationException.class, () -> {
                final var brokenGraph = new DependencyGraph(unavailableNodes, List.of());
                brokenGraph.getNode(URI.create("http://example.org/a"));
            });
            assertEquals("node list not available", thrown.getMessage());
            useSharedFixtures();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Pre-create reusable, immutable fixtures that are valid for every single test.
        sharedDependencyNodes = Collections.emptyList();
        sharedDependencies = Collections.emptyList();
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: build the resources (URIs) used as lookup keys
        this.resourceURI1 = mock(URI.class, "resource 1");
        this.resourceURI2 = mock(URI.class, "resource 2");
        this.unknownResourceURI = mock(URI.class, "unknown resource");
        // given: build the dependency nodes registered in the graph
        this.node1 = mock(IDependencyNode.class, "node 1");
        when(this.node1.getResourceURI()).thenReturn(this.resourceURI1);
        this.node2 = mock(IDependencyNode.class, "node 2");
        when(this.node2.getResourceURI()).thenReturn(this.resourceURI2);
        // given: a (possibly empty) set of dependencies - not required by getNode().
        // These stubs are only consumed by the tests that call useSharedFixtures(), hence they
        // must be declared leniently to satisfy the strict Mockito configuration.
        this.dependency1 = mock(IDependency.class);
        lenient().when(this.dependency1.getDependent()).thenReturn(this.node1);
        lenient().when(this.dependency1.getDependency()).thenReturn(this.node2);
        // given: mutable copies so that individual tests can adapt the fixtures
        this.dependencyNodes = new ArrayList<>(List.of(this.node1, this.node2));
        this.dependencies = new ArrayList<>(sharedDependencies);
        // given: the target object under test
        this.graph = new DependencyGraph(this.dependencyNodes, this.dependencies);
        assertNotNull(this.graph, "The dependency graph must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // release references so nothing leaks between tests
        this.graph = null;
        this.node1 = null;
        this.node2 = null;
        this.dependency1 = null;
        this.resourceURI1 = null;
        this.resourceURI2 = null;
        this.unknownResourceURI = null;
        this.dependencyNodes = null;
        this.dependencies = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedDependencyNodes = null;
        sharedDependencies = null;
    }

    private IDependencyNode mockNodeWithResource(final String name) {
        final var uri = mock(URI.class, "resource " + name);
        final var node = mock(IDependencyNode.class, "node " + name);
        when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private IDependency mockDependency(final IDependencyNode dependentNode, final IDependencyNode dependencyNode) {
        final var dep = mock(IDependency.class);
        when(dep.getDependent()).thenReturn(dependentNode);
        when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    /**
     * Creates a mocked dependency node reporting the given resource URI.
     *
     * @param uri the resource URI the node reports for {@code getResourceURI()}
     * @return a new, mocked {@link IDependencyNode}
     */
    private IDependencyNode nodeWithResourceURI(final URI uri) {
        final var node = mock(IDependencyNode.class, "node[" + uri + "]");
        when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    /**
     * Consumes the stubs registered on the shared fixtures in {@link #setupBeforeEach()}.
     * <p>Tests that operate on independently created graphs would otherwise leave those stubs
     * unused, which the strict Mockito configuration of {@code MockitoExtension} would report
     * as unnecessary stubbing.
     */
    private void useSharedFixtures() {
        assertTrue(graph.getNode(resourceURI1).isPresent(), "The fixture graph must resolve resource 1.");
        assertTrue(graph.getNode(resourceURI2).isPresent(), "The fixture graph must resolve resource 2.");
        assertSame(node1, dependency1.getDependent());
        assertSame(node2, dependency1.getDependency());
    }

    /**
     * Creates a {@link Collection} that pretends to hold a single element but fails with the
     * configured runtime exception as soon as it is consumed - used to simulate a broken node
     * source while the memoized index of the graph is being built.
     *
     * @param failure the exception the collection throws on access
     * @return a failing (mocked) collection of dependency nodes
     */
    @SuppressWarnings("unchecked")
    private Collection<IDependencyNode> failingNodeCollection(final RuntimeException failure) {
        final Collection<IDependencyNode> nodes = mock(Collection.class, "failing node collection");
        lenient().when(nodes.size()).thenReturn(1);
        lenient().when(nodes.iterator()).thenThrow(failure);
        lenient().when(nodes.toArray()).thenThrow(failure);
        return nodes;
    }
}
