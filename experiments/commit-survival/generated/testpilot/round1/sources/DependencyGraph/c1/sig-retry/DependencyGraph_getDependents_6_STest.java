// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public DependencyGraph(Collection<IDependencyNode>, Collection<IDependency>)
// public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
public class DependencyGraph_getDependents_6_STest {

    @Test
    public void testGetDependents() {
        // --- nodes of the graph -------------------------------------------------------------
        IDependencyNode patientRepository = Mockito.mock(IDependencyNode.class);
        IDependencyNode subscriptionService = Mockito.mock(IDependencyNode.class);
        IDependencyNode auditLogger = Mockito.mock(IDependencyNode.class);
        IDependencyNode unusedNode = Mockito.mock(IDependencyNode.class);

        // --- the graph is built from a collection of nodes and a collection of dependencies --
        ImmutableList<IDependencyNode> nodes =
                ImmutableList.of(patientRepository, subscriptionService, auditLogger, unusedNode);

        // no dependency (edge) is registered in the graph
        ImmutableList<IDependency> dependencies = ImmutableList.of();

        DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        // --- a node without any registered dependency has no dependents ----------------------
        ImmutableList<IDependency> dependentsOfPatient = graph.getDependents(patientRepository);

        assertNotNull("getDependents must never return null", dependentsOfPatient);
        assertThat("without a registered dependency no dependent can be reported",
                dependentsOfPatient, Matchers.hasSize(0));

        ImmutableList<IDependency> dependentsOfSubscription = graph.getDependents(subscriptionService);

        assertNotNull("getDependents must never return null", dependentsOfSubscription);
        assertThat("without a registered dependency no dependent can be reported",
                dependentsOfSubscription, Matchers.hasSize(0));

        ImmutableList<IDependency> dependentsOfAudit = graph.getDependents(auditLogger);

        assertNotNull("getDependents must never return null", dependentsOfAudit);
        assertThat("without a registered dependency no dependent can be reported",
                dependentsOfAudit, Matchers.hasSize(0));

        // --- a node without dependents yields an empty (but non null) list -------------------
        ImmutableList<IDependency> dependentsOfUnused = graph.getDependents(unusedNode);

        assertNotNull("getDependents must return an empty list instead of null", dependentsOfUnused);
        assertTrue("a node without dependents must return an empty list",
                dependentsOfUnused.isEmpty());

        // --- repeated calls are stable and do not modify the graph ---------------------------
        assertThat("repeated queries must return the same result",
                graph.getDependents(patientRepository), Matchers.is(dependentsOfPatient));
        assertThat("the graph must stay unchanged",
                graph.getDependents(unusedNode), Matchers.is(dependentsOfUnused));
    }
}
