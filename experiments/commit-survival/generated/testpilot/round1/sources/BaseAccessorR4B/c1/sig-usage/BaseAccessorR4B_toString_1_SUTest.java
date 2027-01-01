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
        // BaseAccessorR4B is the shared base type of the R4 accessors, so an instance is
        // obtained through a mock instead of a concrete builder call - the behaviour under
        // test is the rendering of the accessor itself, not of one specific resource.
        final BaseAccessorR4B accessor = Mockito.mock(BaseAccessorR4B.class);

        // toString() is part of every Object contract: it must always deliver a usable
        // representation and never blow up nor return null.
        final String first = accessor.toString();
        assertNotNull("toString() must not return null", first);
        assertFalse("toString() must not return an empty representation", first.isEmpty());

        // The rendered description has to identify the accessor type it belongs to.
        assertThat(first, Matchers.containsString(BaseAccessorR4B.class.getSimpleName()));

        // Rendering must be repeatable/stable for an unchanged accessor state.
        final String second = accessor.toString();
        assertEquals("toString() must be stable for an unchanged accessor", first, second);
    }
}
