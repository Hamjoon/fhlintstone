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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link DependencyGraph}.
 */
public class DependencyGraphTest {

    private static final URI PATIENT_URI = URI
            .create("https://example.org/fhir/StructureDefinition/Patient");
    private static final URI OBSERVATION_URI = URI
            .create("https://example.org/fhir/StructureDefinition/Observation");
    private static final URI COMPOSITION_URI = URI
            .create("https://example.org/fhir/StructureDefinition/Composition");
    private static final URI CODESYSTEM_URI = URI
            .create("https://example.org/fhir/CodeSystem/administrative-gender");
    private static final URI VALUESET_URI = URI
            .create("https://example.org/fhir/ValueSet/administrative-gender");
    private static final URI UNKNOWN_URI = URI
            .create("https://example.org/fhir/StructureDefinition/DoesNotExist");

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private static IDependencyNode newNode(final URI resourceURI) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(resourceURI);
        return node;
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency) {
        return newDependency(dependent, dependency, Origin.TYPE_CODE, Optional.empty());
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

    private static int indexOfNode(final List<IDependencyNode> nodes,
            final IDependencyNode node) {
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i) == node) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------
    // construction / accessors
    // ------------------------------------------------------------------

    @Test
    public void testEmptyGraph() {
        final DependencyGraph graph = new DependencyGraph(List.of(), List.of());

        assertThat(graph.getNodes(), is(notNullValue()));
        assertEquals(0, graph.getNodes().size());
        assertThat(graph.getDependencies(), is(notNullValue()));
        assertEquals(0, graph.getDependencies().size());
        assertEquals(0, graph.getOrderedNodeList().size());
        assertThat(graph.getNode(PATIENT_URI), is(Optional.empty()));
    }

    @Test
    public void testGetNodesReturnsAllGivenNodesInGivenOrder() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem), List.of());

        assertThat(graph.getNodes(), is(ImmutableList.of(patient, observation, codeSystem)));
        assertEquals(3, graph.getNodes().size());
    }

    @Test
    public void testGetDependenciesReturnsAllGivenDependencies() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);

        final IDependency first = newDependency(observation, codeSystem);
        final IDependency second = newDependency(observation, patient);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem), List.of(first, second));

        assertThat(graph.getDependencies(), is(ImmutableList.of(first, second)));
    }

    @Test
    public void testReturnedCollectionsAreUnmodifiable() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dependency = newDependency(observation, patient);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(dependency));

        try {
            graph.getNodes().add(newNode(UNKNOWN_URI));
            fail("Expected UnsupportedOperationException for the node list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            graph.getDependencies().add(dependency);
            fail("Expected UnsupportedOperationException for the dependency list");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // getNode
    // ------------------------------------------------------------------

    @Test
    public void testGetNodeReturnsNodeForKnownResourceURI() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertThat(graph.getNode(PATIENT_URI), is(Optional.of(patient)));
    }

    @Test
    public void testGetNodeReturnsEmptyOptionalForUnknownResourceURI() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertThat(graph.getNode(UNKNOWN_URI), is(Optional.empty()));
        assertThat(graph.getNode(VALUESET_URI), is(Optional.empty()));
    }

    @Test
    public void testGetNodeReturnsCorrectNodeForMultiNodeGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);
        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem), List.of());

        assertThat(graph.getNode(PATIENT_URI), is(Optional.of(patient)));
        assertThat(graph.getNode(OBSERVATION_URI), is(Optional.of(observation)));
        assertThat(graph.getNode(CODESYSTEM_URI), is(Optional.of(codeSystem)));
    }

    @Test
    public void testGetNodeThrowsExceptionIfMultipleNodesShareOneResourceURI() {
        final IDependencyNode firstPatient = newNode(PATIENT_URI);
        final IDependencyNode secondPatient = newNode(PATIENT_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(firstPatient, secondPatient),
                List.of());

        try {
            graph.getNode(PATIENT_URI);
            fail("Expected IllegalStateException for duplicated resource URIs");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("Multiple dependencyNodes found"));
        }
    }

    // ------------------------------------------------------------------
    // consistency checks performed by the constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorRejectsDependencyNodeNotPartOfTheGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode unknownNode = newNode(OBSERVATION_URI);

        final IDependency dependency = newDependency(patient, unknownNode);

        try {
            new DependencyGraph(List.of(patient), List.of(dependency));
            fail("Expected IllegalStateException for an unknown dependency node");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage()
                    .contains("contains dependency node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorRejectsDependentNodeNotPartOfTheGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode unknownDependent = newNode(OBSERVATION_URI);

        final IDependency dependency = newDependency(unknownDependent, patient);

        try {
            new DependencyGraph(List.of(patient), List.of(dependency));
            fail("Expected IllegalStateException for an unknown dependent node");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage()
                    .contains("contains dependent node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorRejectsFallbackNodeNotPartOfTheGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode unknownFallback = newNode(CODESYSTEM_URI);

        final IDependency dependency = newDependency(observation, patient,
                Origin.COMPOSE_CODE_SYSTEM, Optional.of(unknownFallback));

        try {
            new DependencyGraph(List.of(patient, observation), List.of(dependency));
            fail("Expected IllegalStateException for an unknown fallback node");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage()
                    .contains("contains fallback node that is not in the node list"));
        }
    }

    @Test
    public void testConstructorAcceptsFallbackNodePartOfTheGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode fallback = newNode(CODESYSTEM_URI);

        final IDependency dependency = newDependency(observation, patient,
                Origin.COMPOSE_CODE_SYSTEM, Optional.of(fallback));

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, fallback), List.of(dependency));

        assertEquals(3, graph.getNodes().size());
        assertThat(graph.getDependencies(), is(ImmutableList.of(dependency)));
        assertThat(graph.getNode(CODESYSTEM_URI), is(Optional.of(fallback)));
    }

    // ------------------------------------------------------------------
    // getDependencies(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependenciesForNodeReturnsOnlyDependenciesOfThisNode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);

        final IDependency observationToPatient = newDependency(observation, patient);
        final IDependency observationToCodeSystem = newDependency(observation, codeSystem,
                Origin.COMPOSE_CODE_SYSTEM, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem),
                List.of(observationToPatient, observationToCodeSystem));

        assertThat(graph.getDependencies(observation),
                is(ImmutableList.of(observationToPatient, observationToCodeSystem)));
    }

    @Test
    public void testGetDependenciesForNodeWithoutDependenciesIsEmpty() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final IDependency observationToPatient = newDependency(observation, patient);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(observationToPatient));

        assertTrue(graph.getDependencies(patient).isEmpty());
        assertEquals(0, graph.getDependencies(patient).size());
    }

    @Test
    public void testGetDependenciesForNodeOutsideOfTheGraphIsEmpty() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        assertTrue(graph.getDependencies(newNode(UNKNOWN_URI)).isEmpty());
    }

    @Test
    public void testGetDependenciesForNodeIsMemoized() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dependency = newDependency(observation, patient);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(dependency));

        final ImmutableList<IDependency> first = graph.getDependencies(observation);
        final ImmutableList<IDependency> second = graph.getDependencies(observation);

        assertSame(first, second);
    }

    // ------------------------------------------------------------------
    // getDependents(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependentsForNodeReturnsOnlyDependentsOfThisNode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode composition = newNode(COMPOSITION_URI);

        final IDependency observationToPatient = newDependency(observation, patient);
        final IDependency compositionToPatient = newDependency(composition, patient,
                Origin.TYPE_PROFILE, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, composition),
                List.of(observationToPatient, compositionToPatient));

        assertThat(graph.getDependents(patient),
                is(ImmutableList.of(observationToPatient, compositionToPatient)));
    }

    @Test
    public void testGetDependentsForNodeWithoutDependentsIsEmpty() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        assertTrue(graph.getDependents(observation).isEmpty());
    }

    @Test
    public void testGetDependentsForSelfReferencingNode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependency selfReference = newDependency(patient, patient);

        final DependencyGraph graph = new DependencyGraph(List.of(patient),
                List.of(selfReference));

        assertThat(graph.getDependencies(patient), is(ImmutableList.of(selfReference)));
        assertThat(graph.getDependents(patient), is(ImmutableList.of(selfReference)));
    }

    @Test
    public void testGetDependentsForNodeIsMemoized() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        assertSame(graph.getDependents(patient), graph.getDependents(patient));
    }

    // ------------------------------------------------------------------
    // getDependentOrigins(IDependencyNode)
    // ------------------------------------------------------------------

    @Test
    public void testGetDependentOriginsReturnsAllDistinctOrigins() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode composition = newNode(COMPOSITION_URI);

        final IDependency observationToPatient = newDependency(observation, patient,
                Origin.TYPE_CODE, Optional.empty());
        final IDependency compositionToPatient = newDependency(composition, patient,
                Origin.TYPE_PROFILE, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, composition),
                List.of(observationToPatient, compositionToPatient));

        assertThat(graph.getDependentOrigins(patient),
                is(ImmutableSet.of(Origin.TYPE_CODE, Origin.TYPE_PROFILE)));
    }

    @Test
    public void testGetDependentOriginsRemovesDuplicates() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode composition = newNode(COMPOSITION_URI);

        final IDependency observationToPatient = newDependency(observation, patient,
                Origin.TYPE_CODE, Optional.empty());
        final IDependency compositionToPatient = newDependency(composition, patient,
                Origin.TYPE_CODE, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, composition),
                List.of(observationToPatient, compositionToPatient));

        assertThat(graph.getDependentOrigins(patient),
                is(ImmutableSet.of(Origin.TYPE_CODE)));
        assertEquals(1, graph.getDependentOrigins(patient).size());
    }

    @Test
    public void testGetDependentOriginsForNodeWithoutDependentsIsEmpty() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        assertTrue(graph.getDependentOrigins(observation).isEmpty());
    }

    @Test
    public void testGetDependentOriginsForNodeIsMemoized() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        assertSame(graph.getDependentOrigins(patient), graph.getDependentOrigins(patient));
    }

    // ------------------------------------------------------------------
    // getOrderedNodeList
    // ------------------------------------------------------------------

    @Test
    public void testGetOrderedNodeListForChainPlacesDependenciesFirst() {
        final IDependencyNode composition = newNode(COMPOSITION_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);

        final IDependency compositionToObservation = newDependency(composition, observation,
                Origin.TYPE_PROFILE, Optional.empty());
        final IDependency observationToPatient = newDependency(observation, patient,
                Origin.TYPE_CODE, Optional.empty());
        final IDependency patientToCodeSystem = newDependency(patient, codeSystem,
                Origin.COMPOSE_CODE_SYSTEM, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(composition, observation, patient, codeSystem),
                List.of(compositionToObservation, observationToPatient, patientToCodeSystem));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(4, ordered.size());
        assertTrue("codeSystem must precede patient",
                indexOfNode(ordered, codeSystem) < indexOfNode(ordered, patient));
        assertTrue("patient must precede observation",
                indexOfNode(ordered, patient) < indexOfNode(ordered, observation));
        assertTrue("observation must precede composition",
                indexOfNode(ordered, observation) < indexOfNode(ordered, composition));
    }

    @Test
    public void testGetOrderedNodeListForIndependentNodesKeepsAllNodes() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem), List.of());

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertThat(ordered, is(ImmutableList.of(patient, observation, codeSystem)));
    }

    @Test
    public void testGetOrderedNodeListForDiamondStructure() {
        final IDependencyNode root = newNode(COMPOSITION_URI);
        final IDependencyNode left = newNode(PATIENT_URI);
        final IDependencyNode right = newNode(OBSERVATION_URI);
        final IDependencyNode shared = newNode(CODESYSTEM_URI);

        final IDependency rootToLeft = newDependency(root, left, Origin.TYPE_PROFILE,
                Optional.empty());
        final IDependency rootToRight = newDependency(root, right, Origin.TYPE_PROFILE,
                Optional.empty());
        final IDependency leftToShared = newDependency(left, shared, Origin.TYPE_CODE,
                Optional.empty());
        final IDependency rightToShared = newDependency(right, shared, Origin.TYPE_CODE,
                Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(root, left, right, shared),
                List.of(rootToLeft, rootToRight, leftToShared, rightToShared));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(4, ordered.size());
        assertTrue("shared must precede left",
                indexOfNode(ordered, shared) < indexOfNode(ordered, left));
        assertTrue("shared must precede right",
                indexOfNode(ordered, shared) < indexOfNode(ordered, right));
        assertTrue("left must precede root",
                indexOfNode(ordered, left) < indexOfNode(ordered, root));
        assertTrue("right must precede root",
                indexOfNode(ordered, right) < indexOfNode(ordered, root));
    }

    @Test
    public void testGetOrderedNodeListContainsEveryNodeExactlyOnce() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode codeSystem = newNode(CODESYSTEM_URI);
        final IDependencyNode valueSet = newNode(VALUESET_URI);

        final IDependency observationToPatient = newDependency(observation, patient);
        final IDependency patientToCodeSystem = newDependency(patient, codeSystem,
                Origin.COMPOSE_CODE_SYSTEM, Optional.empty());
        final IDependency codeSystemToValueSet = newDependency(codeSystem, valueSet,
                Origin.COMPOSE_VALUE_SET, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(patient, observation, codeSystem, valueSet),
                List.of(observationToPatient, patientToCodeSystem, codeSystemToValueSet));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(4, ordered.size());
        assertEquals(4,
                ImmutableSet.copyOf(ordered).size());
        assertTrue(indexOfNode(ordered, valueSet) < indexOfNode(ordered, codeSystem));
        assertTrue(indexOfNode(ordered, codeSystem) < indexOfNode(ordered, patient));
        assertTrue(indexOfNode(ordered, patient) < indexOfNode(ordered, observation));
    }

    @Test
    public void testGetOrderedNodeListIsMemoized() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));

        final ImmutableList<IDependencyNode> first = graph.getOrderedNodeList();
        final ImmutableList<IDependencyNode> second = graph.getOrderedNodeList();

        assertSame(first, second);
    }

    @Test
    public void testGetOrderedNodeListThrowsExceptionForCyclicGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final IDependency patientToObservation = newDependency(patient, observation,
                Origin.TYPE_CODE, Optional.empty());
        final IDependency observationToPatient = newDependency(observation, patient,
                Origin.TYPE_CODE, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(List.of(patient, observation),
                List.of(patientToObservation, observationToPatient));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException for a cyclic dependency graph");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("Unable to resolve any more dependencies"));
        }
    }

    @Test
    public void testGetOrderedNodeListThrowsExceptionForSelfReferencingNode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependency selfReference = newDependency(patient, patient,
                Origin.TYPE_CODE, Optional.empty());

        final DependencyGraph graph = new DependencyGraph(List.of(patient),
                List.of(selfReference));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException for a self referencing node");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("Unable to resolve any more dependencies"));
        }
    }

    @Test
    public void testGetOrderedNodeListThrowsExceptionForPartiallyCyclicGraph() {
        // the first two nodes are resolvable, the last three form a cycle
        final IDependencyNode independent = newNode(CODESYSTEM_URI);
        final IDependencyNode nodeA = newNode(PATIENT_URI);
        final IDependencyNode nodeB = newNode(OBSERVATION_URI);
        final IDependencyNode nodeC = newNode(COMPOSITION_URI);

        final IDependency independentToA = newDependency(independent, nodeA,
                Origin.TYPE_CODE, Optional.empty());
        final IDependency aToB = newDependency(nodeA, nodeB, Origin.TYPE_CODE,
                Optional.empty());
        final IDependency bToC = newDependency(nodeB, nodeC, Origin.TYPE_CODE,
                Optional.empty());
        final IDependency cToB = newDependency(nodeC, nodeB, Origin.TYPE_CODE,
                Optional.empty());

        final DependencyGraph graph = new DependencyGraph(
                List.of(independent, nodeA, nodeB, nodeC),
                List.of(independentToA, aToB, bToC, cToB));

        try {
            graph.getOrderedNodeList();
            fail("Expected IllegalStateException for a partially cyclic dependency graph");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().contains("Unable to resolve any more dependencies"));
        }
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeForIdenticalGraphs() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dependency = newDependency(observation, patient);

        final DependencyGraph graph1 = new DependencyGraph(List.of(patient, observation),
                List.of(dependency));
        final DependencyGraph graph2 = new DependencyGraph(List.of(patient, observation),
                List.of(dependency));

        assertEquals(graph1, graph1);
        assertEquals(graph1, graph2);
        assertEquals(graph2, graph1);
        assertEquals(graph1.hashCode(), graph2.hashCode());
        assertThat(graph1, is(notNullValue()));
    }

    @Test
    public void testEqualsIgnoresTheOrderOfNodesAndDependencies() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dependency = newDependency(observation, patient);

        final DependencyGraph graph1 = new DependencyGraph(List.of(patient, observation),
                List.of(dependency));
        final DependencyGraph graph2 = new DependencyGraph(List.of(observation, patient),
                List.of(dependency));

        assertEquals(graph1, graph2);
        assertEquals(graph1.hashCode(), graph2.hashCode());
    }

    @Test
    public void testNotEqualsForDifferentNodes() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode other = newNode(OBSERVATION_URI);

        final DependencyGraph graph1 = new DependencyGraph(List.of(patient, observation),
                List.of());
        final DependencyGraph graph2 = new DependencyGraph(List.of(patient, other),
                List.of());

        assertNotEquals(graph1, graph2);
    }

    @Test
    public void testNotEqualsForDifferentDependencies() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);

        final DependencyGraph graph1 = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(observation, patient)));
        final DependencyGraph graph2 = new DependencyGraph(List.of(patient, observation),
                List.of(newDependency(patient, observation)));

        assertNotEquals(graph1, graph2);
    }

    @Test
    public void testNotEqualsForDifferentObjectTypes() {
        final IDependencyNode patient = newNode(PATIENT_URI);

        final DependencyGraph graph = new DependencyGraph(List.of(patient), List.of());

        assertNotEquals(graph, "not a dependency graph");
        assertNotEquals(graph, null);
    }
}
###Test END##**Test START**

