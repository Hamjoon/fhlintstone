// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link CanonicalTypeAccessorR4B#getValue()}.
 *
 * <p>{@code getValue()} only forwards the state of the wrapped canonical type:
 * <pre>
 *   canonicalType.hasValue() == true  -&gt; Optional.of(canonicalType.getValue())
 *   canonicalType.hasValue() == false -&gt; Optional.empty()
 * </pre>
 */
public class CanonicalTypeAccessorR4B_getValue_1_SBTest {

    private static final String CANONICAL_URL =
            "http://example.org/fhir/StructureDefinition/patient";

    @Test
    public void testGetValue() throws Exception {
        // The accessor delegates to its 'canonicalType' member, therefore a stubbed
        // stand-in for that member is injected into the accessor under test.
        Class<?> canonicalTypeClass = canonicalTypeClass();
        Object canonicalType = Mockito.mock(canonicalTypeClass);

        Method hasValue = canonicalTypeClass.getMethod("hasValue");
        Method getValue = canonicalTypeClass.getMethod("getValue");

        CanonicalTypeAccessorR4B accessor = newAccessor(canonicalType);
        setCanonicalType(accessor, canonicalType);

        // --- the canonical type carries a value -------------------------------
        Mockito.when(((Boolean) hasValue.invoke(canonicalType))).thenReturn(Boolean.TRUE);
        Mockito.when(((String) getValue.invoke(canonicalType))).thenReturn(CANONICAL_URL);

        Optional<String> value = accessor.getValue();

        assertTrue("getValue() must return a present Optional when the canonical type has a value",
                value.isPresent());
        assertEquals(CANONICAL_URL, value.get());
        assertThat(value, Matchers.equalTo(Optional.of(CANONICAL_URL)));

        // --- the canonical type is empty --------------------------------------
        Mockito.when(((Boolean) hasValue.invoke(canonicalType))).thenReturn(Boolean.FALSE);

        Optional<String> empty = accessor.getValue();

        assertFalse("getValue() must return an empty Optional when the canonical type has no value",
                empty.isPresent());
        assertThat(empty, Matchers.equalTo(Optional.<String>empty()));
    }

    /** Returns the declared type of the accessor's {@code canonicalType} member. */
    private static Class<?> canonicalTypeClass() throws Exception {
        return canonicalTypeField().getType();
    }

    private static Field canonicalTypeField() throws Exception {
        Field field = CanonicalTypeAccessorR4B.class.getDeclaredField("canonicalType");
        field.setAccessible(true);
        return field;
    }

    /** Makes sure the accessor works with the given value holder. */
    private static void setCanonicalType(CanonicalTypeAccessorR4B accessor, Object canonicalType)
            throws Exception {
        canonicalTypeField().set(accessor, canonicalType);
    }

    /** Creates the accessor, preferring a constructor that accepts the value holder. */
    private static CanonicalTypeAccessorR4B newAccessor(Object canonicalType) throws Exception {
        for (Constructor<?> constructor : CanonicalTypeAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(canonicalType)) {
                constructor.setAccessible(true);
                return (CanonicalTypeAccessorR4B) constructor.newInstance(canonicalType);
            }
        }

        // No constructor takes the value holder: create the instance without running
        // any constructor and inject the holder afterwards.
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Object unsafe = unsafeField.get(null);
        Method allocateInstance = unsafe.getClass().getMethod("allocateInstance", Class.class);
        return (CanonicalTypeAccessorR4B) allocateInstance.invoke(unsafe,
                CanonicalTypeAccessorR4B.class);
    }
}
