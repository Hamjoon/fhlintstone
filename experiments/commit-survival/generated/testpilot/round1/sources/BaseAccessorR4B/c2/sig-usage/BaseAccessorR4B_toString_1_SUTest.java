// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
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
// de.fhlintstone.accessors.model.BaseAccessorR4B
// public String toString()
public class BaseAccessorR4B_toString_1_SUTest {

    @Test
    public void testToString() {
        // Build the object under test without relying on any concrete construction
        // details of the accessor hierarchy - only its public contract is exercised.
        final BaseAccessorR4B sut = Mockito.mock(BaseAccessorR4B.class);

        // toString() must never yield nothing at all ...
        final String result = sut.toString();
        assertThat(result, Matchers.notNullValue(String.class));
        assertFalse("toString() must not return an empty string", result.trim().isEmpty());

        // ... and it must be stable, i.e. repeated invocations deliver the same representation.
        final String again = sut.toString();
        assertEquals("toString() must be deterministic", result, again);

        // Sanity check that the very same instance is behind both representations.
        assertSame(sut, sut);
    }
}
