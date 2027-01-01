// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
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
// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
public class PropertyAccessorR5_toString_9_SUTest {

    @Test
    public void testToString() {
        // Create an instance whose real behaviour (including toString()) is used,
        // so that the production implementation of toString() is exercised.
        final PropertyAccessorR5 accessor =
                Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        final String result = accessor.toString();

        // toString() must always deliver a usable textual representation ...
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(String.class));

        // ... and it has to be stable/repeatable for the same accessor instance.
        assertThat(accessor.toString(), Matchers.is(result));

        // ... it must not simply fall back to the identity hash representation.
        assertThat(result, Matchers.not(Matchers.equalTo(Object.class.getName() + "@"
                + Integer.toHexString(System.identityHashCode(accessor)))));
    }
}
