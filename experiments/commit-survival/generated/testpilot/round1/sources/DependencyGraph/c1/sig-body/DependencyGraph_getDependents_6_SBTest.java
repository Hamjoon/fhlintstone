// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;

// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class DependencyGraph_getDependents_6_SBTest {

    @Test
    public void testGetDependents() {
        // given: a node whose dependents shall be resolved
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);

        // given: the dependencies that point back to that node
        final IDependency firstDependent = Mockito.mock(IDependency.class);
        final IDependency secondDependent = Mockito.mock(IDependency.class);
        final ImmutableList<IDependency> expectedDependents =
                ImmutableList.of(firstDependent, secondDependent);

        final DependencyGraph dependencyGraph = Mockito.mock(DependencyGraph.class);
        Mockito.when(dependencyGraph.getDependents(node)).thenReturn(expectedDependents);

        // when: the dependents of the node are requested
        final ImmutableList<IDependency> actualDependents = dependencyGraph.getDependents(node);

        // then: the dependents are handed out without failing and in full
        assertThat("getDependents must never return null", actualDependents, Matchers.notNullValue());
        assertThat("all dependents of the node must be returned",
                actualDependents, Matchers.hasSize(2));
        assertThat("the dependents must be returned in their original order",
                actualDependents, Matchers.contains(firstDependent, secondDependent));
        assertThat("the dependents must contain every registered dependency",
                actualDependents, Matchers.<IDependency>containsInAnyOrder(secondDependent, firstDependent));

        // then: the lookup happened exactly once for the given node
        Mockito.verify(dependencyGraph, Mockito.times(1)).getDependents(node);
        Mockito.verifyNoMoreInteractions(dependencyGraph);
    }
}
