package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.FhirResourceType;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class DependencyGraphTest {

    /* --------------------------------------------------------------
     * Simple concrete implementations of the library interfaces.
     * -------------------------------------------------------------- */
    private static class SimpleNode implements IDependencyNode {
        private final URI uri;

        SimpleNode(String uri) {
            this.uri = URI.create(uri);
        }

        @Override
        public URI getResourceURI() {
            return uri;
        }

        @Override
        public Optional<IBaseResource> getResource() {
            return Optional.empty();
        }

        @Override
        public Optional<FhirResourceType> getResourceType() {
            return Optional.empty();
        }

        @Override
        public Optional<TypeName> getFrameworkType() {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "SimpleNode{" + uri + '}';
        }
    }

    private static class SimpleDependency implements IDependency {
        private final IDependencyNode dependent;
        private final IDependencyNode dependency;
        private final Origin origin;
        private final Optional<IDependencyNode> fallback;

        SimpleDependency(IDependencyNode dependent,
                         IDependencyNode dependency,
                         Origin origin) {
            this(dependent, dependency, origin, Optional.empty());
        }

        SimpleDependency(IDependencyNode dependent,
                         IDependencyNode dependency,
                         Origin origin,
                         Optional<IDependencyNode> fallback) {
            this.dependent = dependent;
            this.dependency = dependency;
            this.origin = origin;
            this.fallback = fallback;
        }

        @Override
        public IDependencyNode getDependent() {
            return dependent;
        }

        @Override
        public IDependencyNode getDependency() {
            return dependency;
        }

        @Override
        public Origin getOrigin() {
            return origin;
        }

        @Override
        public Optional<IDependencyNode> getFallback() {
            return fallback;
        }

        @Override
        public String toString() {
            return "SimpleDependency{" + dependent.getResourceURI() + " --> " + dependency.getResourceURI() + '}';
        }
    }

    /* --------------------------------------------------------------
     * Helper to build a DependencyGraph instance.
     * -------------------------------------------------------------- */
    private DependencyGraph createGraph(List<IDependencyNode> nodes, List<IDependency> deps) {
        return new DependencyGraph(nodes, deps);
    }

    /* --------------------------------------------------------------
     * 1. Basic getters – nodes and dependencies.
     * -------------------------------------------------------------- */
    @Test
    public void testGetNodesAndGetDependencies() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleDependency d = new SimpleDependency(b, a, Origin.BASE_DEFINITION);

        DependencyGraph graph = createGraph(
                List.of(a, b),
                List.of(d));

        assertThat(graph.getNodes(), contains(a, b));
        assertThat(graph.getDependencies(), contains(d));
    }

    /* --------------------------------------------------------------
     * 2. getNode – found, not found and duplicate URI handling.
     * -------------------------------------------------------------- */
    @Test
    public void testGetNodeFoundAndNotFound() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");

        DependencyGraph graph = createGraph(
                List.of(a, b),
                Collections.emptyList());

        // found
        Optional<IDependencyNode> optA = graph.getNode(URI.create("urn:node:a"));
        assertTrue(optA.isPresent());
        assertSame(a, optA.get());

        // not found
        Optional<IDependencyNode> optMissing = graph.getNode(URI.create("urn:node:missing"));
        assertFalse(optMissing.isPresent());
    }

    @Test
    public void testGetNodeDuplicateUriThrows() {
        SimpleNode a1 = new SimpleNode("urn:node:dup");
        SimpleNode a2 = new SimpleNode("urn:node:dup"); // same URI, different instance

        DependencyGraph graph = createGraph(
                List.of(a1, a2),
                Collections.emptyList());

        try {
            graph.getNode(URI.create("urn:node:dup"));
            fail("Expected IllegalStateException due to duplicate resource URIs");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Multiple dependencyNodes found for a single resource"));
        }
    }

    /* --------------------------------------------------------------
     * 3. Constructor consistency checks – missing node in a dependency.
     * -------------------------------------------------------------- */
    @Test
    public void testCheckConsistencyMissingNodeThrows() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleNode missing = new SimpleNode("urn:node:missing");

        // dependency refers to 'missing' which is not part of the node list
        SimpleDependency badDep = new SimpleDependency(b, missing, Origin.BASE_DEFINITION);

        try {
            createGraph(List.of(a, b), List.of(badDep));
            fail("Expected IllegalStateException because a dependency references a node not in the node list");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("contains dependency node that is not in the node list"));
        }
    }

    /* --------------------------------------------------------------
     * 4. Ordered node list – normal acyclic graph.
     * -------------------------------------------------------------- */
    @Test
    public void testOrderedNodeListSimpleAcyclic() throws Exception {
        // A -> B -> C (C depends on B, B depends on A)
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleNode c = new SimpleNode("urn:node:c");

        SimpleDependency depB = new SimpleDependency(b, a, Origin.BASE_DEFINITION);
        SimpleDependency depC = new SimpleDependency(c, b, Origin.BASE_DEFINITION);

        DependencyGraph graph = createGraph(
                List.of(c, b, a), // intentionally unordered
                List.of(depC, depB));

        ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        // Expected order: a, b, c
        assertThat(ordered, contains(a, b, c));
    }

    /* --------------------------------------------------------------
     * 5. Ordered node list – cyclic graph detection.
     * -------------------------------------------------------------- */
    @Test
    public void testOrderedNodeListCyclicThrows() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");

        // Cycle: a depends on b, b depends on a
        SimpleDependency depAB = new SimpleDependency(a, b, Origin.BASE_DEFINITION);
        SimpleDependency depBA = new SimpleDependency(b, a, Origin.BASE_DEFINITION);

        DependencyGraph graph = createGraph(
                List.of(a, b),
                List.of(depAB, depBA));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException due to cyclic dependencies");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Unable to resolve any more dependencies"));
        }
    }

    /* --------------------------------------------------------------
     * 6. getDependencies(IDependencyNode) – retrieve outgoing dependencies.
     * -------------------------------------------------------------- */
    @Test
    public void testGetDependenciesForNode() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleNode c = new SimpleNode("urn:node:c");

        SimpleDependency depB = new SimpleDependency(b, a, Origin.BASE_DEFINITION);
        SimpleDependency depC = new SimpleDependency(c, a, Origin.BINDING_VALUE_SET);
        SimpleDependency depC2 = new SimpleDependency(c, b, Origin.TYPE_CODE);

        DependencyGraph graph = createGraph(
                List.of(a, b, c),
                List.of(depB, depC, depC2));

        // Dependencies where 'c' is the dependent (outgoing from c)
        ImmutableList<IDependency> cDeps = graph.getDependencies(c);
        assertThat(cDeps, containsInAnyOrder(depC, depC2));

        // 'a' has no outgoing dependencies
        ImmutableList<IDependency> aDeps = graph.getDependencies(a);
        assertTrue(aDeps.isEmpty());
    }

    /* --------------------------------------------------------------
     * 7. getDependents(IDependencyNode) and getDependentOrigins(IDependencyNode).
     * -------------------------------------------------------------- */
    @Test
    public void testGetDependentsAndOrigins() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleNode c = new SimpleNode("urn:node:c");

        SimpleDependency depB = new SimpleDependency(b, a, Origin.BASE_DEFINITION);
        SimpleDependency depC1 = new SimpleDependency(c, a, Origin.BINDING_VALUE_SET);
        SimpleDependency depC2 = new SimpleDependency(c, b, Origin.TYPE_CODE);

        DependencyGraph graph = createGraph(
                List.of(a, b, c),
                List.of(depB, depC1, depC2));

        // Dependents of 'a' are the dependencies that point to 'a' (i.e., b->a and c->a)
        ImmutableList<IDependency> aDependents = graph.getDependents(a);
        assertThat(aDependents, containsInAnyOrder(depB, depC1));

        // Origins of those dependents should be BASE_DEFINITION and BINDING_VALUE_SET
        ImmutableSet<Origin> aOrigins = graph.getDependentOrigins(a);
        assertThat(aOrigins, containsInAnyOrder(Origin.BASE_DEFINITION, Origin.BINDING_VALUE_SET));

        // Dependents of 'b' should be c->b only
        ImmutableList<IDependency> bDependents = graph.getDependents(b);
        assertThat(bDependents, contains(depC2));

        // Origins for 'b' should be only TYPE_CODE
        ImmutableSet<Origin> bOrigins = graph.getDependentOrigins(b);
        assertThat(bOrigins, contains(Origin.TYPE_CODE));
    }

    /* --------------------------------------------------------------
     * 8. Verify that fallback handling does not affect consistency checks.
     * -------------------------------------------------------------- */
    @Test
    public void testDependencyWithFallbackIsAccepted() {
        SimpleNode a = new SimpleNode("urn:node:a");
        SimpleNode b = new SimpleNode("urn:node:b");
        SimpleNode fallback = new SimpleNode("urn:node:fallback");

        SimpleDependency dep = new SimpleDependency(b, a, Origin.BASE_DEFINITION, Optional.of(fallback));

        // All three nodes are present, so construction should succeed
        DependencyGraph graph = createGraph(
                List.of(a, b, fallback),
                List.of(dep));

        // The fallback node is simply ignored by the ordering logic; ensure graph works
        ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();
        assertThat(ordered, contains(a, b, fallback));
    }
}
