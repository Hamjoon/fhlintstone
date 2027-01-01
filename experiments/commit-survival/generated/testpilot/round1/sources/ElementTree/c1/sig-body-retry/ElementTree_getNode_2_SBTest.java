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

public class ElementTree_getNode_2_SBTest {

    @Test
    public void testGetNode() {
        // Arrange: an element tree which is backed by (empty) accessor mocks,
        // therefore its id index does not contain any entry.
        final IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);
        final IStructureDefinitionAccessor secondStructureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);

        final ElementTree elementTree =
                new ElementTree(structureDefinitionAccessor, secondStructureDefinitionAccessor);

        // Act: ask for an id which is not part of the index.
        final var result = elementTree.getNode("unknown-element-id");

        // Assert: the lookup must never return null, but an empty Optional.
        assertNotNull("getNode(...) must never return null", result);
        assertThat(result, Matchers.is(Matchers.notNullValue()));
        assertThat(result, Matchers.is(Optional.empty()));
        assertFalse("an id which is not indexed must not be resolved", result.isPresent());

        // Repeated lookups of the same unknown id stay stable and empty.
        assertEquals(Optional.empty(), elementTree.getNode("unknown-element-id"));
    }
}
