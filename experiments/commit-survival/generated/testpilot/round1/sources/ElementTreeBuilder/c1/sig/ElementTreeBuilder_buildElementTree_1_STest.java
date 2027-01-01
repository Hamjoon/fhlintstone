// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class ElementTreeBuilder_buildElementTree_1_STest {

    @Test
    public void testBuildElementTree() {
        // Arrange: a structure definition accessor is the only input of the method under test.
        IStructureDefinitionAccessor structureDefinition = mock(IStructureDefinitionAccessor.class);

        ElementTreeBuilder elementTreeBuilder = new ElementTreeBuilder();

        // Act: build the element tree for the given structure definition.
        IElementTree elementTree = elementTreeBuilder.buildElementTree(structureDefinition);

        // Assert: the builder hands back a usable element tree and works with the passed accessor.
        assertNotNull("buildElementTree must return an element tree", elementTree);
        verify(structureDefinition, times(1)).toString();
    }
}
