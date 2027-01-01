// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Optional<IElementTreeNode> getNode(String id)
public class ElementTree_getNode_2_STest {

    @Test
    public void testGetNode() {
        // given a structure definition that provides a small element hierarchy
        IElementDefinitionAccessor rootElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(rootElement.getId()).thenReturn("Patient");

        IElementDefinitionAccessor childElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(childElement.getId()).thenReturn("Patient.name");

        List<IElementDefinitionAccessor> elements = Arrays.asList(rootElement, childElement);

        IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structureDefinition.getId()).thenReturn("Patient");
        Mockito.when(structureDefinition.getElements()).thenReturn(elements);

        ElementTree elementTree = new ElementTree(structureDefinition);

        // when / then: known ids are resolved to their tree nodes
        Optional<?> rootNode = elementTree.getNode("Patient");
        assertTrue("the root node should be part of the tree", rootNode.isPresent());
        assertThat(rootNode.get(), Matchers.notNullValue());

        Optional<?> childNode = elementTree.getNode("Patient.name");
        assertTrue("the child node should be part of the tree", childNode.isPresent());
        assertThat(childNode.get(), Matchers.notNullValue());

        // when / then: unknown ids are not part of the tree
        assertFalse("an unknown id must not be resolved",
                elementTree.getNode("Patient.name.given").isPresent());
        assertFalse("an empty id must not be resolved",
                elementTree.getNode("").isPresent());
    }
}
