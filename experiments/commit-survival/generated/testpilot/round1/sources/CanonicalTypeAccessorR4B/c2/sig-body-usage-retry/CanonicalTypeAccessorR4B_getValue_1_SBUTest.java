package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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
     *
     * <p>The value is applied by the first strategy that works:
     * <ol>
     *   <li>a {@code setValue(..)} method (the declared parameter type may be the
     *       erased generic type {@code Object}, because the setter is inherited from
     *       {@code PrimitiveType<T>}),</li>
     *   <li>a constructor taking the value,</li>
     *   <li>direct access to the internal value field.</li>
     * </ol>
     */
    private static Object newCanonicalType(final Class<?> canonicalTypeClass, final String value) throws Exception {
        final Method setValue = findSetValueMethod(canonicalTypeClass);
        if (setValue != null) {
            final Object instance = canonicalTypeClass.getConstructor().newInstance();
            setValue.invoke(instance, new Object[] {value});
            return instance;
        }

        final Constructor<?> valueConstructor = findValueConstructor(canonicalTypeClass);
        if (valueConstructor != null) {
            return valueConstructor.newInstance(new Object[] {value});
        }

        final Object instance = canonicalTypeClass.getConstructor().newInstance();
        setInternalValue(instance, value);
        return instance;
    }

    /**
     * Looks for a {@code setValue(..)} method accepting a {@link String}.
     *
     * <p>Because the setter is inherited from the generic {@code PrimitiveType<T>}
     * class, the erased parameter type is {@code Object} - therefore the parameter
     * type is only required to be assignable from {@link String}.
     */
    private static Method findSetValueMethod(final Class<?> canonicalTypeClass) {
        Method bridgeFallback = null;
        for (final Method method : canonicalTypeClass.getMethods()) {
            if (!"setValue".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            final Class<?> parameterType = method.getParameterTypes()[0];
            if (!parameterType.isAssignableFrom(String.class)) {
                continue;
            }
            if (!method.isBridge() && !method.isSynthetic()) {
                makeAccessible(method);
                return method;
            }
            if (bridgeFallback == null) {
                bridgeFallback = method;
            }
        }
        if (bridgeFallback != null) {
            makeAccessible(bridgeFallback);
        }
        return bridgeFallback;
    }

    private static Constructor<?> findValueConstructor(final Class<?> canonicalTypeClass) {
        for (final Constructor<?> constructor : canonicalTypeClass.getConstructors()) {
            if (constructor.getParameterCount() == 1
                    && constructor.getParameterTypes()[0].isAssignableFrom(String.class)) {
                makeAccessible(constructor);
                return constructor;
            }
        }
        return null;
    }

    private static void setInternalValue(final Object instance, final String value) throws Exception {
        final Field field = findValueField(instance.getClass());
        if (field == null) {
            throw new IllegalStateException("Unable to set the value of " + instance.getClass().getName());
        }
        field.setAccessible(true);
        field.set(instance, value);
    }

    private static Field findValueField(final Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (final Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                final String name = field.getName();
                final Class<?> fieldType = field.getType();
                if (("myValue".equals(name) || "value".equals(name))
                        && (fieldType.equals(String.class) || fieldType.equals(Object.class))) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static void makeAccessible(final java.lang.reflect.AccessibleObject member) {
        try {
            member.setAccessible(true);
        } catch (final RuntimeException ignored) {
            // not essential - the member is usually public anyway
        }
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
