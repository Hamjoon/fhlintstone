package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link DependencyGraph}.
 *
 * <p>The test lives in the production package because the only constructor of
 * {@link DependencyGraph} is package private.</p>
 */
public class DependencyGraphTest {

    // ------------------------------------------------------------------------
    // helpers / test doubles
    // ------------------------------------------------------------------------

    private static IDependencyNode newNode(final String resourceURI) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(URI.create(resourceURI));
        return node;
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final IDependency.Origin origin) {
        return newDependency(dependent, dependency, origin, Optional.empty());
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final IDependency.Origin origin,
            final Optional<IDependencyNode> fallback) {
        final IDependency result = Mockito.mock(IDependency.class);
        Mockito.when(result.getDependent()).thenReturn(dependent);
        Mockito.when(result.getDependency()).thenReturn(dependency);
        Mockito.when(result.getOrigin()).thenReturn(origin);
        Mockito.when(result.getFallback()).thenReturn(fallback);
        return result;
    }

    private interface Executable {
        void run() throws Exception;
    }

    private static <T extends Throwable> T expectThrows(final Class<T> expectedType,
            final Executable executable) {
        try {
            executable.run();
        } catch (final Throwable actual) {
            assertThat("Unexpected exception type", actual, Matchers.instanceOf(expectedType));
            return expectedType.cast(actual);
        }
        fail("Expected " + expectedType.getSimpleName() + " to be thrown");
        return null;
    }

    // ------------------------------------------------------------------------
    // getNodes()
    // ------------------------------------------------------------------------

    @Test
    public void getNodesReturnsAllNodesInInsertionOrder() {
        final IDependencyNode patient = newNode("https://example.org/fhir/StructureDefinition/Patient");
        final IDependencyNode encounter = newNode("https://example.org/fhir/StructureDefinition/Encounter");

        final DependencyGraph graph = new DependencyGraph(List.of(patient, encounter), List.of());

        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        assertNotNull(nodes);
        assertEquals(2, nodes.size());
        assertSame(patient, nodes.get(0));
        assertSame(encounter, nodes.get(1));
    }

    @Test
    public void getNodesOnEmptyGraphReturnsEmptyList() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertNotNull(graph.getNodes());
        assertTrue(graph.getNodes().isEmpty());
    }

    @Test
    public void getNodesReturnsAnImmutableList() {
        final DependencyGraph graph = new DependencyGraph(
                List.of(newNode("https://example.org/a")), List.of());

        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        try {
            nodes.add(newNode("https://example.org/b"));
            fail("Adding a node to the returned list must not be supported");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        assertEquals(1, graph.getNodes().size());
    }

    @Test
    public void constructorCopiesTheGivenCollections() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final List<IDependencyNode> nodes = new ArrayList<>(List.of(a));
        final List<IDependency> dependencies = new ArrayList<>();

        final DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        nodes.add(b);
        assertEquals(1, graph.getNodes().size());

        dependencies.add(newDependency(a, b, IDependency.Origin.TYPE_CODE));
        assertEquals(0, graph.getDependencies().size());
    }

    // ------------------------------------------------------------------------
    // getNode(URI)
    // ------------------------------------------------------------------------

    @Test
    public void getNodeReturnsKnownNodeForItsResourceURI() {
        final IDependencyNode patient = newNode("https://example.org/patient");
        final IDependencyNode encounter = newNode("https://example.org/encounter");
        final DependencyGraph graph = new DependencyGraph(List.of(patient, encounter), List.of());

        final Optional<IDependencyNode> result = graph.getNode(URI.create("https://example.org/encounter"));

        assertTrue(result.isPresent());
        assertSame(encounter, result.get());
    }

    @Test
    public void getNodeReturnsEmptyOptionalForUnknownResourceURI() {
        final DependencyGraph graph = new DependencyGraph(
                List.of(newNode("https://example.org/a")), List.of());

        final Optional<IDependencyNode> result = graph.getNode(URI.create("https://example.org/unknown"));

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void getNodeReturnsEmptyOptionalForNullResourceURI() {
        final DependencyGraph graph = new DependencyGraph(
                List.of(newNode("https://example.org/a")), List.of());

        assertFalse(graph.getNode(null).isPresent());
    }

    @Test
    public void getNodeThrowsIfMultipleNodesShareTheSameResourceURI() {
        final IDependencyNode first = newNode("https://example.org/duplicate");
        final IDependencyNode second = newNode("https://example.org/duplicate");
        final DependencyGraph graph = new DependencyGraph(List.of(first, second), List.of());

        final IllegalStateException e = expectThrows(IllegalStateException.class,
                () -> graph.getNode(URI.create("https://example.org/duplicate")));

        assertThat(e.getMessage(), Matchers.containsString("Multiple dependencyNodes"));
    }

    // ------------------------------------------------------------------------
    // getDependencies()
    // ------------------------------------------------------------------------

    @Test
    public void getDependenciesReturnsAllDependenciesInInsertionOrder() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);
        final IDependency bc = newDependency(b, c, IDependency.Origin.BASE_DEFINITION);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b, c), List.of(ab, bc));

        final ImmutableList<IDependency> dependencies = graph.getDependencies();
        assertEquals(2, dependencies.size());
        assertSame(ab, dependencies.get(0));
        assertSame(bc, dependencies.get(1));
    }

    @Test
    public void getDependenciesOnEmptyGraphReturnsEmptyList() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertNotNull(graph.getDependencies());
        assertTrue(graph.getDependencies().isEmpty());
    }

    @Test
    public void getDependenciesReturnsAnImmutableList() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        final ImmutableList<IDependency> dependencies = graph.getDependencies();
        try {
            dependencies.clear();
            fail("Clearing the returned dependency list must not be supported");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
        assertEquals(1, graph.getDependencies().size());
    }

    // ------------------------------------------------------------------------
    // getDependencies(IDependencyNode)
    // ------------------------------------------------------------------------

    @Test
    public void getDependenciesForNodeReturnsOnlyOutgoingDependencies() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");
        final IDependency abProfile = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);
        final IDependency abCode = newDependency(a, b, IDependency.Origin.TYPE_CODE);
        final IDependency ac = newDependency(a, c, IDependency.Origin.BINDING_VALUE_SET);
        final IDependency ba = newDependency(b, a, IDependency.Origin.TYPE_TARGET_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b, c), List.of(abProfile, ac, ba, abCode));

        assertEquals(List.of(abProfile, abCode), graph.getDependencies(a));
    }

    @Test
    public void getDependenciesForNodeWithoutOutgoingDependenciesReturnsEmptyList() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        assertTrue(graph.getDependencies(b).isEmpty());
    }

    @Test
    public void getDependenciesForNodeOutsideTheGraphReturnsEmptyList() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode unknown = newNode("https://example.org/unknown");
        final DependencyGraph graph = new DependencyGraph(List.of(a), List.of());

        assertTrue(graph.getDependencies(unknown).isEmpty());
    }

    @Test
    public void getDependenciesForNodeUsesIdentityInsteadOfEquality() {
        final IDependencyNode first = newNode("https://example.org/same-uri");
        final IDependencyNode second = newNode("https://example.org/same-uri");
        final IDependency dep = newDependency(first, second, IDependency.Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(List.of(first, second), List.of(dep));

        assertEquals(List.of(dep), graph.getDependencies(first));
        assertTrue(graph.getDependencies(second).isEmpty());
    }

    @Test
    public void getDependenciesForNodeIsServedFromCache() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        assertSame(graph.getDependencies(a), graph.getDependencies(a));
    }

    // ------------------------------------------------------------------------
    // getDependents(IDependencyNode)
    // ------------------------------------------------------------------------

    @Test
    public void getDependentsForNodeReturnsOnlyIncomingDependencies() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");
        final IDependency ba = newDependency(b, a, IDependency.Origin.TYPE_CODE);
        final IDependency ca = newDependency(c, a, IDependency.Origin.COMPOSE_CODE_SYSTEM);
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b, c), List.of(ab, ba, ca));

        assertEquals(List.of(ba, ca), graph.getDependents(a));
    }

    @Test
    public void getDependentsForRootNodeReturnsEmptyList() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        assertTrue(graph.getDependents(b).isEmpty());
    }

    @Test
    public void getDependentsForNodeOutsideTheGraphReturnsEmptyList() {
        final DependencyGraph graph = new DependencyGraph(
                List.of(newNode("https://example.org/a")), List.of());

        assertTrue(graph.getDependents(newNode("https://example.org/unknown")).isEmpty());
    }

    @Test
    public void getDependentsForNodeIsServedFromCache() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        assertSame(graph.getDependents(b), graph.getDependents(b));
    }

    // ------------------------------------------------------------------------
    // getDependentOrigins(IDependencyNode)
    // ------------------------------------------------------------------------

    @Test
    public void getDependentOriginsCollectsDistinctOrigins() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency profile = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);
        final IDependency code = newDependency(a, b, IDependency.Origin.TYPE_CODE);
        final IDependency duplicate = newDependency(a, b, IDependency.Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(profile, code, duplicate));

        final ImmutableSet<IDependency.Origin> origins = graph.getDependentOrigins(b);

        assertThat(origins, Matchers.contains(IDependency.Origin.TYPE_CODE, IDependency.Origin.TYPE_PROFILE));
    }

    @Test
    public void getDependentOriginsIsEmptyForNodeWithoutDependents() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_PROFILE)));

        assertTrue(graph.getDependentOrigins(b).isEmpty());
    }

    @Test
    public void getDependentOriginsForNodeOutsideTheGraphIsEmpty() {
        final DependencyGraph graph = new DependencyGraph(
                List.of(newNode("https://example.org/a")), List.of());

        assertTrue(graph.getDependentOrigins(newNode("https://example.org/unknown")).isEmpty());
    }

    @Test
    public void getDependentOriginsIsServedFromCache() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b), List.of(newDependency(a, b, IDependency.Origin.TYPE_CODE)));

        assertSame(graph.getDependentOrigins(b), graph.getDependentOrigins(b));
    }

    // ------------------------------------------------------------------------
    // getOrderedNodeList()
    // ------------------------------------------------------------------------

    @Test
    public void getOrderedNodeListPlacesDependenciesBeforeTheirDependents() {
        final IDependencyNode patient = newNode("https://example.org/patient");
        final IDependencyNode encounter = newNode("https://example.org/encounter");
        final IDependencyNode observation = newNode("https://example.org/observation");
        final IDependency obsToEnc = newDependency(observation, encounter, IDependency.Origin.TYPE_PROFILE);
        final IDependency encToPatient = newDependency(encounter, patient, IDependency.Origin.BASE_DEFINITION);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, encounter, observation), List.of(obsToEnc, encToPatient));

        assertEquals(List.of(patient, encounter, observation), graph.getOrderedNodeList());
    }

    @Test
    public void getOrderedNodeListOnEmptyGraphReturnsEmptyList() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertNotNull(graph.getOrderedNodeList());
        assertTrue(graph.getOrderedNodeList().isEmpty());
    }

    @Test
    public void getOrderedNodeListKeepsInsertionOrderForIndependentNodes() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");

        final DependencyGraph graph = new DependencyGraph(List.of(a, b, c), List.of());

        assertEquals(List.of(a, b, c), graph.getOrderedNodeList());
    }

    @Test
    public void getOrderedNodeListResolvesDiamondDependencies() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");
        final IDependencyNode d = newNode("https://example.org/d");
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);
        final IDependency ac = newDependency(a, c, IDependency.Origin.TYPE_CODE);
        final IDependency bd = newDependency(b, d, IDependency.Origin.BASE_DEFINITION);
        final IDependency cd = newDependency(c, d, IDependency.Origin.BINDING_VALUE_SET);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b, c, d), List.of(ab, ac, bd, cd));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(4, ordered.size());
        assertEquals(List.of(d, b, c, a), ordered);
    }

    @Test
    public void getOrderedNodeListContainsEachNodeExactlyOnce() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode c = newNode("https://example.org/c");
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);
        final IDependency bc = newDependency(b, c, IDependency.Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b, c), List.of(ab, bc));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();
        assertEquals(3, ordered.size());
        assertThat(ordered, Matchers.containsInAnyOrder(a, b, c));
    }

    @Test
    public void getOrderedNodeListThrowsForCyclicGraph() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_CODE);
        final IDependency ba = newDependency(b, a, IDependency.Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b), List.of(ab, ba));

        final IllegalStateException e = expectThrows(IllegalStateException.class, graph::getOrderedNodeList);
        assertThat(e.getMessage(), Matchers.containsString("acyclic"));
    }

    @Test
    public void getOrderedNodeListThrowsAgainAfterCyclicFailure() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_CODE);
        final IDependency ba = newDependency(b, a, IDependency.Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b), List.of(ab, ba));

        expectThrows(IllegalStateException.class, graph::getOrderedNodeList);
        expectThrows(IllegalStateException.class, graph::getOrderedNodeList);
    }

    @Test
    public void getOrderedNodeListThrowsForSelfReferencingNode() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency selfReference = newDependency(a, a, IDependency.Origin.TYPE_CODE);
        final IDependency ab = newDependency(a, b, IDependency.Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b), List.of(selfReference, ab));

        expectThrows(IllegalStateException.class, graph::getOrderedNodeList);
    }

    // ------------------------------------------------------------------------
    // constructor consistency checks
    // ------------------------------------------------------------------------

    @Test
    public void constructorAcceptsValidFallbackReferences() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode fallback = newNode("https://example.org/fallback");
        final IDependency dep = newDependency(a, b, IDependency.Origin.TYPE_PROFILE,
                Optional.of(fallback));

        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b, fallback), List.of(dep));

        assertEquals(3, graph.getNodes().size());
        assertEquals(List.of(dep), graph.getDependencies());
    }

    @Test
    public void constructorRejectsDependencyNodeMissingFromNodeList() {
        final IDependencyNode known = newNode("https://example.org/known");
        final IDependencyNode unknown = newNode("https://example.org/unknown");
        final IDependency dep = newDependency(known, unknown, IDependency.Origin.TYPE_CODE);

        final IllegalStateException e = expectThrows(IllegalStateException.class,
                () -> new DependencyGraph(List.of(known), List.of(dep)));

        assertThat(e.getMessage(),
                Matchers.containsString("dependency node that is not in the node list"));
    }

    @Test
    public void constructorRejectsDependentNodeMissingFromNodeList() {
        final IDependencyNode known = newNode("https://example.org/known");
        final IDependencyNode unknown = newNode("https://example.org/unknown");
        final IDependency dep = newDependency(unknown, known, IDependency.Origin.TYPE_CODE);

        final IllegalStateException e = expectThrows(IllegalStateException.class,
                () -> new DependencyGraph(List.of(known), List.of(dep)));

        assertThat(e.getMessage(),
                Matchers.containsString("dependent node that is not in the node list"));
    }

    @Test
    public void constructorRejectsFallbackNodeMissingFromNodeList() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependencyNode unknownFallback = newNode("https://example.org/unknown");
        final IDependency dep = newDependency(a, b, IDependency.Origin.TYPE_PROFILE,
                Optional.of(unknownFallback));

        final IllegalStateException e = expectThrows(IllegalStateException.class,
                () -> new DependencyGraph(List.of(a, b), List.of(dep)));

        assertThat(e.getMessage(),
                Matchers.containsString("fallback node that is not in the node list"));
    }

    @Test
    public void constructorRejectsNullNodeCollection() {
        expectThrows(NullPointerException.class, () -> new DependencyGraph(null, List.of()));
    }

    @Test
    public void constructorRejectsNullDependencyCollection() {
        expectThrows(NullPointerException.class,
                () -> new DependencyGraph(List.of(newNode("https://example.org/a")), null));
    }

    // ------------------------------------------------------------------------
    // value semantics (Lombok @EqualsAndHashCode)
    // ------------------------------------------------------------------------

    @Test
    public void graphsHavingTheSameContentAreEqual() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency dep = newDependency(a, b, IDependency.Origin.TYPE_CODE);

        final DependencyGraph first = new DependencyGraph(List.of(a, b), List.of(dep));
        final DependencyGraph second = new DependencyGraph(List.of(a, b), List.of(dep));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first, first);
    }

    @Test
    public void graphsHavingDifferentContentAreNotEqual() {
        final IDependencyNode a = newNode("https://example.org/a");
        final IDependencyNode b = newNode("https://example.org/b");
        final IDependency dep = newDependency(a, b, IDependency.Origin.TYPE_CODE);

        final DependencyGraph first = new DependencyGraph(List.of(a, b), List.of(dep));
        final DependencyGraph second = new DependencyGraph(List.of(a), List.of());

        assertNotEquals(first, second);
        assertNotEquals(first, null);
    }
}
