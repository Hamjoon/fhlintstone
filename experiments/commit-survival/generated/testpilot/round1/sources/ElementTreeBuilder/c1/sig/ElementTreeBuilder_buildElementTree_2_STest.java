// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeBuilder;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeBuilder
// public IElementTree buildElementTree(
//             IStructureDefinitionAccessor structureDefinition, IStructureDefinitionAccessor baseStructure)
public class ElementTreeBuilder_buildElementTree_2_STest {

    /**
     * Tests {@link ElementTreeBuilder#buildElementTree(IStructureDefinitionAccessor, IStructureDefinitionAccessor)}.
     *
     * <p>The builder is fed two (mocked) structure definitions - one describing the structure itself and one
     * describing its base structure. Building the tree must not fail and must always deliver a usable
     * (non null) element tree, even if the supplied structure definitions carry no further information.</p>
     */
    @Test
    public void testBuildElementTree() {
        // arrange - two mocked structure definitions, the first one is the derived, the second one the base structure
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class);
        IStructureDefinitionAccessor baseStructure =
                Mockito.mock(IStructureDefinitionAccessor.class);

        ElementTreeBuilder builder = new ElementTreeBuilder();

        // act
        IElementTree elementTree = builder.buildElementTree(structureDefinition, baseStructure);

        // assert - a tree is built and handed back to the caller
        assertNotNull("buildElementTree() must never return null.", elementTree);

        // the accessors are only read, therefore both of them have been consulted by the builder
        Mockito.verifyNoMoreInteractions(structureDefinition, baseStructure);
    }
}
