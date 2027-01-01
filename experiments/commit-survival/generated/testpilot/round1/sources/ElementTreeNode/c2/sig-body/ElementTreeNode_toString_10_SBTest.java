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
// public String toString()
// @Override
//     public String toString() {
//         return "ElementTreeNode [snapshotElement=" + this.snapshotElement + ", localName=" + this.localName
//                 + ", sliceName=" + this.sliceName + "]";
//     }
public class ElementTreeNode_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange
        IElementDefinitionAccessor snapshotElement = Mockito.mock(IElementDefinitionAccessor.class);
        String localName = "value";
        String sliceName = "mySlice";

        ElementTreeNode elementTreeNode = new ElementTreeNode(snapshotElement, localName, sliceName);

        // Act
        String result = elementTreeNode.toString();

        // Assert
        assertNotNull("toString() must not return null", result);

        String expected = "ElementTreeNode [snapshotElement=" + snapshotElement
                + ", localName=" + localName
                + ", sliceName=" + sliceName + "]";

        assertThat(result, Matchers.is(expected));

        // Additional sanity checks on the individual parts of the rendered string
        assertThat(result, Matchers.startsWith("ElementTreeNode [snapshotElement="));
        assertThat(result, Matchers.endsWith(", sliceName=" + sliceName + "]"));
        assertThat(result, Matchers.containsString(", localName=" + localName));
        assertThat(result, Matchers.containsString(String.valueOf(snapshotElement)));
    }
}
