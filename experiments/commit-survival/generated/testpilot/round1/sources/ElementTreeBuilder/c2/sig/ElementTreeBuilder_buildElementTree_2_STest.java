// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link ElementTreeBuilder#buildElementTree(IStructureDefinitionAccessor, IStructureDefinitionAccessor)}.
 */
public class ElementTreeBuilder_buildElementTree_2_STest {

    @Test
    public void testBuildElementTree() {
        // Both structure definitions are plain mocks: accessor methods returning objects yield
        // null and methods returning collections yield empty collections, so the builder is fed
        // an "empty" structure definition hierarchy together with its (equally empty) base.
        IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        IStructureDefinitionAccessor baseStructure = Mockito.mock(IStructureDefinitionAccessor.class);

        ElementTreeBuilder builder = new ElementTreeBuilder();

        // The result is intentionally handled as Object so that this test only relies on the
        // documented contract of buildElementTree(...) and not on the concrete tree implementation.
        Object elementTree = builder.buildElementTree(structureDefinition, baseStructure);

        assertNotNull("buildElementTree() must return an element tree", elementTree);
    }
}
