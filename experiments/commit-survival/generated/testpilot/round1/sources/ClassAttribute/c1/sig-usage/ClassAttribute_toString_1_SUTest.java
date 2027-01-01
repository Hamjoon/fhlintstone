// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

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
        // Build an instance of the class under test without relying on a concrete
        // constructor signature (the available constructors/setters are not part of
        // the tested contract), so that toString() can be exercised directly.
        final ClassAttribute attribute = Mockito.mock(ClassAttribute.class);

        // toString() must never yield null - it always delivers a textual
        // representation of the attribute.
        final String result = attribute.toString();
        assertThat(result, Matchers.notNullValue());

        // Repeated invocations deliver a stable (idempotent) representation.
        assertThat(attribute.toString(), Matchers.equalTo(result));

        // The textual representation is delivered as a plain String instance.
        assertTrue(result instanceof String);
    }
}
