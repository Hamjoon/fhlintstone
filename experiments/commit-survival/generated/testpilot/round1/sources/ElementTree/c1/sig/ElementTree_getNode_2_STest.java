// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Optional<IElementTreeNode> getNode(String id)
public class ElementTree_getNode_2_STest {

    /** An id that can never be part of the tree built by this test fixture. */
    private static final String UNKNOWN_ID = "StructureDefinition.snapshot.element[4711].path";

    @Test
    public void testGetNode() {
        // given a tree that is built on top of a structure definition
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class);
        IElementDefinitionAccessor elementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);

        ElementTree tree = new ElementTree(structureDefinition);

        // when a node is looked up by id
        Optional<IElementTreeNode> node = tree.getNode(UNKNOWN_ID);

        // then the lookup never fails with null, it always answers with an Optional
        assertThat("getNode(String) must never return null",
                node, Matchers.notNullValue());

        // and an id that is not part of the tree is reported as "not found"
        assertThat("an unknown id must not be resolved to a node",
                node.isPresent(), Matchers.is(false));

        assertEquals("an unknown id must be reported as an empty Optional",
                Optional.empty(), node);

        // looking the very same id up again must deliver the same (empty) result
        assertThat("repeated lookups must be stable",
                tree.getNode(UNKNOWN_ID), Matchers.equalTo(node));

        // the element definition accessor stays untouched by a failed lookup
        Mockito.verifyNoInteractions(elementDefinition);
    }
}
