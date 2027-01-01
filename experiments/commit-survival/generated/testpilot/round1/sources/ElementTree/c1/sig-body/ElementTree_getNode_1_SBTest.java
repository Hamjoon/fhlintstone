// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public IElementTreeNode getNode(IElementDefinitionAccessor element) throws IllegalArgumentException
// @Override
//     public IElementTreeNode getNode(IElementDefinitionAccessor element) throws IllegalArgumentException {
//         logger.entry(element);
//         final var index = this.indexByElementSupplier.get();
//         if (index.containsKey(element)) {
//             return logger.exit(index.get(element));
//         } else {
//             throw logger.throwing(new IllegalArgumentException("Element is not part of the element tree"));
//         }
//     }
public class ElementTree_getNode_1_SBTest {

    @Test
    public void testGetNode() {
        // given: an element tree that was built from an (empty) structure definition
        //        and an element definition that is not contained in that tree
        final IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class);
        final IElementDefinitionAccessor foreignElement =
                Mockito.mock(IElementDefinitionAccessor.class);

        final ElementTree elementTree = new ElementTree(structureDefinition);

        // when / then: asking for an element that is not part of the tree
        //              must result in an IllegalArgumentException
        try {
            elementTree.getNode(foreignElement);
            fail("Expected an IllegalArgumentException, because the element is not part of the element tree.");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.is("Element is not part of the element tree"));
        }

        // the failing lookup must not change the state of the tree:
        // a second call with the very same element behaves identically
        try {
            elementTree.getNode(foreignElement);
            fail("Expected an IllegalArgumentException on the repeated lookup as well.");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.is("Element is not part of the element tree"));
        }
    }
}
