package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ElementTreeBuilder_buildElementTree_1_SBTest {

    @Test
    public void testBuildElementTree() {
        IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(structureDefinition.getTypeName()).thenReturn("Patient");

        ElementTreeBuilder builder = new ElementTreeBuilder();
        IElementTree tree = builder.buildElementTree(structureDefinition);

        assertNotNull(tree);
        assertNotNull(tree.getRootNode());
    }
}
