// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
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
// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
public class PropertyAccessorR4_toString_9_SUTest {

    @Test
    public void testToString() {
        // Build an instance whose behaviour is the production behaviour: every call -
        // including toString() - is delegated to the real implementation.
        final PropertyAccessorR4 accessor = Mockito.mock(
                PropertyAccessorR4.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // exercise the method under test
        final String description = accessor.toString();

        // toString() of an object must never be null ...
        assertNotNull("toString() must never return null", description);

        // ... and it has to identify the accessor implementation ...
        assertThat(description, Matchers.containsString("PropertyAccessor"));

        // ... and it must be stable / repeatable for the same instance.
        assertEquals("toString() must deliver the same result on repeated invocation",
                description, accessor.toString());
    }
}
