// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link CanonicalTypeAccessorR4B#getValue()}.
 *
 * <p>{@code getValue()} simply forwards the content of the wrapped canonical type:
 * <ul>
 *   <li>if the canonical type {@code hasValue()} the value is wrapped into a present {@link Optional},</li>
 *   <li>otherwise an empty {@link Optional} is returned.</li>
 * </ul>
 */
public class CanonicalTypeAccessorR4B_getValue_1_SBUTest {

    private static final String CANONICAL_URL =
            "http://fhlintstone.de/StructureDefinition/specialized-patient";

    @Test
    public void testGetValue() throws Exception {
        // Instantiate the accessor under test without running any constructor
        // (the constructor signature is irrelevant for getValue()), so that the
        // real implementation of getValue() can be executed against a prepared state.
        final CanonicalTypeAccessorR4B accessor =
                Mockito.mock(CanonicalTypeAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        final Field canonicalTypeField = findField(CanonicalTypeAccessorR4B.class, "canonicalType");
        canonicalTypeField.setAccessible(true);
        final Class<?> canonicalTypeClass = canonicalTypeField.getType();

        // ---- case 1: the wrapped canonical type carries a value ----------
        final Object filledCanonicalType = newCanonicalType(canonicalTypeClass, CANONICAL_URL);
        canonicalTypeField.set(accessor, filledCanonicalType);

        final Optional<String> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("a canonical type holding a value must yield a present Optional", result.isPresent());
        assertEquals(CANONICAL_URL, result.get());
        assertThat(result, Matchers.is(Optional.of(CANONICAL_URL)));

        // ---- case 2: the wrapped canonical type is empty -----------------
        final Object emptyCanonicalType = newCanonicalType(canonicalTypeClass, null);
        canonicalTypeField.set(accessor, emptyCanonicalType);

        final Optional<String> emptyResult = accessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("an empty canonical type must yield an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.empty()));
    }

    /**
     * Creates a new instance of the canonical type stored inside the accessor and
     * fills it with the given value ({@code null} keeps it empty).
     */
    private static Object newCanonicalType(final Class<?> canonicalTypeClass, final String value) throws Exception {
        final Object instance = canonicalTypeClass.getConstructor().newInstance();
        final Method setValue = findSetValueMethod(canonicalTypeClass);
        setValue.invoke(instance, new Object[] {value});
        return instance;
    }

    private static Method findSetValueMethod(final Class<?> canonicalTypeClass) throws NoSuchMethodException {
        for (final Method method : canonicalTypeClass.getMethods()) {
            if ("setValue".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].equals(String.class)) {
                return method;
            }
        }
        throw new NoSuchMethodException(canonicalTypeClass.getName() + "#setValue(String)");
    }

    private static Field findField(final Class<?> type, final String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
