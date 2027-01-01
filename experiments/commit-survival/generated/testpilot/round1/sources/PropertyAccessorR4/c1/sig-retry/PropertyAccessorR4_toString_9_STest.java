// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
public class PropertyAccessorR4_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4 accessor = newPropertyAccessorR4();

        String result = accessor.toString();

        // toString() must always deliver a usable String ...
        assertNotNull("toString() must never return null", result);
        assertFalse("toString() must not return an empty String", result.trim().isEmpty());

        // ... and it must be stable, i.e. repeated calls deliver the same value.
        assertEquals("toString() must return the same value on repeated calls",
                result, accessor.toString());
    }

    /**
     * Creates an instance of the class under test without depending on a
     * concrete constructor signature.
     * <p>
     * The previous version of this helper filled every reference parameter with
     * {@code null}. The class under test however keeps the wrapped FHIR
     * resource (e.g. {@code org.hl7.fhir.r4.model.Property}) and dereferences it
     * inside {@code toString()}, which led to
     * {@code NullPointerException: Cannot invoke "...Property.toString()"
     * because "this.property" is null}.
     * <p>
     * Therefore every parameter is now supplied with a meaningful value:
     * primitives get their default value, classes/interfaces/enums/arrays are
     * instantiated through a no-arg constructor, an enum constant, an empty
     * array or - as a last resort - a Mockito mock. Constructors that cannot be
     * satisfied (or whose instance immediately fails on {@code toString()}) are
     * skipped.
     */
    private static PropertyAccessorR4 newPropertyAccessorR4() throws Exception {
        List<String> problems = new ArrayList<String>();

        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Object[] arguments = argumentsFor(constructor.getParameterTypes());
                PropertyAccessorR4 instance =
                        (PropertyAccessorR4) constructor.newInstance(arguments);

                // sanity check: the instance must already survive toString()
                if (instance.toString() == null) {
                    problems.add(constructor.toString() + " -> toString() returned null");
                    continue;
                }
                return instance;
            } catch (Throwable error) {
                problems.add(constructor.toString() + " -> " + error);
            }
        }

        throw new IllegalStateException("Unable to instantiate "
                + PropertyAccessorR4.class.getName() + "; tried: " + problems);
    }

    /**
     * Builds a usable argument for the given parameter type.
     */
    private static Object[] argumentsFor(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> type) {
        if (type.isPrimitive()) {
            return defaultValueFor(type);
        }

        // enums: use the first constant
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }

        // arrays: use an empty array
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }

        // classes with a (possibly private) no-arg constructor: instantiate them
        try {
            Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (Throwable ignored) {
            // fall through
        }

        // interfaces / abstract classes / classes without no-arg ctor: mock them
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) {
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
