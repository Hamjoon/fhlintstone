package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Constructor;
import java.util.Optional;

import org.junit.Test;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;

public class TypeFixedValue_toString_4_SBUTest {

    private static final String ELEMENT_ID = "element-1";
    private static final String VALUE_TEXT = "Hello World";

    @Test
    public void testToString() {
        // TypeFixedValue is built from five arguments:
        //   (String elementID, String name, String additionalText,
        //    TypeName typeName, Optional<StringifiedValue> value)
        // The auxiliary collaborators are filled in defensively so that the
        // instance is always usable, no matter how they are implemented.
        final TypeFixedValue fixedValue = new TypeFixedValue(
                ELEMENT_ID,
                VALUE_TEXT,
                VALUE_TEXT,
                newInstanceOrNull(TypeName.class),
                Optional.ofNullable(newInstanceOrNull(StringifiedValue.class)));

        final String rendered = fixedValue.toString();

        // the rendered representation is a non null, bracketed description
        // that starts with the type name and carries the element id
        assertNotNull("toString() must not return null", rendered);
        assertThat(rendered, Matchers.startsWith("TypeFixedValue"));
        assertThat(rendered, Matchers.containsString(ELEMENT_ID));
        assertThat(rendered, Matchers.endsWith("]"));
    }

    /**
     * Creates a best effort instance of the given type:
     * <ul>
     *     <li>enums yield their first constant,</li>
     *     <li>otherwise a constructor taking the sample text is preferred,</li>
     *     <li>followed by a no argument constructor.</li>
     * </ul>
     * If nothing fits, {@code null} is returned.
     */
    private static <T> T newInstanceOrNull(final Class<T> type) {
        if (type.isEnum()) {
            final T[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }

        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                if (constructor.getParameterCount() == 1
                        && constructor.getParameterTypes()[0] == String.class) {
                    return type.cast(constructor.newInstance(VALUE_TEXT));
                }
            } catch (final Exception ignored) {
                // try the next candidate constructor
            }
        }

        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                if (constructor.getParameterCount() == 0) {
                    return type.cast(constructor.newInstance());
                }
            } catch (final Exception ignored) {
                // try the next candidate constructor
            }
        }

        return null;
    }
}
