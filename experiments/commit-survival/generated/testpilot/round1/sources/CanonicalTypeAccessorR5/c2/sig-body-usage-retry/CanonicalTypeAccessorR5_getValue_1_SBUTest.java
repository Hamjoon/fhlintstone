// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Verifies {@link CanonicalTypeAccessorR5#getValue()}, which maps a wrapped canonical type onto
 * an {@code Optional<String>}: a populated canonical type is unwrapped into a present value while
 * an empty canonical type is mapped onto {@link Optional#empty()}.
 */
public class CanonicalTypeAccessorR5_getValue_1_SBUTest {

    private static final String CANONICAL_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @Test
    public void testGetValue() throws Exception {
        // given: a canonical type that really carries a value
        final CanonicalTypeAccessorR5 populatedAccessor = accessorWrapping(CANONICAL_URL);

        // when
        final Optional<String> populatedValue = populatedAccessor.getValue();

        // then
        assertTrue("A canonical type holding a value must be reported as present.",
                populatedValue.isPresent());
        assertThat(populatedValue.get(), Matchers.is(CANONICAL_URL));

        // given: a canonical type that holds no value at all
        final CanonicalTypeAccessorR5 emptyAccessor = accessorWrapping(null);

        // when
        final Optional<String> emptyValue = emptyAccessor.getValue();

        // then
        assertFalse("A canonical type without a value must be reported as absent.",
                emptyValue.isPresent());
        assertThat(emptyValue, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds an accessor whose wrapped canonical type carries the given value
     * ({@code null} builds an empty canonical type).
     */
    private static CanonicalTypeAccessorR5 accessorWrapping(final String value) throws Exception {
        final Object canonicalType = newCanonicalType(value);
        final CanonicalTypeAccessorR5 accessor = newAccessor(canonicalType);
        // make sure the wrapped type is in place, whatever the constructor did
        injectCanonicalType(accessor, canonicalType);
        return accessor;
    }

    private static Object newCanonicalType(final String value) throws Exception {
        final Class<?> canonicalTypeClass = resolveCanonicalTypeClass();
        if (value == null) {
            return canonicalTypeClass.getDeclaredConstructor().newInstance();
        }
        try {
            return canonicalTypeClass.getConstructor(String.class).newInstance(value);
        } catch (final NoSuchMethodException e) {
            final Object canonicalType = canonicalTypeClass.getDeclaredConstructor().newInstance();
            final Method setValue = canonicalTypeClass.getMethod("setValue", String.class);
            setValue.invoke(canonicalType, value);
            return canonicalType;
        }
    }

    private static Class<?> resolveCanonicalTypeClass() {
        try {
            return Class.forName("org.hl7.fhir.r5.model.CanonicalType");
        } catch (final ClassNotFoundException e) {
            try {
                return CanonicalTypeAccessorR5.class.getDeclaredField("canonicalType").getType();
            } catch (final NoSuchFieldException f) {
                throw new IllegalStateException("Cannot resolve the wrapped canonical type", f);
            }
        }
    }

    private static CanonicalTypeAccessorR5 newAccessor(final Object canonicalType) throws Exception {
        final List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(CanonicalTypeAccessorR5.class.getDeclaredConstructors()));
        constructors.sort((first, second) ->
                Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(canonicalType)) {
                    arguments[i] = canonicalType;
                } else if (parameterTypes[i].isInterface()) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                } else {
                    arguments[i] = null;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                final Object instance = constructor.newInstance(arguments);
                if (instance instanceof CanonicalTypeAccessorR5) {
                    return (CanonicalTypeAccessorR5) instance;
                }
            } catch (final ReflectiveOperationException | RuntimeException e) {
                // this constructor cannot be used - try the next candidate
            }
        }
        throw new IllegalStateException(
                "Unable to instantiate " + CanonicalTypeAccessorR5.class.getName());
    }

    private static void injectCanonicalType(final CanonicalTypeAccessorR5 accessor,
                                            final Object canonicalType) {
        for (final Field field : candidateFields(canonicalType)) {
            try {
                field.setAccessible(true);
                field.set(accessor, canonicalType);
                return;
            } catch (final RuntimeException e) {
                // try the next candidate field
            }
        }
        // the constructor already supplied the canonical type - nothing left to do
    }

    private static List<Field> candidateFields(final Object canonicalType) {
        final List<Field> candidates = new ArrayList<>();
        for (final Field field : CanonicalTypeAccessorR5.class.getDeclaredFields()) {
            if (field.getType().isInstance(canonicalType)
                    || "canonicalType".equals(field.getName())) {
                candidates.add(field);
            }
        }
        return candidates;
    }
}
