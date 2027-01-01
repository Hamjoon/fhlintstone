// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// usage #1
//         address.setCity("Lost Place");
//         address.setPostalCode("973156");
//         address.setCountry("Land Before Our Time");
// 
//         final var preferredCommunication = patient.addCommunication();
//         preferredCommunication.setPreferred(true);
//         preferredCommunication.setLanguage(
//                 new CodeableConcept(new Coding("urn:ietf:bcp:47", "en-NZ", "English (New Zealand)")));
// 
//         final var phonetic = patient.getPhoneticFirstRep();
//         phonetic.setValue(PhoneticAlphabet.S.toString());
// 
//         final var color = patient.getColor();
//         color.setBasicColor(BasicColors.LIME.toCoding());
//         color.setFullColor(NamedColors.LIME_GREEN.toCoding());
//         color.getColorAbsentBooleanType().setValue(false);
//         color.getValidity().setStart(getDate(1979, 1, 1), TemporalPrecisionEnum.DAY);
//         color.getValidity().setEnd(getDate(2034, 12, 31), TemporalPrecisionEnum.DAY);
//         return patient;
//     }
// de.fhlintstone.fhir.elements.ElementTreeNode
// public String toString()
public class ElementTreeNode_toString_10_SUTest {

    @Test
    public void testToString() {
        // A mock that delegates to the real implementation allows exercising
        // toString() without depending on a concrete constructor / subclass.
        final ElementTreeNode node =
                Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);

        final String result = node.toString();

        // toString() must never yield no representation at all ...
        assertThat(result, Matchers.notNullValue());
        // ... and repeated calls must deliver a stable rendering of the node.
        assertThat(node.toString(), Matchers.is(result));
        // Calling it twice must not corrupt the state of the tree node.
        assertThat(node.toString(), Matchers.equalTo(result));
    }
}
