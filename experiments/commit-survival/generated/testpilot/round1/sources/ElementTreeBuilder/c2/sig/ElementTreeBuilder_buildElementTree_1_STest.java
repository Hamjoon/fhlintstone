// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ElementTreeBuilder_buildElementTree_1_STest {

    @Test
    public void testBuildElementTree() throws Exception {
        // A structure definition that behaves "as good as possible" for every
        // (possibly nested) accessor call performed while building the tree.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);

        ElementTreeBuilder elementTreeBuilder = new ElementTreeBuilder();

        IElementTree elementTree = elementTreeBuilder.buildElementTree(structureDefinition);

        // Building a tree for a given structure definition must always deliver a tree ...
        assertNotNull("buildElementTree(...) must not return null", elementTree);

        // ... and it has to work on the very structure definition that was handed in.
        verify(structureDefinition).getName();
    }
}
