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

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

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

    /**
     * Builds an instance of the class under test without depending on the concrete
     * second constructor parameter type at compile time. The required arguments are
     * created reflectively (mocks where possible, plain instances otherwise).
     */
    private static PropertyAccessorR5 createAccessor() throws Exception {
        for (Constructor<?> ctor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = ctor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }

            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createArgument(parameterTypes[i]);
            }

            try {
                ctor.setAccessible(true);
                return (PropertyAccessorR5) ctor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        throw new IllegalStateException("Unable to instantiate "
                + PropertyAccessorR5.class.getName() + " for testing.");
    }

    private static Object createArgument(final Class<?> type) {
        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // fall through
            }
            return null;
        }

        if (!Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // fall through
            }
        }

        try {
            Constructor<?> defaultCtor = type.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            return defaultCtor.newInstance();
        } catch (Throwable ignored) {
            // fall through
        }

        return null;
    }

    @Test
    public void testToString() throws Exception {
        // Arrange: a freshly created accessor instance under test.
        final PropertyAccessorR5 accessor = createAccessor();
        assertNotNull("The accessor under test must be created successfully.", accessor);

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
// the test above fails with the following error: Note: Annotation processing is enabled because one or more processors were found
//   on the class path. A future release of javac may disable annotation processing
//   unless at least one processor is specified by name (-processor), or a search
//   path is specified (--processor-path, --processor-module-path), or annotation
//   processing is enabled explicitly (-proc:only, -proc:full).
//   Use -Xlint:-options to suppress this message.
//   Use -proc:none to disable annotation processing.
// generated/testpilot/round1/sources/PropertyAccessorR5/c1/sig-usage/PropertyAccessorR5_toString_9_SUTest.java:41: error: constructor PropertyAccessorR5 in class PropertyAccessorR5 cannot be applied to given types;
//         final PropertyAccessorR5 accessor = new PropertyAccessorR5();
//                                             ^
//   required: IAccessorCache,Property
//   found:    no arguments
//  reason: actual and formal argument lists differ in length
// 1 error
// 
// fixed test
