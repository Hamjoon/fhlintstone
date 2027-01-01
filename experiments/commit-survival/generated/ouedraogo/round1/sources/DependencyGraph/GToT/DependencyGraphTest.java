package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link DependencyGraph}.
 *
 * <p>The class under test is {@code final} and its only constructor is package private, therefore this
 * test lives in the very same package and builds real graph instances. The library interfaces
 * {@link IDependencyNode} and {@link IDependency} have no public factory in the tested API, hence minimal
 * stubs are created with Mockito. The production code identifies nodes by reference ({@code ==} and
 * {@code List.contains}), so the stubs are always reused as the very same instances.</p>
 */
public class DependencyGraphTest {

    private static final String BASE_URI = "http://hl7.org/fhir/StructureDefinition/";

    // ------------------------------------------------------------------
    // fixtures
    // ------------------------------------------------------------------

    private static URI uriOf(final String name) {
        return URI.create(BASE_URI + name);
    }

    private static IDependencyNode node(final String name) {
        final IDependencyNode result = Mockito.mock(IDependencyNode.class);
        Mockito.when(result.getResourceURI()).thenReturn(uriOf(name));
        return result;
    }

    private static IDependency dependency(final IDependencyNode dependentNode,
            final IDependencyNode dependencyNode) {
        return dependency(dependentNode, dependencyNode, IDependency.Origin.TYPE_PROFILE, Optional.empty());
    }

    private static IDependency dependency(final IDependencyNode dependentNode,
            final IDependencyNode dependencyNode,
            final IDependency.Origin origin,
            final Optional<IDependencyNode> fallback) {
        final IDependency result = Mockito.mock(IDependency.class);
        Mockito.when(result.getDependent()).thenReturn(dependentNode);
        Mockito.when(result.getDependency()).thenReturn(dependencyNode);
        Mockito.when(result.getOrigin()).thenReturn(origin);
        Mockito.when(result.getFallback()).thenReturn(fallback);
        return result;
    }

    /**
     * A small but realistic graph: observation --> structureDefinition --> patient.
     */
    private static final class StandardGraph {
        private final IDependencyNode patient = node("Patient");
        private final IDependencyNode structureDefinition = node("StructureDefinition");
        private final IDependencyNode observation = node("Observation");
        private final IDependency structureDefinitionToPatient = dependency(structureDefinition, patient);
        private final IDependency observationToStructureDefinition = dependency(observation, structureDefinition);
        private final DependencyGraph graph = new DependencyGraph(
                List.of(patient, structureDefinition, observation),
                List.of(structureDefinitionToPatient, observationToStructureDefinition));
    }

    // ------------------------------------------------------------------
    // constructor / checkConsistency()
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWithEmptyInputsCreatesEmptyGraph() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getDependencies().isEmpty());
        assertTrue(graph.getOrderedNodeList().isEmpty());
        assertFalse(graph.getNode(uriOf("Anything")).isPresent());
    }

    @Test
    public void testConstructorRejectsDependencyNodeMissingFromNodeList() {
        final IDependencyNode known = node("Known");
        final IDependencyNode outsider = node("Outsider");

        try {
            new DependencyGraph(List.of(known), List.of(dependency(known, outsider)));
            fail("Expected IllegalStateException for a dependency node outside of the node list");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("contains dependency node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorRejectsDependentNodeMissingFromNodeList() {
        final IDependencyNode known = node("Known");
        final IDependencyNode outsider = node("Outsider");

        try {
            new DependencyGraph(List.of(known), List.of(dependency(outsider, known)));
            fail("Expected IllegalStateException for a dependent node outside of the node list");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("contains dependent node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorRejectsFallbackNodeMissingFromNodeList() {
        final IDependencyNode dependent = node("Dependent");
        final IDependencyNode dependency = node("Dependency");
        final IDependencyNode outsider = node("Outsider");
        final IDependency broken = dependency(dependent, dependency, IDependency.Origin.TYPE_PROFILE,
                Optional.of(outsider));

        try {
            new DependencyGraph(List.of(dependent, dependency), List.of(broken));
            fail("Expected IllegalStateException for a fallback node outside of the node list");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("contains fallback node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorAcceptsFallbackInsideNodeList() {
        final IDependencyNode dependent = node("Dependent");
        final IDependencyNode dependency = node("Dependency");
        final IDependencyNode fallback = node("Fallback");
        final IDependency withFallback = dependency(dependent, dependency, IDependency.Origin.TYPE_PROFILE,
                Optional.of(fallback));

        final DependencyGraph graph =
                new DependencyGraph(List.of(dependent, dependency, fallback), List.of(withFallback));

        assertEquals(3, graph.getNodes().size());
        assertEquals(Optional.of(fallback), withFallback.getFallback());
    }

    @Test
    public void testConstructorCopiesGivenCollections() {
        final IDependencyNode a = node("A");
        final IDependencyNode b = node("B");
        final IDependency dep = dependency(b, a);

        final List<IDependencyNode> nodes = new ArrayList<>();
        nodes.add(a);
        nodes.add(b);
        final List<IDependency> dependencies = new ArrayList<>();
        dependencies.add(dep);

        final DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        nodes.clear();
        dependencies.clear();

        assertThat(graph.getNodes(), Matchers.contains(a, b));
        assertThat(graph.getDependencies(), Matchers.contains(dep));
    }

    // ------------------------------------------------------------------
    // getNodes()
    // ------------------------------------------------------------------

    @Test
    public void testGetNodesReturnsAllNodesInInsertionOrder() {
        final StandardGraph fixture = new StandardGraph();

        assertThat(fixture.graph.getNodes(),
                Matchers.contains(fixture.patient, fixture.structureDefinition, fixture.observation));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetNodesReturnsImmutableList() {
        final StandardGraph fixture = new StandardGraph();

        fixture.graph.getNodes().add(node("Additional"));
    }

    @Test
    public void testGraphImplementsIDependencyGraph() {
        final IDependencyGraph graph = new StandardGraph().graph;

        assertNotNull(graph.getNodes());
        assertNotNull(graph.getDependencies());
        assertNotNull(graph.getOrderedNodeList());
    }

    @Test
    public void testEqualityIsBasedOnNodesAndDependencies() {
        final IDependencyNode a = node("A");
        final IDependencyNode b = node("B");
        final IDependency dep = dependency(b, a);

        final DependencyGraph one = new DependencyGraph(List.of(a, b), List.of(dep));
        final DependencyGraph another = new DependencyGraph(List.of(a, b), List.of(dep));
        final DependencyGraph withoutDependencies = new DependencyGraph(List.of(a, b), List.of());

        assertEquals(one, another);
        assertEquals(one.hashCode(), another.hashCode());
        assertNotEquals(one, withoutDependencies);
    }

    // ------------------------------------------------------------------
    // getNode(URI)
    // ------------------------------------------------------------------

    @Test
    public void testGetNodeReturnsNodeForKnownResourceURI() {
        final StandardGraph fixture = new StandardGraph();

        final Optional<IDependencyNode> result = fixture.graph.getNode(uriOf("StructureDefinition"));

        assertTrue(result.isPresent());
        assertSame(fixture.structureDefinition, result.get());
    }

    @Test
    public void testGetNodeMatchesResourceURIbyValueNotIdentity() {
        final StandardGraph fixture = new StandardGraph();
        final URI equivalent = URI.create(BASE_URI + "Observation");
        assertNotSame(uriOf("Observation"), equivalent);

        final Optional<IDependencyNode> result = fixture.graph.getNode(equivalent);

        assertTrue(result.isPresent());
        assertSame(fixture.observation, result.get());
    }

    @Test
    public void testGetNodeReturnsEmptyOptionalForUnknownResourceURI() {
        final StandardGraph fixture = new StandardGraph();

        assertFalse(fixture.graph.getNode(uriOf("CodeSystem")).isPresent());
        assertFalse(fixture.graph.getNode(URI.create("https://example.org/no/such/resource")).isPresent());
    }

    @Test
    public void testGetNodeThrowsIfMultipleNodesShareAResourceURI() {
        final IDependencyNode first = node("Duplicated");
        final IDependencyNode second = node("Duplicated");
        final DependencyGraph graph = new DependencyGraph(List.of(first, second), List.of());

        try {
            graph.getNode(uriOf("Duplicated"));
            fail("Expected IllegalStateException for an ambiguous resource URI");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("Multiple dependencyNodes found"));
        }
    }

    @Test
    public void testGetNodeDeliversSameResultOnRepeatedCalls() {
        final StandardGraph fixture = new StandardGraph();

        final Optional<IDependencyNode> first = fixture.graph.getNode(uriOf("Patient"));
        final Optional<IDependencyNode> second = fixture.graph.getNode(uriOf("Patient"));

        assertEquals(first, second);
        assertSame(first.get(), second.get());
        assertFalse(fixture.graph.getNode(uriOf("Unknown")).isPresent());
    }

    // ------------------------------------------------------------------
    // getDependencies()
    // ------------------------------------------------------------------

    @Test
    public void testGetDependenciesReturnsAllDependencies() {
        final StandardGraph fixture = new StandardGraph();

        assertThat(fixture.graph.getDependencies(),
                Matchers.contains(fixture.structureDefinitionToPatient,
                        fixture.observationToStructureDefinition));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetDependenciesReturnsImmutableList() {
        final StandardGraph fixture = new StandardGraph();

        fixture.graph.getDependencies().add(fixture.observationToStructureDefinition);
    }

    // ------------------------------------------------------------------
    // getOrderedNodeList()
    // ------------------------------------------------------------------

    @Test
    public void testGetOrderedNodeListResolvesDependenciesBeforeDependents() {
        final IDependencyNode patient = node("Patient");
        final IDependencyNode structureDefinition = node("StructureDefinition");
        final IDependencyNode observation = node("Observation");

        // deliberately inserted in reverse topological order
        final DependencyGraph graph = new DependencyGraph(
                List.of(observation, structureDefinition, patient),
                List.of(dependency(observation, structureDefinition),
                        dependency(structureDefinition, patient)));

        assertThat(graph.getOrderedNodeList(),
                Matchers.contains(patient, structureDefinition, observation));
    }

    @Test
    public void testGetOrderedNodeListKeepsInsertionOrderWithoutDependencies() {
        final IDependencyNode a = node("A");
        final IDependencyNode b = node("B");
        final IDependencyNode c = node("C");
        final DependencyGraph graph = new DependencyGraph(List.of(a, b, c), List.of());

        assertThat(graph.getOrderedNodeList(), Matchers.contains(a, b, c));
    }

    @Test
    public void testGetOrderedNodeListHandlesDiamondDependencies() {
        final IDependencyNode patient = node("Patient");
        final IDependencyNode sd = node("StructureDefinition");
        final IDependencyNode sdB = node("StructureDefinitionB");
        final IDependencyNode sdC = node("StructureDefinitionC");
        final IDependencyNode observation = node("Observation");

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, sd, sdB, sdC, observation),
                List.of(dependency(sd, patient),
                        dependency(sdB, sd),
                        dependency(sdC, sd),
                        dependency(observation, sdB),
                        dependency(observation, sdC)));

        assertThat(graph.getOrderedNodeList(),
                Matchers.contains(patient, sd, sdB, sdC, observation));
        assertEquals(5, graph.getOrderedNodeList().size());
    }

    @Test
    public void testGetOrderedNodeListThrowsOnCyclicGraph() {
        final IDependencyNode a = node("A");
        final IDependencyNode b = node("B");
        final DependencyGraph graph = new DependencyGraph(List.of(a, b),
                List.of(dependency(a, b), dependency(b, a)));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException for a cyclic dependency graph");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("acyclic"));
        }
    }

    @Test
    public void testGetOrderedNodeListThrowsOnSelfReference() {
        final IDependencyNode a = node("A");
        final DependencyGraph graph = new DependencyGraph(List.of(a), List.of(dependency(a, a)));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException for a self referencing node");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("acyclic"));
        }
    }

    @Test
    public void testGetOrderedNodeListDeliversSameResultOnRepeatedCalls() {
        final StandardGraph fixture = new StandardGraph();

        assertEquals(fixture.graph.getOrderedNodeList(), fixture.graph.getOrderedNodeList());
        assertThat(fixture.graph.getOrderedNodeList(),
                Matchers.contains(fixture.patient, fixture.structureDefinition, fixture.observation));
    }

    // ------------------------------------------------------------------
    // getDependencies(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependenciesForNodeReturnsOnlyDependenciesOfThatNode() {
        final IDependencyNode observation = node("Observation");
        final IDependencyNode sdA = node("StructureDefinitionA");
        final IDependencyNode sdB = node("StructureDefinitionB");
        final IDependencyNode patient = node("Patient");

        final IDependency observationToSdA = dependency(observation, sdA);
        final IDependency observationToSdB = dependency(observation, sdB);
        final IDependency sdAToPatient = dependency(sdA, patient);

        final DependencyGraph graph = new DependencyGraph(List.of(observation, sdA, sdB, patient),
                List.of(sdAToPatient, observationToSdA, observationToSdB));

        assertThat(graph.getDependencies(observation), Matchers.contains(observationToSdA, observationToSdB));
        assertThat(graph.getDependencies(sdA), Matchers.contains(sdAToPatient));
    }

    @Test
    public void testGetDependenciesForNodeWithoutDependenciesIsEmpty() {
        final StandardGraph fixture = new StandardGraph();

        assertTrue(fixture.graph.getDependencies(fixture.patient).isEmpty());
    }

    @Test
    public void testGetDependenciesForNodeOutsideGraphIsEmpty() {
        final StandardGraph fixture = new StandardGraph();
        final IDependencyNode stranger = node("Stranger");

        assertTrue(fixture.graph.getDependencies(stranger).isEmpty());
    }

    @Test
    public void testGetDependenciesForNodeIsCached() {
        final StandardGraph fixture = new StandardGraph();

        final var first = fixture.graph.getDependencies(fixture.observation);
        final var second = fixture.graph.getDependencies(fixture.observation);

        assertSame(first, second);
        assertThat(second, Matchers.contains(fixture.observationToStructureDefinition));
    }

    // ------------------------------------------------------------------
    // getDependents(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependentsForNodeReturnsDependenciesPointingToIt() {
        final StandardGraph fixture = new StandardGraph();

        assertThat(fixture.graph.getDependents(fixture.patient),
                Matchers.contains(fixture.structureDefinitionToPatient));
        assertThat(fixture.graph.getDependents(fixture.structureDefinition),
                Matchers.contains(fixture.observationToStructureDefinition));
    }

    @Test
    public void testGetDependentsForRootNodeIsEmpty() {
        final StandardGraph fixture = new StandardGraph();

        assertTrue(fixture.graph.getDependents(fixture.observation).isEmpty());
    }

    @Test
    public void testGetDependentsForNodeOutsideGraphIsEmpty() {
        final StandardGraph fixture = new StandardGraph();
        final IDependencyNode stranger = node("Stranger");

        assertTrue(fixture.graph.getDependents(stranger).isEmpty());
    }

    // ------------------------------------------------------------------
    // getDependentOrigins(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependentOriginsCollectsDistinctOrigins() {
        final IDependencyNode sd = node("StructureDefinition");
        final IDependencyNode observation1 = node("Observation1");
        final IDependencyNode observation2 = node("Observation2");
        final IDependencyNode valueSet = node("ValueSet");

        final IDependency profileDependent =
                dependency(observation1, sd, IDependency.Origin.TYPE_PROFILE, Optional.empty());
        final IDependency targetProfileDependent =
                dependency(observation2, sd, IDependency.Origin.TYPE_TARGET_PROFILE, Optional.empty());
        final IDependency bindingDependent =
                dependency(valueSet, sd, IDependency.Origin.BINDING_VALUE_SET, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(List.of(sd, observation1, observation2, valueSet),
                List.of(profileDependent, targetProfileDependent, bindingDependent));

        assertThat(graph.getDependentOrigins(sd), Matchers.containsInAnyOrder(
                IDependency.Origin.TYPE_PROFILE,
                IDependency.Origin.TYPE_TARGET_PROFILE,
                IDependency.Origin.BINDING_VALUE_SET));
    }

    @Test
    public void testGetDependentOriginsCollapsesDuplicateOrigins() {
        final IDependencyNode sd = node("StructureDefinition");
        final IDependencyNode observation1 = node("Observation1");
        final IDependencyNode observation2 = node("Observation2");

        final IDependency first =
                dependency(observation1, sd, IDependency.Origin.TYPE_CODE_SYSTEM_SUPPLEMENTS, Optional.empty());
        final IDependency second =
                dependency(observation2, sd, IDependency.Origin.TYPE_CODE_SYSTEM_SUPPLEMENTS, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(List.of(sd, observation1, observation2),
                List.of(first, second));

        assertEquals(1, graph.getDependentOrigins(sd).size());
        assertTrue(graph.getDependentOrigins(sd).contains(IDependency.Origin.TYPE_CODE_SYSTEM_SUPPLEMENTS));
    }

    @Test
    public void testGetDependentOriginsIsEmptyForNodeWithoutDependents() {
        final StandardGraph fixture = new StandardGraph();

        assertTrue(fixture.graph.getDependentOrigins(fixture.observation).isEmpty());
        assertTrue(fixture.graph.getDependentOrigins(node("Stranger")).isEmpty());
    }
}
