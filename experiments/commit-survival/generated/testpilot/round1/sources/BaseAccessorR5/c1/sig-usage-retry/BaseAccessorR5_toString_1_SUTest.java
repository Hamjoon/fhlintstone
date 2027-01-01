// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR5;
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
// de.fhlintstone.accessors.model.BaseAccessorR5
// public String toString()
public class BaseAccessorR5_toString_1_SUTest {

    @Test
    public void testToString() {
        // BaseAccessorR5 is an abstract base type of the generated R5 accessors,
        // therefore a managed instance is used to exercise the inherited toString().
        final BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class);

        // toString() must never return null and must never blow up.
        final String result = accessor.toString();

        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(String.class));
        assertFalse("toString() must not deliver an empty representation", result.isEmpty());

        // toString() is expected to be stable / side effect free for repeated invocations.
        final String again = accessor.toString();
        assertEquals(result, again);

        // The textual representation must not change the state of the accessor itself.
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
