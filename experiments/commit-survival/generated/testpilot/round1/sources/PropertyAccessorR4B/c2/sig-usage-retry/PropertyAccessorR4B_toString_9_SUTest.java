// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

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

    /**
     * PropertyAccessorR4B does not offer a no-args constructor anymore, it requires an
     * {@link IAccessorCache} and a property instance. Both dependencies are supplied as
     * mocks so that the accessor can be created without knowing the concrete property type.
     */
    private static PropertyAccessorR4B createAccessor() {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            if (candidate.getParameterTypes().length == 2) {
                constructor = candidate;
                break;
            }
        }

        assertNotNull("PropertyAccessorR4B is expected to provide a two argument constructor", constructor);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }

        try {
            constructor.setAccessible(true);
            return (PropertyAccessorR4B) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new AssertionError("Unable to instantiate PropertyAccessorR4B", e);
        }
    }

    private static Object createArgument(final Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return Character.valueOf('\u0000');
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0.0f);
            }
            if (type == double.class) {
                return Double.valueOf(0.0d);
            }
            return null;
        }

        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable t) {
            return Mockito.mock(type);
        }
    }

    @Test
    public void testToString() {
        final PropertyAccessorR4B accessor = createAccessor();

        final String result = accessor.toString();

        // toString() must never yield null for a freshly created accessor
        assertThat(result, Matchers.notNullValue());

        // repeated invocations on the same instance must deliver a stable representation
        assertEquals(result, accessor.toString());

        // the textual representation identifies the accessor type
        assertThat(result, Matchers.containsString(PropertyAccessorR4B.class.getSimpleName()));
    }
}
