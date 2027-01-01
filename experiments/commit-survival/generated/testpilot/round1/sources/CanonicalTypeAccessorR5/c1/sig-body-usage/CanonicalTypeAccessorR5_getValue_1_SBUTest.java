// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CanonicalTypeAccessorR5_getValue_1_SBUTest {

    private static final String CANONICAL_URL = "http://example.com/fhir/StructureDefinition/example";

    @Test
    public void testGetValue() throws Exception {
        // given: a canonical type that actually carries a value
        final CanonicalType canonicalType = new CanonicalType(CANONICAL_URL);
        final CanonicalTypeAccessorR5 accessor = newAccessor(canonicalType);

        // when
        final Optional<String> value = accessor.getValue();

        // then
        assertThat("getValue() must never return null", value, Matchers.notNullValue());
        assertTrue("getValue() must be present when the canonical type has a value", value.isPresent());
        assertEquals(CANONICAL_URL, value.get());

        // and: a canonical type without a value results in an empty Optional
        final Optional<String> emptyValue = newAccessor(new CanonicalType((String) null)).getValue();

        assertThat("getValue() must never return null", emptyValue, Matchers.notNullValue());
        assertFalse("getValue() must be empty when the canonical type has no value", emptyValue.isPresent());
    }

    /**
     * Builds the accessor for the given delegate. Additional collaborators of the
     * accessor (e.g. an accessor cache) are replaced by mocks, so the test does not
     * depend on the exact constructor signature of the accessor.
     */
    private static CanonicalTypeAccessorR5 newAccessor(final Object delegate) throws Exception {
        for (final Constructor<?> constructor : CanonicalTypeAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (!accepts(parameterTypes, delegate)) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = parameterTypes[i].isInstance(delegate)
                            ? delegate
                            : Mockito.mock(parameterTypes[i]);
                }
                return (CanonicalTypeAccessorR5) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Could not create an instance of " + CanonicalTypeAccessorR5.class.getName());
    }

    private static boolean accepts(final Class<?>[] parameterTypes, final Object delegate) {
        for (final Class<?> parameterType : parameterTypes) {
            if (parameterType.isInstance(delegate)) {
                return true;
            }
        }
        return false;
    }
}
