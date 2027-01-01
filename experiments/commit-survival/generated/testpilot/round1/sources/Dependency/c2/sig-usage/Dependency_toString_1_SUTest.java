// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Constructor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.Dependency;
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
// de.fhlintstone.fhir.dependencies.Dependency
// public String toString()
public class Dependency_toString_1_SUTest {

    @Test
    public void testToString() throws Exception {
        final Dependency dependency = newDependency();

        // toString() must be callable without throwing and must deliver a textual representation.
        final String result = dependency.toString();

        assertThat("toString() must never return null", result, Matchers.notNullValue());
        assertThat("toString() must be repeatable/stable", dependency.toString(), Matchers.equalTo(result));
        assertThat("toString() must describe the Dependency type",
                result, Matchers.containsString(Dependency.class.getSimpleName()));
    }

    /**
     * Creates a Dependency instance in a way that works for the different possible shapes of the
     * type (enum constant, class with a no-arg constructor or a type that has to be stubbed).
     */
    private static Dependency newDependency() throws Exception {
        if (Dependency.class.isEnum()) {
            final Object[] constants = Dependency.class.getEnumConstants();
            assertNotNull("Dependency must declare at least one constant", constants);
            assertTrue("Dependency must declare at least one constant", constants.length > 0);
            return (Dependency) constants[0];
        }

        try {
            final Constructor<Dependency> constructor = Dependency.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException reflectiveProblem) {
            final Dependency stub = Mockito.mock(Dependency.class);
            Mockito.doCallRealMethod().when(stub).toString();
            return stub;
        }
    }
}
