// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.util.Optional;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class CanonicalTypeAccessorR5_getValue_1_SBTest {

    private static final String CANONICAL_URL = "http://example.org/fhir/StructureDefinition/example";

    /**
     * Tests {@link CanonicalTypeAccessorR5#getValue()}:
     * <ul>
     *   <li>if the wrapped canonical type has a value -> Optional.of(value)</li>
     *   <li>if the wrapped canonical type has no value -> Optional.empty()</li>
     * </ul>
     */
    @Test
    public void testGetValue() throws Exception {
        // Create the accessor without executing its constructor, so that the test
        // only exercises the behaviour of getValue().
        CanonicalTypeAccessorR5 accessor =
                Mockito.mock(CanonicalTypeAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        Field canonicalTypeField = findField(CanonicalTypeAccessorR5.class, "canonicalType");
        canonicalTypeField.setAccessible(true);
        Class<?> canonicalTypeClass = canonicalTypeField.getType();

        // 1) the wrapped canonical type carries a value
        canonicalTypeField.set(accessor, stubbedCanonicalType(canonicalTypeClass, true, CANONICAL_URL));

        Optional<String> resultWithValue = accessor.getValue();

        assertNotNull("getValue() must never return null", resultWithValue);
        assertTrue("getValue() must return a value if the canonical type has one", resultWithValue.isPresent());
        assertThat(resultWithValue.get(), Matchers.equalTo(CANONICAL_URL));

        // 2) the wrapped canonical type carries no value
        canonicalTypeField.set(accessor, stubbedCanonicalType(canonicalTypeClass, false, null));

        Optional<String> resultWithoutValue = accessor.getValue();

        assertNotNull("getValue() must never return null", resultWithoutValue);
        assertFalse("getValue() must return an empty optional if the canonical type has no value",
                resultWithoutValue.isPresent());
    }

    /**
     * Builds a stand-in for the wrapped canonical type which answers
     * {@code hasValue()} with {@code hasValue} and {@code getValue()} with {@code value}.
     */
    private static Object stubbedCanonicalType(final Class<?> canonicalTypeClass,
                                               final boolean hasValue,
                                               final String value) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String methodName = invocation.getMethod().getName();
                if ("hasValue".equals(methodName)) {
                    return Boolean.valueOf(hasValue);
                }
                if ("getValue".equals(methodName)) {
                    return value;
                }
                return null;
            }
        };
        return Mockito.mock(canonicalTypeClass, answer);
    }

    /**
     * Looks the given field up in the given type or one of its super types.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException alreadyChecked) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
