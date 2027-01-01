// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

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
// de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation
// public String toString()
public class ClassAttributeAnnotation_toString_1_SUTest {

    @Test
    public void testToString() throws Exception {
        final ClassAttributeAnnotation annotation = createInstance();

        final String result = annotation.toString();

        // toString() must always deliver a usable representation ...
        assertThat(result, Matchers.notNullValue());

        // ... and it must be stable, i.e. repeated calls deliver the same text.
        assertThat(annotation.toString(), Matchers.equalTo(result));

        // The textual representation must not be null-ish or blank-only for a
        // freshly created (empty) attribute annotation.
        assertThat(result, Matchers.not(Matchers.nullValue()));
        assertThat(result.isEmpty(), Matchers.is(false));
    }

    /**
     * Creates an instance of the class under test without knowing the exact
     * constructor signature: the (possibly non public) no arg constructor is
     * preferred, otherwise a mock is used as fallback.
     */
    private static ClassAttributeAnnotation createInstance() throws Exception {
        for (final Constructor<?> constructor : ClassAttributeAnnotation.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                constructor.setAccessible(true);
                return (ClassAttributeAnnotation) constructor.newInstance();
            }
        }
        return Mockito.mock(ClassAttributeAnnotation.class);
    }
}
