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
// public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
public class DependencyGraph_getDependents_6_STest {

    @Test
    public void testGetDependents() {
        // --- nodes of the graph -------------------------------------------------------------
        IDependencyNode patientRepository = Mockito.mock(IDependencyNode.class);
        IDependencyNode subscriptionService = Mockito.mock(IDependencyNode.class);
        IDependencyNode auditLogger = Mockito.mock(IDependencyNode.class);
        IDependencyNode unusedNode = Mockito.mock(IDependencyNode.class);

        // --- dependencies (edges) that are registered in the graph --------------------------
        IDependency subscriptionToPatient = Mockito.mock(IDependency.class);
        Mockito.when(subscriptionToPatient.getOrigin()).thenReturn(IDependency.Origin.INTERNAL);
        Mockito.when(subscriptionToPatient.getDependsOn()).thenReturn(patientRepository);

        IDependency auditToPatient = Mockito.mock(IDependency.class);
        Mockito.when(auditToPatient.getOrigin()).thenReturn(IDependency.Origin.EXTERNAL);
        Mockito.when(auditToPatient.getDependsOn()).thenReturn(patientRepository);

        IDependency auditToSubscription = Mockito.mock(IDependency.class);
        Mockito.when(auditToSubscription.getOrigin()).thenReturn(IDependency.Origin.EXTERNAL);
        Mockito.when(auditToSubscription.getDependsOn()).thenReturn(subscriptionService);

        DependencyGraph graph = new DependencyGraph();
        graph.addDependency(subscriptionToPatient);
        graph.addDependency(auditToPatient);
        graph.addDependency(auditToSubscription);

        // --- every dependency pointing at the patient repository is a dependent -------------
        ImmutableList<IDependency> dependentsOfPatient = graph.getDependents(patientRepository);

        assertNotNull("getDependents must never return null", dependentsOfPatient);
        assertThat("both dependencies of the patient repository are expected",
                dependentsOfPatient, Matchers.hasSize(2));
        assertThat("the dependents of the patient repository are expected",
                dependentsOfPatient,
                Matchers.containsInAnyOrder(subscriptionToPatient, auditToPatient));

        // --- only the direct dependent of the subscription service --------------------------
        ImmutableList<IDependency> dependentsOfSubscription = graph.getDependents(subscriptionService);

        assertThat("only one dependency of the subscription service is expected",
                dependentsOfSubscription, Matchers.contains(auditToSubscription));
        assertFalse("the unrelated dependency must not be reported as dependent",
                dependentsOfSubscription.contains(subscriptionToPatient));

        // --- a node without dependents yields an empty (but non null) list -------------------
        ImmutableList<IDependency> dependentsOfUnused = graph.getDependents(unusedNode);

        assertNotNull("getDependents must return an empty list instead of null", dependentsOfUnused);
        assertTrue("a node without dependents must return an empty list",
                dependentsOfUnused.isEmpty());

        // --- repeated calls are stable and do not modify the graph ---------------------------
        assertThat("repeated queries must return the same result",
                graph.getDependents(patientRepository),
                Matchers.is(dependentsOfPatient));
    }
}
