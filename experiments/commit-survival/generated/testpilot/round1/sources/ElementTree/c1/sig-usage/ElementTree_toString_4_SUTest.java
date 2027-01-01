// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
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
// de.fhlintstone.fhir.elements.ElementTree
// public String toString()
public class ElementTree_toString_4_SUTest {

    @Test
    public void testToString() {
        final ElementTree elementTree = new ElementTree();

        // toString() must never return null and must always deliver a String representation
        final String result = elementTree.toString();
        assertThat(result, Matchers.notNullValue(Matchers.instanceOf(String.class)));

        // the textual representation must be stable for an unchanged tree
        assertThat(elementTree.toString(), Matchers.equalTo(result));

        // calling toString() twice must not change the state of the tree
        assertThat(elementTree.toString(), Matchers.equalTo(elementTree.toString()));

        // the representation must mention the type of the rendered element
        assertThat(result, Matchers.containsString(ElementTree.class.getSimpleName()));
    }
}
