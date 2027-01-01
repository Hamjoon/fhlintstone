// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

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
        // Arrange: a freshly created accessor instance under test.
        final PropertyAccessorR5 accessor = new PropertyAccessorR5();

        // Act: invoke the method under test twice, so that a state dependent or
        // otherwise unstable implementation would become visible.
        final String firstCall = accessor.toString();
        final String secondCall = accessor.toString();

        // Assert: toString() must always deliver a usable, non null representation
        // and must not change its result between consecutive invocations.
        assertThat("toString() must never return null", firstCall, Matchers.notNullValue());
        assertThat("toString() must never return null", secondCall, Matchers.notNullValue());
        assertEquals("toString() must return a stable representation", firstCall, secondCall);

        // The textual representation must at least identify the accessor type itself.
        assertThat(firstCall, Matchers.containsString(PropertyAccessorR5.class.getSimpleName()));
    }
}
