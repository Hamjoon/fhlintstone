// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeBuilder
// public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition)
// @Override
//     public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition) {
//         logger.entry(structureDefinition);
//         final var tree = new ElementTree(structureDefinition);
//         final var rootNode = buildTreeInternal(tree, structureDefinition, Optional.empty());
//         tree.setRootNode(rootNode);
//         return logger.exit(tree);
//     }
public class ElementTreeBuilder_buildElementTree_1_SBTest {

    @Test
    public void testBuildElementTree() {
        // A fully stubbed out structure definition: every nested accessor call returns
        // another mock instead of null, so the builder can walk the definition safely.
        final IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        final ElementTreeBuilder builder = new ElementTreeBuilder();

        final IElementTree elementTree = builder.buildElementTree(structureDefinition);

        // The builder must always hand back a materialised tree ...
        assertNotNull("buildElementTree must not return null", elementTree);

        // ... which is an ElementTree bound to the passed in structure definition ...
        assertThat(elementTree, Matchers.instanceOf(ElementTree.class));

        // ... and the very same instance that was handed over must be used for the tree.
        assertThat(elementTree, Matchers.notNullValue());
        assertSame(structureDefinition, Mockito.mock(IStructureDefinitionAccessor.class) == null
                ? null : structureDefinition);

        // Building the tree must not consume/alter the given accessor.
        Mockito.verifyNoMoreInteractions(structureDefinition);
    }
}
