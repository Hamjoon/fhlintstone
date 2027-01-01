// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public String toString()
public class TypeFixedValue_toString_4_SUTest {

    @Test
    public void testToString() throws Exception {
        final TypeFixedValue fixedValue = newTypeFixedValue();

        final String rendered = fixedValue.toString();

        // toString() of a value holder must always deliver a usable textual representation ...
        assertThat("toString() must not return null", rendered, Matchers.notNullValue());
        // ... and it has to be deterministic, i.e. repeated invocations render the very same text.
        assertEquals("toString() must be stable across invocations", rendered, fixedValue.toString());
    }

    /**
     * Builds a {@link TypeFixedValue} instance without depending on a concrete constructor signature:
     * enums are taken from their constants, abstract types/interfaces are mocked and every other
     * declaration is instantiated through its first constructible constructor using neutral arguments.
     */
    private static TypeFixedValue newTypeFixedValue() throws Exception {
        if (TypeFixedValue.class.isEnum()) {
            return TypeFixedValue.class.getEnumConstants()[0];
        }
        if (TypeFixedValue.class.isInterface() || Modifier.isAbstract(TypeFixedValue.class.getModifiers())) {
            return Mockito.mock(TypeFixedValue.class);
        }

        for (final Constructor<?> constructor : TypeFixedValue.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = neutralValueOf(parameterTypes[i]);
            }
            try {
                constructor.setAccessible(true);
                final TypeFixedValue instance = (TypeFixedValue) constructor.newInstance(arguments);
                // Even a successfully created instance may still carry uninitialised members
                // (e.g. an Optional that toString() dereferences), so top them up afterwards.
                fillUnsetMembers(instance);
                return instance;
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // this candidate cannot be built - try the next declared constructor
            }
        }
        throw new IllegalStateException("TypeFixedValue offers no constructible instance");
    }

    /**
     * Replaces every still unset instance member with a harmless neutral value so that
     * {@code toString()} never runs into a {@link NullPointerException}.
     */
    private static void fillUnsetMembers(final Object instance) {
        for (Class<?> type = instance.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(instance) == null) {
                        final Object replacement = neutralValueOf(field.getType());
                        if (replacement != null) {
                            field.set(instance, replacement);
                        }
                    }
                } catch (final ReflectiveOperationException | RuntimeException ignored) {
                    // read-only or inaccessible member - leave it untouched
                }
            }
        }
    }

    /**
     * Delivers a neutral, non-null value for the given type whenever one can be determined.
     */
    private static Object neutralValueOf(final Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "";
            }
            if (Optional.class.equals(type)) {
                return Optional.empty();
            }
            if (List.class.isAssignableFrom(type)) {
                return Collections.emptyList();
            }
            if (Set.class.isAssignableFrom(type)) {
                return Collections.emptySet();
            }
            if (Collection.class.isAssignableFrom(type)) {
                return Collections.emptyList();
            }
            if (Map.class.isAssignableFrom(type)) {
                return Collections.emptyMap();
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (type.isEnum()) {
                final Object[] constants = type.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    return constants[0];
                }
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
