/*
 * Unit tests for {@link DependencyGraph}.
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link DependencyGraph}.
 *
 * <p>The graph under test is a plain value-like container, therefore real objects are built through
 * its package private constructor. The collaborators ({@link IDependencyNode} and {@link IDependency})
 * are minimal stand-ins created with Mockito so that identity based comparisons ({@code ==}) used by
 * the implementation behave deterministically.</p>
 */
public class DependencyGraphTest {

    private static final String PATIENT_URI = "http://example.org/fhir/StructureDefinition/Patient";
    private static final String OBSERVATION_URI = "http://example.org/fhir/StructureDefinition/Observation";
    private static final String CONDITION_URI = "http://example.org/fhir/StructureDefinition/Condition";
    private static final String DEVICE_URI = "http://example.org/fhir/StructureDefinition/Device";

    // ---------------------------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------------------------

    private static IDependencyNode newNode(final String uri) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(URI.create(uri));
        return node;
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final Origin origin) {
        return newDependency(dependent, dependency, origin, Optional.empty());
    }

    private static IDependency newDependency(final IDependencyNode dependent,
            final IDependencyNode dependency, final Origin origin, final Optional<IDependencyNode> fallback) {
        final IDependency dep = Mockito.mock(IDependency.class);
        Mockito.when(dep.getDependent()).thenReturn(dependent);
        Mockito.when(dep.getDependency()).thenReturn(dependency);
        Mockito.when(dep.getOrigin()).thenReturn(origin);
        Mockito.when(dep.getFallback()).thenReturn(fallback);
        return dep;
    }

    private static void assertThrowsIllegalState(final Runnable runnable, final String expectedFragment) {
        try {
            runnable.run();
            fail("Expected an IllegalStateException containing '" + expectedFragment + "'");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(expectedFragment));
        }
    }

    // ---------------------------------------------------------------------------------------------
    // constructor / checkConsistency()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorAcceptsConsistentGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(observation, patient, Origin.BASE_DEFINITION);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation), ImmutableList.of(dep));

        assertThat(graph.getNodes(), Matchers.contains(patient, observation));
        assertThat(graph.getDependencies(), Matchers.contains(dep));
    }

    @Test
    public void testConstructorAcceptsFallbackInsideGraphNodeList() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode device = newNode(DEVICE_URI);
        final IDependency dep = newDependency(observation, patient, Origin.BASE_DEFINITION,
                Optional.of(device));

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, device), ImmutableList.of(dep));

        assertEquals(1, graph.getDependencies().size());
        assertEquals(Optional.of(device), graph.getDependencies().get(0).getFallback());
    }

    @Test
    public void testConstructorRejectsDependencyNodeOutsideOfNodeList() {
        final IDependencyNode known = newNode(PATIENT_URI);
        final IDependencyNode unknown = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(known, unknown, Origin.TYPE_CODE);

        assertThrowsIllegalState(() -> new DependencyGraph(ImmutableList.of(known), ImmutableList.of(dep)),
                "contains dependency node that is not in the node list");
    }

    @Test
    public void testConstructorRejectsDependentNodeOutsideOfNodeList() {
        final IDependencyNode known = newNode(PATIENT_URI);
        final IDependencyNode unknown = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(unknown, known, Origin.TYPE_CODE);

        assertThrowsIllegalState(() -> new DependencyGraph(ImmutableList.of(known), ImmutableList.of(dep)),
                "contains dependent node that is not in the node list");
    }

    @Test
    public void testConstructorRejectsFallbackNodeOutsideOfNodeList() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode stranger = newNode(DEVICE_URI);
        final IDependency dep = newDependency(observation, patient, Origin.TYPE_CODE, Optional.of(stranger));

        assertThrowsIllegalState(
                () -> new DependencyGraph(ImmutableList.of(patient, observation), ImmutableList.of(dep)),
                "contains fallback node that is not in the node list");
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullNodeCollection() {
        new DependencyGraph(null, ImmutableList.of());
    }

    @Test
    public void testConstructorDefensivelyCopiesGivenCollections() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(observation, patient, Origin.TYPE_CODE);

        final List<IDependencyNode> mutableNodes = new ArrayList<>();
        mutableNodes.add(patient);
        mutableNodes.add(observation);
        final List<IDependency> mutableDependencies = new ArrayList<>();
        mutableDependencies.add(dep);

        final DependencyGraph graph = new DependencyGraph(mutableNodes, mutableDependencies);

        mutableNodes.clear();
        mutableDependencies.clear();

        assertEquals(2, graph.getNodes().size());
        assertEquals(1, graph.getDependencies().size());
    }

    // ---------------------------------------------------------------------------------------------
    // getNodes()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetNodesReturnsAllNodesInInsertionOrder() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, condition), ImmutableList.of());

        assertThat(graph.getNodes(), Matchers.contains(patient, observation, condition));
        assertSame(patient, graph.getNodes().get(0));
        assertEquals(3, graph.getNodes().size());
    }

    @Test
    public void testGetNodesReturnsImmutableView() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(patient), ImmutableList.of());

        try {
            graph.getNodes().add(newNode(OBSERVATION_URI));
            fail("Expected the returned node list to be immutable");
        } catch (final UnsupportedOperationException e) {
            // expected
        }
    }

    // ---------------------------------------------------------------------------------------------
    // getNode(URI)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetNodeReturnsNodeWithMatchingResourceURI() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation), ImmutableList.of());

        final Optional<IDependencyNode> found = graph.getNode(URI.create(OBSERVATION_URI));

        assertTrue(found.isPresent());
        assertSame(observation, found.get());
    }

    @Test
    public void testGetNodeReturnsEmptyOptionalForUnknownResourceURI() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(patient), ImmutableList.of());

        assertFalse(graph.getNode(URI.create(CONDITION_URI)).isPresent());
        assertFalse(graph.getNode(URI.create("urn:oid:1.2.276.0.76")).isPresent());
    }

    @Test
    public void testGetNodeThrowsIfMultipleNodesShareTheSameResourceURI() {
        final IDependencyNode first = newNode(PATIENT_URI);
        final IDependencyNode second = newNode(PATIENT_URI);

        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(first, second), ImmutableList.of());

        assertThrowsIllegalState(() -> graph.getNode(URI.create(PATIENT_URI)),
                "Multiple dependencyNodes found for a single resource");
    }

    // ---------------------------------------------------------------------------------------------
    // getDependencies()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetDependenciesReturnsAllDependencies() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency depOne = newDependency(observation, patient, Origin.BASE_DEFINITION);
        final IDependency depTwo = newDependency(condition, observation, Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, condition), ImmutableList.of(depOne, depTwo));

        assertThat(graph.getDependencies(), Matchers.contains(depOne, depTwo));
    }

    @Test
    public void testEmptyGraphHasNoNodesAndNoDependencies() {
        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(), ImmutableList.of());

        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getDependencies().isEmpty());
        assertTrue(graph.getOrderedNodeList().isEmpty());
        assertFalse(graph.getNode(URI.create(PATIENT_URI)).isPresent());
        assertTrue(graph.getDependencies(newNode(PATIENT_URI)).isEmpty());
        assertTrue(graph.getDependents(newNode(PATIENT_URI)).isEmpty());
        assertTrue(graph.getDependentOrigins(newNode(PATIENT_URI)).isEmpty());
    }

    // ---------------------------------------------------------------------------------------------
    // getOrderedNodeList()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetOrderedNodeListPlacesDependenciesBeforeDependents() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency observationDependsOnPatient = newDependency(observation, patient, Origin.BASE_DEFINITION);
        final IDependency conditionDependsOnObservation = newDependency(condition, observation, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(condition, observation, patient),
                ImmutableList.of(conditionDependsOnObservation, observationDependsOnPatient));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(ImmutableList.of(patient, observation, condition), ordered);
        assertTrue(ordered.indexOf(patient) < ordered.indexOf(observation));
        assertTrue(ordered.indexOf(observation) < ordered.indexOf(condition));
    }

    @Test
    public void testGetOrderedNodeListHonoursDiamondDependencies() {
        final IDependencyNode base = newNode(PATIENT_URI);
        final IDependencyNode left = newNode(OBSERVATION_URI);
        final IDependencyNode right = newNode(CONDITION_URI);
        final IDependency leftDependsOnBase = newDependency(left, base, Origin.TYPE_CODE);
        final IDependency rightDependsOnBase = newDependency(right, base, Origin.TYPE_PROFILE);
        final IDependency topDependsOnLeft = newDependency(base, left, Origin.COMPOSE_CODE_SYSTEM);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(base, left, right),
                ImmutableList.of(leftDependsOnBase, rightDependsOnBase, topDependsOnLeft));

        final ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();

        assertEquals(3, ordered.size());
        assertTrue(ordered.indexOf(base) < ordered.indexOf(left));
        assertTrue(ordered.indexOf(base) < ordered.indexOf(right));
        assertTrue(ordered.indexOf(left) < ordered.indexOf(base));
    }

    @Test
    public void testGetOrderedNodeListIsMemoized() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(patient), ImmutableList.of());

        assertSame(graph.getOrderedNodeList(), graph.getOrderedNodeList());
    }

    @Test
    public void testGetOrderedNodeListThrowsOnCyclicGraph() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency patientDependsOnObservation = newDependency(patient, observation, Origin.TYPE_CODE);
        final IDependency observationDependsOnPatient = newDependency(observation, patient, Origin.TYPE_PROFILE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation),
                ImmutableList.of(patientDependsOnObservation, observationDependsOnPatient));

        assertThrowsIllegalState(graph::getOrderedNodeList,
                "Unable to resolve any more dependencies - is the dependency graph acyclic?");

        // the failure is not memoized - the very same error is reported again
        assertThrowsIllegalState(graph::getOrderedNodeList,
                "Unable to resolve any more dependencies - is the dependency graph acyclic?");
    }

    @Test
    public void testGetOrderedNodeListThrowsOnSelfReferencingDependency() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependency selfReference = newDependency(patient, patient, Origin.CODE_SYSTEM_SUPPLEMENTS);

        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(patient), ImmutableList.of(selfReference));

        assertThrowsIllegalState(graph::getOrderedNodeList,
                "Unable to resolve any more dependencies - is the dependency graph acyclic?");
    }

    // ---------------------------------------------------------------------------------------------
    // getDependencies(IDependencyNode)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetDependenciesForNodeReturnsOnlyDependenciesOfThatNode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency observationDependsOnPatient = newDependency(observation, patient, Origin.BASE_DEFINITION);
        final IDependency observationDependsOnCondition = newDependency(observation, condition, Origin.TYPE_PROFILE);
        final IDependency conditionDependsOnPatient = newDependency(condition, patient, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, condition),
                ImmutableList.of(observationDependsOnPatient, observationDependsOnCondition,
                        conditionDependsOnPatient));

        assertThat(graph.getDependencies(observation),
                Matchers.containsInAnyOrder(observationDependsOnPatient, observationDependsOnCondition));
        assertThat(graph.getDependencies(condition), Matchers.contains(conditionDependsOnPatient));
        assertTrue(graph.getDependencies(patient).isEmpty());
        assertTrue(graph.getDependencies(newNode(DEVICE_URI)).isEmpty());
    }

    @Test
    public void testGetDependenciesForNodeIsCached() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(observation, patient, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation), ImmutableList.of(dep));

        assertSame(graph.getDependencies(observation), graph.getDependencies(observation));
        assertSame(graph.getDependencies(patient), graph.getDependencies(patient));
    }

    // ---------------------------------------------------------------------------------------------
    // getDependents(IDependencyNode)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetDependentsForNodeReturnsOnlyNodesDependingOnIt() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency observationDependsOnPatient = newDependency(observation, patient, Origin.BASE_DEFINITION);
        final IDependency conditionDependsOnPatient = newDependency(condition, patient, Origin.TYPE_PROFILE);
        final IDependency observationDependsOnCondition = newDependency(observation, condition, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, condition),
                ImmutableList.of(observationDependsOnPatient, conditionDependsOnPatient,
                        observationDependsOnCondition));

        assertThat(graph.getDependents(patient),
                Matchers.containsInAnyOrder(observationDependsOnPatient, conditionDependsOnPatient));
        assertThat(graph.getDependents(condition), Matchers.contains(observationDependsOnCondition));
        assertTrue(graph.getDependents(observation).isEmpty());
        assertTrue(graph.getDependents(newNode(DEVICE_URI)).isEmpty());
    }

    @Test
    public void testGetDependentsForNodeIsCached() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(observation, patient, Origin.TYPE_CODE);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation), ImmutableList.of(dep));

        assertSame(graph.getDependents(patient), graph.getDependents(patient));
    }

    // ---------------------------------------------------------------------------------------------
    // getDependentOrigins(IDependencyNode)
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetDependentOriginsCollectsDistinctOrigins() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency observationTypeCode = newDependency(observation, patient, Origin.TYPE_CODE);
        final IDependency conditionTypeProfile = newDependency(condition, patient, Origin.TYPE_PROFILE);
        // duplicated origin must collapse into a single set element
        final IDependency observationTypeCodeAgain = newDependency(observation, patient, Origin.TYPE_CODE);
        // this dependency must NOT contribute, because the patient is the dependent here
        final IDependency irrelevant = newDependency(patient, observation, Origin.BINDING_VALUE_SET);

        final DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(patient, observation, condition),
                ImmutableList.of(observationTypeCode, conditionTypeProfile, observationTypeCodeAgain, irrelevant));

        assertEquals(ImmutableSet.of(Origin.TYPE_CODE, Origin.TYPE_PROFILE),
                graph.getDependentOrigins(patient));
        assertEquals(ImmutableSet.of(Origin.TYPE_CODE), graph.getDependentOrigins(observation));
        assertEquals(ImmutableSet.of(Origin.TYPE_PROFILE), graph.getDependentOrigins(condition));
    }

    @Test
    public void testGetDependentOriginsIsEmptyForUnknownNodeAndIsCached() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final DependencyGraph graph = new DependencyGraph(ImmutableList.of(patient), ImmutableList.of());

        assertTrue(graph.getDependentOrigins(newNode(DEVICE_URI)).isEmpty());
        assertSame(graph.getDependentOrigins(patient), graph.getDependentOrigins(patient));
    }

    // ---------------------------------------------------------------------------------------------
    // equals() / hashCode()
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testEqualGraphsAreEqualAndShareHashCode() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependency dep = newDependency(observation, patient, Origin.TYPE_CODE);

        final DependencyGraph one = new DependencyGraph(ImmutableList.of(patient, observation),
                ImmutableList.of(dep));
        final DependencyGraph other = new DependencyGraph(ImmutableList.of(patient, observation),
                ImmutableList.of(dep));

        assertEquals(one, other);
        assertEquals(other, one);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testGraphsWithDifferentDependenciesAreNotEqual() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);
        final IDependency depOne = newDependency(observation, patient, Origin.TYPE_CODE);
        final IDependency depTwo = newDependency(observation, condition, Origin.TYPE_CODE);

        final DependencyGraph one = new DependencyGraph(ImmutableList.of(patient, observation),
                ImmutableList.of(depOne));
        final DependencyGraph other = new DependencyGraph(ImmutableList.of(patient, observation),
                ImmutableList.of(depTwo));

        assertNotEquals(one, other);
    }

    @Test
    public void testGraphsWithDifferentNodeListsAreNotEqual() {
        final IDependencyNode patient = newNode(PATIENT_URI);
        final IDependencyNode observation = newNode(OBSERVATION_URI);
        final IDependencyNode condition = newNode(CONDITION_URI);

        final DependencyGraph one = new DependencyGraph(ImmutableList.of(patient, observation),
                ImmutableList.of());
        final DependencyGraph other = new DependencyGraph(ImmutableList.of(patient, observation, condition),
                ImmutableList.of());

        assertNotEquals(one, other);
        assertNotEquals(one, null);
        assertNotEquals(one, "not a dependency graph");
    }
}
