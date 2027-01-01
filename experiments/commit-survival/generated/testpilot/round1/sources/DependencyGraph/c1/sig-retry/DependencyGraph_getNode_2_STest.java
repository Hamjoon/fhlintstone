package de.fhlintstone.fhir.dependencies;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import org.junit.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public Optional<IDependencyNode> getNode(URI resourceURI)
public class DependencyGraph_getNode_2_STest {

    @Test
    public void testGetNode() {
        // Build a graph without any node and without any dependency,
        // so that no resource URI can be resolved.
        final List<IDependencyNode> nodes = new ArrayList<>();
        final List<IDependency> dependencies = new ArrayList<>();
        final DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        final URI patient = URI.create("http://hl7.org/fhir/Patient/123");
        final URI observation = URI.create("http://hl7.org/fhir/Observation/4711");

        // getNode must always hand back an Optional, never null ...
        assertThat("getNode must never return null",
                graph.getNode(patient), Matchers.notNullValue());

        // ... and for a resource that is not part of the graph the Optional has to be empty.
        assertFalse("A graph without dependencies must not contain a node for " + patient,
                graph.getNode(patient).isPresent());
        assertFalse("An unrelated resource URI must not resolve to a node either",
                graph.getNode(observation).isPresent());

        // The lookup has to be stable/repeatable for the same resource URI.
        assertEquals("Repeated lookups of the same resource URI must return the same result",
                graph.getNode(patient), graph.getNode(patient));
    }
}
