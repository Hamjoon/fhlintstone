package de.fhlintstone.fhir.dependencies;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import de.fhlintstone.fhir.dependencies.IDependency.Origin;

/**
 * Tests for {@link DependencyGraph}.
 */
public class DependencyGraphTest {

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static URI uri(final String name) {
        return URI.create("http://example.org/fhir/StructureDefinition/" + name);
    }

    private static IDependencyNode newNode(final String name) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(uri(name));
        return node;
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final Origin origin) {
        return newDependency(dependent, dependency, origin, Optional.empty());
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final Origin origin,
            final Optional<IDependencyNode> fallback) {
        final IDependency dep = Mockito.mock(IDependency.class);
        Mockito.when(dep.getDependent()).thenReturn(dependent);
        Mockito.when(dep.getDependency()).thenReturn(dependency);
        Mockito.when(dep.getOrigin()).thenReturn(origin);
        Mockito.when(dep.getFallback()).thenReturn(fallback);
        return dep;
    }

    private static void expectIllegalState(final Runnable runnable, final String expectedFragment) {
        try {
            runnable.run();
            fail("Expected an IllegalStateException");
        } catch (final IllegalStateException e) {
            if (expectedFragment != null) {
                assertTrue("Unexpected message: " + e.getMessage(),
                        e.getMessage() != null && e.getMessage().contains(expectedFragment));
            }
        }
    }

    // ------------------------------------------------------------------
    // getNodes()
    // ------------------------------------------------------------------

    @Test
    public void testGetNodesReturnsGivenNodesInOrder() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation), List.of());

        assertThat(graph.getNodes(), Matchers_contains(patient, observation));
    }

    @Test
    public void testGetNodesIsEmptyForEmptyGraph() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertThat(graph.getNodes(), org.hamcrest.Matchers.empty());
    }

    @Test
    public void testGetNodesIsDefensivelyCopiedAndImmutable() {
        final IDependencyNode patient = newNode("Patient");
        final List<IDependencyNode> mutableNodes = new ArrayList<>();
        mutableNodes.add(patient);

        final DependencyGraph graph = new DependencyGraph(mutableNodes, List.of());
        mutableNodes.clear();

        assertThat(graph.getNodes(), org.hamcrest.Matchers.hasSize(1));

        try {
            graph.getNodes().add(newNode("Other"));
            fail("Expected an UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getNode(URI)
    // ------------------------------------------------------------------

    @Test
    public void testGetNodeFindsNodeByResourceURI() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation), List.of());

        assertEquals(Optional.of(patient), graph.getNode(uri("Patient")));
        assertEquals(Optional.of(observation), graph.getNode(uri("Observation")));
    }

    @Test
    public void testGetNodeReturnsEmptyOptionalForUnknownURI() {
        final DependencyGraph graph = new DependencyGraph(List.of(newNode("Patient")), List.of());

        assertEquals(Optional.empty(), graph.getNode(uri("DoesNotExist")));
    }

    @Test
    public void testGetNodeReturnsEmptyOptionalForEmptyGraph() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertEquals(Optional.empty(), graph.getNode(uri("Patient")));
    }

    @Test
    public void testGetNodeThrowsIfMultipleNodesShareTheSameURI() {
        final IDependencyNode first = Mockito.mock(IDependencyNode.class);
        Mockito.when(first.getResourceURI()).thenReturn(uri("Patient"));
        final IDependencyNode second = Mockito.mock(IDependencyNode.class);
        Mockito.when(second.getResourceURI()).thenReturn(uri("Patient"));

        final DependencyGraph graph = new DependencyGraph(List.of(first, second), List.of());

        expectIllegalState(() -> graph.getNode(uri("Patient")),
                "Multiple dependencyNodes found for a single resource");
    }

    // ------------------------------------------------------------------
    // constructor consistency checks
    // ------------------------------------------------------------------

    @Test
    public void testConstructorRejectsDependencyNodeOutsideOfGraph() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode stranger = newNode("Stranger");

        final IDependency dep = newDependency(patient, stranger, Origin.TYPE_CODE);

        expectIllegalState(() -> new DependencyGraph(List.of(patient), List.of(dep)),
                "contains dependency node that is not in the node list");
    }

    @Test
    public void testConstructorRejectsDependentNodeOutsideOfGraph() {
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode stranger = newNode("Stranger");

        final IDependency dep = newDependency(stranger, observation, Origin.TYPE_CODE);

        expectIllegalState(() -> new DependencyGraph(List.of(observation), List.of(dep)),
                "contains dependent node that is not in the node list");
    }

    @Test
    public void testConstructorRejectsFallbackNodeOutsideOfGraph() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode stranger = newNode("Stranger");

        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE,
                Optional.of(stranger));

        expectIllegalState(() -> new DependencyGraph(List.of(patient, observation), List.of(dep)),
                "contains fallback node that is not in the node list");
    }

    @Test
    public void testConstructorAcceptsFallbackInsideOfGraph() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode fallback = newNode("Resource");

        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE,
                Optional.of(fallback));

        final DependencyGraph graph =
                new DependencyGraph(List.of(patient, observation, fallback), List.of(dep));

        assertThat(graph.getDependencies(), org.hamcrest.Matchers.contains(dep));
        assertEquals(Optional.of(fallback), dep.getFallback());
    }

    // ------------------------------------------------------------------
    // getDependencies() / getDependencies(node) / getDependents(node)
    // ------------------------------------------------------------------

    @Test
    public void testGetAllDependencies() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode encounter = newNode("Encounter");

        final IDependency patientToObservation =
                newDependency(patient, observation, Origin.TYPE_CODE);
        final IDependency patientToEncounter =
                newDependency(patient, encounter, Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, encounter),
                List.of(patientToObservation, patientToEncounter));

        assertThat(graph.getDependencies(),
                org.hamcrest.Matchers.contains(patientToObservation, patientToEncounter));
    }

    @Test
    public void testGetDependenciesFilteredByDependentNode() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode encounter = newNode("Encounter");

        final IDependency patientToObservation =
                newDependency(patient, observation, Origin.TYPE_CODE);
        final IDependency patientToEncounter =
                newDependency(patient, encounter, Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, encounter),
                List.of(patientToObservation, patientToEncounter));

        assertThat(graph.getDependencies(patient),
                org.hamcrest.Matchers.contains(patientToObservation, patientToEncounter));
        assertThat(graph.getDependencies(observation), org.hamcrest.Matchers.empty());
        assertThat(graph.getDependencies(encounter), org.hamcrest.Matchers.empty());
    }

    @Test
    public void testGetDependenciesForUnknownNodeIsEmpty() {
        final IDependencyNode patient = newNode("Patient");
        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertThat(graph.getDependencies(newNode("Unknown")), org.hamcrest.Matchers.empty());
    }

    @Test
    public void testGetDependentsFilteredByDependencyNode() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode encounter = newNode("Encounter");

        final IDependency patientToObservation =
                newDependency(patient, observation, Origin.BASE_DEFINITION);
        final IDependency patientToEncounter =
                newDependency(patient, encounter, Origin.TYPE_TARGET_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, encounter),
                List.of(patientToObservation, patientToEncounter));

        assertThat(graph.getDependents(patient), org.hamcrest.Matchers.empty());
        assertThat(graph.getDependents(observation),
                org.hamcrest.Matchers.contains(patientToObservation));
        assertThat(graph.getDependents(encounter),
                org.hamcrest.Matchers.contains(patientToEncounter));
    }

    @Test
    public void testDependencyLookupsAreCached() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation), List.of(dep));

        assertSame(graph.getDependencies(patient), graph.getDependencies(patient));
        assertSame(graph.getDependents(observation), graph.getDependents(observation));

        try {
            graph.getDependencies(patient).add(dep);
            fail("Expected an UnsupportedOperationException");
        } catch (final UnsupportedOperationException e) {
            // expected - the cached list is immutable
        }
    }

    // ------------------------------------------------------------------
    // getDependentOrigins(node)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependentOriginsCollectsAllOrigins() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode encounter = newNode("Encounter");

        final IDependency patientToObservation =
                newDependency(patient, observation, Origin.TYPE_CODE);
        final IDependency patientToEncounter =
                newDependency(patient, encounter, Origin.TYPE_PROFILE);
        final IDependency secondPatientToObservation =
                newDependency(patient, observation, Origin.BINDING_VALUE_SET);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, encounter),
                List.of(patientToObservation, patientToEncounter, secondPatientToObservation));

        assertThat(graph.getDependentOrigins(patient),
                org.hamcrest.Matchers.containsInAnyOrder(
                        Origin.TYPE_CODE, Origin.BINDING_VALUE_SET, Origin.TYPE_PROFILE));
        assertThat(graph.getDependentOrigins(observation), org.hamcrest.Matchers.empty());
    }

    @Test
    public void testGetDependentOriginsIsEmptyWithoutDependents() {
        final IDependencyNode patient = newNode("Patient");
        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertThat(graph.getDependentOrigins(patient),
                org.hamcrest.Matchers.equalTo(ImmutableSet.of()));
    }

    @Test
    public void testGetDependentOriginsForUnknownNodeIsEmpty() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertThat(graph.getDependentOrigins(newNode("Unknown")),
                org.hamcrest.Matchers.equalTo(ImmutableSet.of()));
    }

    // ------------------------------------------------------------------
    // getOrderedNodeList()
    // ------------------------------------------------------------------

    @Test
    public void testGetOrderedNodeListRespectsDependencyOrder() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependencyNode encounter = newNode("Encounter");

        final IDependency patientToObservation =
                newDependency(patient, observation, Origin.TYPE_CODE);
        final IDependency patientToEncounter =
                newDependency(patient, encounter, Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, encounter),
                List.of(patientToObservation, patientToEncounter));

        assertThat(graph.getOrderedNodeList(),
                org.hamcrest.Matchers.contains(observation, encounter, patient));
    }

    @Test
    public void testGetOrderedNodeListForLongerChain() {
        final IDependencyNode a = newNode("A");
        final IDependencyNode b = newNode("B");
        final IDependencyNode c = newNode("C");
        final IDependencyNode root = newNode("Root");

        final IDependency aToB = newDependency(a, b, Origin.TYPE_CODE);
        final IDependency bToC = newDependency(b, c, Origin.BASE_DEFINITION);
        final IDependency rootToA = newDependency(root, a, Origin.COMPOSE_CODE_SYSTEM);

        final DependencyGraph graph = new DependencyGraph(
                List.of(a, b, c, root), List.of(aToB, bToC, rootToA));

        assertThat(graph.getOrderedNodeList(),
                org.hamcrest.Matchers.contains(c, b, a, root));
    }

    @Test
    public void testGetOrderedNodeListForSingleNodeWithoutDependencies() {
        final IDependencyNode patient = newNode("Patient");
        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertThat(graph.getOrderedNodeList(), org.hamcrest.Matchers.contains(patient));
    }

    @Test
    public void testGetOrderedNodeListForEmptyGraph() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertThat(graph.getOrderedNodeList(), org.hamcrest.Matchers.empty());
    }

    @Test
    public void testGetOrderedNodeListIsMemoized() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation), List.of(dep));

        final ImmutableList<IDependencyNode> first = graph.getOrderedNodeList();
        final ImmutableList<IDependencyNode> second = graph.getOrderedNodeList();

        assertThat(first, org.hamcrest.Matchers.contains(observation, patient));
        assertThat(second, org.hamcrest.Matchers.sameInstance(first));
    }

    @Test
    public void testGetOrderedNodeListThrowsForCyclicGraph() {
        final IDependencyNode a = newNode("A");
        final IDependencyNode b = newNode("B");

        final IDependency aToB = newDependency(a, b, Origin.TYPE_CODE);
        final IDependency bToA = newDependency(b, a, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(a, b), List.of(aToB, bToA));

        expectIllegalState(graph::getOrderedNodeList, "is the dependency graph acyclic?");
    }

    @Test
    public void testGetOrderedNodeListThrowsForSelfReferencingNode() {
        final IDependencyNode a = newNode("A");
        final IDependency aToA = newDependency(a, a, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(List.of(a), List.of(aToA));

        expectIllegalState(graph::getOrderedNodeList, "is the dependency graph acyclic?");
    }

    @Test
    public void testGetOrderedNodeListThrowsOnlyForUnresolvablePartOfGraph() {
        final IDependencyNode free = newNode("Free");
        final IDependencyNode a = newNode("A");
        final IDependencyNode b = newNode("B");

        final IDependency aToB = newDependency(a, b, Origin.TYPE_CODE);
        final IDependency bToA = newDependency(b, a, Origin.TYPE_CODE);

        final DependencyGraph graph =
                new DependencyGraph(List.of(free, a, b), List.of(aToB, bToA));

        expectIllegalState(graph::getOrderedNodeList, "Unable to resolve any more dependencies");
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualityOfEquivalentGraphs() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE);

        final DependencyGraph first = new DependencyGraph(List.of(patient, observation), List.of(dep));
        final DependencyGraph second = new DependencyGraph(
                new ArrayList<>(List.of(patient, observation)), new ArrayList<>(List.of(dep)));

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testInequalityOfDifferentGraphs() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE);

        final DependencyGraph withDependency =
                new DependencyGraph(List.of(patient, observation), List.of(dep));
        final DependencyGraph withoutDependency =
                new DependencyGraph(List.of(patient, observation), List.of());
        final DependencyGraph otherNodes =
                new DependencyGraph(List.of(newNode("Other")), List.of());

        assertNotEquals(withDependency, withoutDependency);
        assertNotEquals(withDependency, otherNodes);
        assertNotEquals(withDependency, null);
        assertNotEquals(withDependency, "not a graph");
    }

    @Test
    public void testEqualityIsNotAffectedByLazyIndexes() {
        final IDependencyNode patient = newNode("Patient");
        final IDependencyNode observation = newNode("Observation");
        final IDependency dep = newDependency(patient, observation, Origin.TYPE_CODE);

        final DependencyGraph first = new DependencyGraph(List.of(patient, observation), List.of(dep));
        final DependencyGraph second = new DependencyGraph(List.of(patient, observation), List.of(dep));

        // force creation of the lazy indexes
        first.getNode(uri("Patient"));
        first.getOrderedNodeList();
        first.getDependencies(patient);
        first.getDependents(observation);
        first.getDependentOrigins(patient);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // ------------------------------------------------------------------
    // local helper avoiding ambiguous matcher imports
    // ------------------------------------------------------------------

    private static org.hamcrest.Matcher<List<IDependencyNode>> Matchers_contains(
            final IDependencyNode... expected) {
        return org.hamcrest.Matchers.contains(expected);
    }
}
