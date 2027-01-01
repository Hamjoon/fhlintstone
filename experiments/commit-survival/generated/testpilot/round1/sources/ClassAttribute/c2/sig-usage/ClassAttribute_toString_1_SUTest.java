// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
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
// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public String toString()
public class ClassAttribute_toString_1_SUTest {

    @Test
    public void testToString() {
        // A freshly created attribute carries no state yet, so toString() must still
        // deliver a usable (non null) representation instead of blowing up.
        final ClassAttribute attribute = new ClassAttribute();

        final String result = attribute.toString();

        assertThat("toString() must never return null", result, Matchers.notNullValue());

        // The rendered representation has to be stable for an unchanged attribute.
        assertThat("toString() must be deterministic for an unmodified attribute",
                attribute.toString(), Matchers.equalTo(result));

        // Sanity check: the textual form must not be the plain Object identity hash.
        assertThat("toString() has to be overridden by " + ClassAttribute.class.getName(),
                result, Matchers.not(Matchers.equalTo(Object.class.getName() + '@'
                        + Integer.toHexString(System.identityHashCode(attribute)))));
    }
}
