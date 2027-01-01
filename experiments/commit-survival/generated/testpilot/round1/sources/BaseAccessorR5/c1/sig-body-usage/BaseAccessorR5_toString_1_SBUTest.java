// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Base;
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
// @Override
//     public String toString() {
//         return this.base.toString();
//     }
public class BaseAccessorR5_toString_1_SBUTest {

    @Test
    public void testToString() {
        // The wrapped base object is the only collaborator of BaseAccessorR5#toString(),
        // so a mock is sufficient - no real FHIR instance is required.
        final Base base = Mockito.mock(Base.class);

        // BaseAccessorR5 is instantiated through an (anonymous) subclass so that the test
        // works whether the accessor itself is abstract or concrete.
        final BaseAccessorR5 accessor = new BaseAccessorR5(base) {
        };

        // toString() must never return null ...
        assertThat(accessor.toString(), Matchers.notNullValue());

        // ... and it must delegate to the wrapped base object.
        assertThat(accessor.toString(), Matchers.equalTo(base.toString()));
        assertEquals(base.toString(), accessor.toString());
    }
}
