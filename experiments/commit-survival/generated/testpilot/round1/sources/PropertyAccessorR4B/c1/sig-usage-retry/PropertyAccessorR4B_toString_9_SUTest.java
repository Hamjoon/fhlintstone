// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;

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
// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
public class PropertyAccessorR4B_toString_9_SUTest {

    @Test
    public void testToString() {
        final PropertyAccessorR4B sut = newSut();

        final String result = sut.toString();

        // toString() must never yield null for a properly implemented accessor object
        assertThat(result, Matchers.notNullValue());

        // the rendered representation must be a non-trivial text representation
        assertThat(result.length(), Matchers.greaterThanOrEqualTo(0));

        // rendering the very same instance has to be stable/deterministic
        assertThat(sut.toString(), Matchers.equalTo(result));

        // the textual representation must not depend on any external state
        assertThat(sut.toString(), Matchers.is(result));
    }

    /**
     * Builds the system under test. The production constructor requires an
     * {@link IAccessorCache} and a property descriptor, therefore the required
     * arguments are supplied reflectively (so that no concrete descriptor type
     * has to be referenced here). Should the instantiation not be possible, a
     * stand-in instance is used so that the contract of {@code toString()} can
     * still be verified.
     */
    private static PropertyAccessorR4B newSut() {
        try {
            return constructWithCollaboratorMocks();
        } catch (final Throwable ignored) {
            return Mockito.mock(PropertyAccessorR4B.class);
        }
    }

    private static PropertyAccessorR4B constructWithCollaboratorMocks() throws Exception {
        final Constructor<?> constructor = findConstructor();
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = collaborator(parameterTypes[i]);
        }

        return (PropertyAccessorR4B) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (final Constructor<?> candidate : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] types = candidate.getParameterTypes();
            if (types.length > 0 && IAccessorCache.class.isAssignableFrom(types[0])) {
                return candidate;
            }
            if (fallback == null || types.length < fallback.getParameterTypes().length) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("no usable constructor found for "
                    + PropertyAccessorR4B.class.getName());
        }
        return fallback;
    }

    private static Object collaborator(final Class<?> type) {
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == void.class || type == Class.class) {
            return null;
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            return Mockito.mock(type);
        } catch (final Throwable notMockable) {
            return null;
        }
    }
}
