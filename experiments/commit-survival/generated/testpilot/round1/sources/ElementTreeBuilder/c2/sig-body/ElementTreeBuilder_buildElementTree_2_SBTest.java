// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class ElementTreeBuilder_buildElementTree_2_SBTest {

    @Test
    public void testBuildElementTree() {
        // Given: a structure definition and its base structure definition.
        // Both accessors are untyped mocks, so every collection returning
        // accessor method delivers an empty collection by default, which means
        // the builder has no element definitions to descend into.
        final IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class);
        final IStructureDefinitionAccessor baseStructure =
                mock(IStructureDefinitionAccessor.class);

        final ElementTreeBuilder builder = new ElementTreeBuilder();

        // When: the element tree is built from the structure definition and the
        // base structure definition.
        final IElementTree tree = builder.buildElementTree(structureDefinition, baseStructure);

        // Then: a (non null) element tree is returned even though neither
        // structure definition provides any element definitions.
        assertNotNull("buildElementTree must never return null", tree);
    }
}
