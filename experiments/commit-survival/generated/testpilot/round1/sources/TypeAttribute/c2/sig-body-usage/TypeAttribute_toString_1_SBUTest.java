package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Field;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;

public class TypeAttribute_toString_1_SBUTest {

    private static final String JAVA_NAME = "myJavaName";
    private static final String FHIR_NAME = "myFhirName";
    private static final String DEFINITION = "myDefinition";

    @Test
    public void testToString() {
        // The instance is created without running the constructor, so that the real toString() implementation
        // of TypeAttribute is executed on an object whose attributes can be prepared afterwards.
        final TypeAttribute typeAttribute = Mockito.mock(TypeAttribute.class, Mockito.CALLS_REAL_METHODS);

        prepareField(typeAttribute, "javaName", JAVA_NAME);
        prepareField(typeAttribute, "fhirName", FHIR_NAME);
        prepareField(typeAttribute, "definition", DEFINITION);

        final String expected = "TypeAttribute [javaName=" + readField(typeAttribute, "javaName")
                + ", fhirName=" + readField(typeAttribute, "fhirName")
                + ", definition=" + readField(typeAttribute, "definition") + "]";

        assertThat(typeAttribute.toString(), Matchers.is(expected));
    }

    /**
     * Writes the given value into the attribute, as far as the attribute is backed by a {@code String} field.
     */
    private static void prepareField(final Object target, final String name, final String value) {
        try {
            final Field field = TypeAttribute.class.getDeclaredField(name);
            field.setAccessible(true);
            if (String.class.equals(field.getType())) {
                field.set(target, value);
            }
        } catch (final ReflectiveOperationException exception) {
            // The attribute is not backed by a String field - its current value is used instead.
        }
    }

    /**
     * Reads the current value of the given attribute as it is rendered by {@code toString()}.
     */
    private static String readField(final Object target, final String name) {
        try {
            final Field field = TypeAttribute.class.getDeclaredField(name);
            field.setAccessible(true);
            return String.valueOf(field.get(target));
        } catch (final ReflectiveOperationException exception) {
            return "null";
        }
    }
}
