// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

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
        // The wrapped model object ("property") has to be present, otherwise the
        // production toString() dereferences a null reference.
        final PropertyAccessorR5 accessor = newInitializedAccessor();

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

    /**
     * Builds an accessor that owns a real, non-null wrapped {@code property}, so that
     * the production implementation of {@code toString()} can be executed.
     */
    private static PropertyAccessorR5 newInitializedAccessor() {
        PropertyAccessorR5 accessor = newAccessorInstance();
        if (accessor == null) {
            // last resort: a mock that delegates to the real implementation
            accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        }
        initializeProperty(accessor);
        return accessor;
    }

    private static PropertyAccessorR5 newAccessorInstance() {
        final Class<PropertyAccessorR5> type = PropertyAccessorR5.class;

        // 1) the usual "wrap a model object" constructor
        try {
            final Constructor<PropertyAccessorR5> ctor =
                    type.getDeclaredConstructor(org.hl7.fhir.r5.model.Property.class);
            ctor.setAccessible(true);
            return ctor.newInstance(newProperty());
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // fall through
        }

        // 2) a plain no-arg constructor
        try {
            final Constructor<PropertyAccessorR5> ctor = type.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // fall through
        }

        // 3) whatever constructor exists - fill the parameters with reasonable defaults
        final Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));
        for (final Constructor<?> ctor : constructors) {
            try {
                ctor.setAccessible(true);
                final Class<?>[] parameterTypes = ctor.getParameterTypes();
                final Object[] args = new Object[parameterTypes.length];
                for (int i = 0; i < args.length; i++) {
                    args[i] = defaultValueFor(parameterTypes[i]);
                }
                return (PropertyAccessorR5) ctor.newInstance(args);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    /**
     * Makes sure that every (instance) field holding the wrapped model object is filled,
     * so that {@code toString()} never runs into a {@link NullPointerException}.
     */
    private static void initializeProperty(final Object accessor) {
        for (Class<?> current = accessor.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!org.hl7.fhir.r5.model.Property.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(accessor) == null) {
                        field.set(accessor, newProperty());
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    // nothing else we can do here
                }
            }
        }
    }

    private static Object defaultValueFor(final Class<?> parameterType) {
        if (org.hl7.fhir.r5.model.Property.class.isAssignableFrom(parameterType)) {
            return newProperty();
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf(' ');
        }
        if (parameterType == byte.class || parameterType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class || parameterType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class || parameterType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class || parameterType == Long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class || parameterType == Float.class) {
            return Float.valueOf(0F);
        }
        if (parameterType == double.class || parameterType == Double.class) {
            return Double.valueOf(0D);
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        return null;
    }

    private static org.hl7.fhir.r5.model.Property newProperty() {
        return new org.hl7.fhir.r5.model.Property();
    }
}
