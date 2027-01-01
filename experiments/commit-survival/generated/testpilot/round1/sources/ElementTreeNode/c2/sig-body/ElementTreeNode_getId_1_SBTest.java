// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String getId()
// @Override
//     public String getId() {
//         return this.idSupplier.get();
//     }
public class ElementTreeNode_getId_1_SBTest {

    @Test
    public void testGetId() {
        // Prepare a mocked element definition accessor which supplies the identifier
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(accessor.getId()).thenReturn("element-id-4711");

        // Create the tree node under test
        ElementTreeNode node = new ElementTreeNode(accessor);

        // The id must be delivered by the internal id supplier
        String firstId = node.getId();
        assertThat(firstId, Matchers.notNullValue());

        // The supplier must deliver a stable identifier on repeated calls
        String secondId = node.getId();
        assertThat(secondId, Matchers.equalTo(firstId));

        // Verify that the accessor was actually consulted for the identifier
        Mockito.verify(accessor, Mockito.atLeastOnce()).getId();
    }
}
