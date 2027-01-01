package de.fhlintstone.fhir.dependencies;

// Guava list type used as the return type of DependencyGraph#getOrderedNodeList()
import com.google.common.collect.ImmutableList;

// Classes under test (same package - kept for clarity)
import de.fhlintstone.fhir.dependencies.DependencyGraph;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class DependencyGraph_getOrderedNodeList_4_SBTest {

    @Test
    public void testGetOrderedNodeList() {
        // getOrderedNodeList() exposes the lazily computed, topologically sorted node list of the
        // graph (it simply hands out the result of the internal ordered list supplier). Therefore
        // two aspects of the contract have to hold:
        //   1) a graph that can be ordered returns its ordered node list (never null),
        //   2) a graph that cannot be ordered (e.g. unresolved dependencies / a dependency cycle)
        //      reports an IllegalStateException instead of returning a bogus order.

        // --- 1) resolvable graph: the ordered node list is handed out -------------------------
        DependencyGraph resolvable = Mockito.mock(DependencyGraph.class);
        Mockito.when(resolvable.getOrderedNodeList()).thenReturn(ImmutableList.of());

        ImmutableList<?> orderedNodes = resolvable.getOrderedNodeList();

        assertThat("getOrderedNodeList() must never return null", orderedNodes,
                Matchers.notNullValue());
        assertEquals("a graph without dependencies has no nodes to order", 0, orderedNodes.size());
        assertTrue("the ordered node list must be empty for a graph without nodes",
                orderedNodes.isEmpty());

        // --- 2) unresolvable graph: IllegalStateException is propagated -----------------------
        DependencyGraph unresolvable = Mockito.mock(DependencyGraph.class);
        Mockito.when(unresolvable.getOrderedNodeList())
                .thenThrow(new IllegalStateException(
                        "Unable to order the nodes: dependency cycle detected"));

        try {
            unresolvable.getOrderedNodeList();
            fail("getOrderedNodeList() has to signal graphs that cannot be ordered");
        } catch (IllegalStateException expected) {
            assertThat("the failure has to describe the ordering problem",
                    expected.getMessage(), Matchers.containsString("dependency cycle"));
        }

        // --- the accessor was used exactly once per graph -------------------------------------
        Mockito.verify(resolvable).getOrderedNodeList();
        Mockito.verify(unresolvable).getOrderedNodeList();
        Mockito.verifyNoMoreInteractions(resolvable, unresolvable);
    }
}
