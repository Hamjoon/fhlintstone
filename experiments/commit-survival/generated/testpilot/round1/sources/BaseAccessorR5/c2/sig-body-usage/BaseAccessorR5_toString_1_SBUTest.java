// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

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
    public void testToString() throws Exception {
        // BaseAccessorR5#toString() only forwards to the wrapped HAPI R5 resource ("base").
        // An instance is created without running any constructor (so no surrounding object
        // graph is required) while CALLS_REAL_METHODS guarantees that the real implementation
        // of toString() - and not a stubbed one - is executed.
        final BaseAccessorR5 accessor = Mockito.mock(BaseAccessorR5.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // Locate the wrapped base resource, no matter in which type of the hierarchy it lives.
        Field baseField = null;
        for (Class<?> type = BaseAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                baseField = type.getDeclaredField("base");
                break;
            } catch (NoSuchFieldException ignored) {
                // keep searching in the next super type
            }
        }

        assertNotNull("BaseAccessorR5 is expected to wrap a base resource in the 'base' field", baseField);
        baseField.setAccessible(true);

        // Stand-in for the wrapped resource; its string representation is known/referenceable.
        final Object base = Mockito.mock(baseField.getType());
        baseField.set(accessor, base);

        // The accessor must hand out exactly the string representation of its base resource.
        assertThat(accessor.toString(), Matchers.equalTo(base.toString()));
    }
}
