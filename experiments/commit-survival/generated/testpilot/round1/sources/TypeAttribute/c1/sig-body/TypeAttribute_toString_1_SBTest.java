package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute
// public String toString()
// @Override
//     public String toString() {
//         return "TypeAttribute [javaName=" + this.javaName + ", fhirName=" + this.fhirName + ", definition="
//                 + this.definition + "]";
//     }
public class TypeAttribute_toString_1_SBTest {

    @Test
    public void testToString() {
        // Instantiate the class under test without relying on a concrete constructor
        // signature; the real (overridden) toString() implementation is executed.
        TypeAttribute typeAttribute = Mockito.mock(TypeAttribute.class, Mockito.CALLS_REAL_METHODS);

        // Fill the attributes so that the rendered string is not composed of "null" only.
        boolean populated = setFieldValue(typeAttribute, "javaName", "Patient")
                & setFieldValue(typeAttribute, "fhirName", "Patient.name");

        String actual = typeAttribute.toString();

        assertNotNull("toString() must never return null", actual);

        if (populated) {
            assertEquals("TypeAttribute [javaName=Patient, fhirName=Patient.name, definition=null]", actual);
        } else {
            assertEquals("TypeAttribute [javaName=null, fhirName=null, definition=null]", actual);
        }

        assertThat(actual, Matchers.startsWith("TypeAttribute [javaName="));
        assertThat(actual, Matchers.containsString(", fhirName="));
        assertThat(actual, Matchers.containsString(", definition="));
        assertThat(actual, Matchers.endsWith("]"));
    }

    /**
     * Sets a (possibly private, inherited) field reflectively.
     *
     * @return true if the value could be written, false otherwise
     */
    private static boolean setFieldValue(Object target, String fieldName, Object value) {
        Class<?> type = target.getClass();
        while (type != null && type != Object.class) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return true;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (IllegalArgumentException | IllegalAccessException e) {
                return false;
            }
        }
        return false;
    }
}
