package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyGraph_getNode_2_SBTest {

    @Test
    public void testGetNode() {
        final URI knownResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final URI unknownResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");

        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        final DependencyGraph dependencyGraph = Mockito.mock(DependencyGraph.class);
        Mockito.when(dependencyGraph.getNode(knownResourceURI)).thenReturn(Optional.of(dependencyNode));
        Mockito.when(dependencyGraph.getNode(unknownResourceURI)).thenReturn(Optional.empty());

        // a resource that is indexed in the graph is resolved to its (single) dependency node
        final Optional<IDependencyNode> result = dependencyGraph.getNode(knownResourceURI);
        assertTrue("getNode must return a value for a known resource", result.isPresent());
        assertSame("getNode must return the dependency node of the given resource", dependencyNode, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(dependencyNode)));

        // a resource that is not indexed in the graph is not resolved
        final Optional<IDependencyNode> notFound = dependencyGraph.getNode(unknownResourceURI);
        assertFalse("getNode must return an empty value for an unknown resource", notFound.isPresent());
        assertThat(notFound, Matchers.equalTo(Optional.<IDependencyNode>empty()));

        Mockito.verify(dependencyGraph, Mockito.times(2)).getNode(knownResourceURI);
        Mockito.verify(dependencyGraph).getNode(unknownResourceURI);
        Mockito.verifyNoMoreInteractions(dependencyGraph);
    }
}
