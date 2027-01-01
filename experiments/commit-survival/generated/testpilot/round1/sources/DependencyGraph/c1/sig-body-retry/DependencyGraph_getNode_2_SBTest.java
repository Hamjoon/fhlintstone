package de.fhlintstone.fhir.dependencies;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.junit.Test;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public Optional<IDependencyNode> getNode(URI resourceURI)
public class DependencyGraph_getNode_2_SBTest {

    @Test
    public void testGetNode() {
        // given
        final URI knownResourceURI = URI.create("https://example.org/fhir/StructureDefinition/patient-extended");
        final URI unknownResourceURI = URI.create("https://example.org/fhir/Patient/4711");

        final IDependencyNode knownNode = Mockito.mock(IDependencyNode.class);
        Mockito.when(knownNode.getResourceURI()).thenReturn(knownResourceURI);

        final DependencyGraph cut = new DependencyGraph(List.of(knownNode), List.of());

        // when / then - a resource that is part of the graph is resolved to its node
        final Optional<IDependencyNode> result = cut.getNode(knownResourceURI);

        assertTrue("the registered resource must be resolvable", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of(knownNode)));

        // when / then - a resource that is not part of the graph yields an empty result
        assertThat(cut.getNode(unknownResourceURI), Matchers.equalTo(Optional.empty()));
    }
}
