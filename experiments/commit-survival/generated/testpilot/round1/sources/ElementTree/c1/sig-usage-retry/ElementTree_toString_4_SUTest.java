// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTree_toString_4_SUTest {

    @Test
    public void testToString() {
        // ElementTree has no no-arg constructor, so a structure definition accessor is required
        final IStructureDefinitionAccessor structureDefinitionAccessor =
                Mockito.mock(IStructureDefinitionAccessor.class);

        final ElementTree elementTree = new ElementTree(structureDefinitionAccessor);

        // toString() must never return null and must always deliver a String representation
        final String result = elementTree.toString();
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(String.class));

        // the textual representation must be stable for an unchanged tree
        assertThat(elementTree.toString(), Matchers.equalTo(result));

        // calling toString() twice must not change the state of the tree
        assertThat(elementTree.toString(), Matchers.equalTo(elementTree.toString()));
    }
}
