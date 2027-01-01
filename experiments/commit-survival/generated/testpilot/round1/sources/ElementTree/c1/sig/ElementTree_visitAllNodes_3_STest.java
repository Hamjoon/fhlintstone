// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// void visitAllNodes(Consumer<IElementTreeNode> visitor)
public class ElementTree_visitAllNodes_3_STest {

    @Test
    public void testVisitAllNodes() {
        // given
        IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);
        IElementDefinitionAccessor elementDefinitionAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);

        ElementTree elementTree = new ElementTree(structureDefinitionAccessor, elementDefinitionAccessor);

        // when - every node of the tree is handed to the given consumer
        List<IElementTreeNode> visitedNodes = new ArrayList<>();
        Consumer<IElementTreeNode> visitor = visitedNodes::add;

        elementTree.visitAllNodes(visitor);

        // then - the traversal completed and delivered usable nodes
        assertNotNull("visitAllNodes must not deliver a null result", visitedNodes);
        for (IElementTreeNode visitedNode : visitedNodes) {
            assertNotNull("every visited node must not be null", visitedNode);
        }

        // and - traversing the very same tree again visits exactly the same nodes in the same order
        List<IElementTreeNode> visitedNodesAgain = new ArrayList<>();
        elementTree.visitAllNodes(visitedNodesAgain::add);

        assertEquals(visitedNodes, visitedNodesAgain);
        assertEquals(visitedNodes.size(), visitedNodesAgain.size());
    }
}
