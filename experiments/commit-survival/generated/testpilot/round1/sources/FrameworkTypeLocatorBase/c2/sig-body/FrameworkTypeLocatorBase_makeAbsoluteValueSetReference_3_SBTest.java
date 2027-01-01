// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

public class FrameworkTypeLocatorBase_makeAbsoluteValueSetReference_3_SBTest {

    /** A reference that already carries a scheme and therefore must stay untouched. */
    private static final String ABSOLUTE_REFERENCE = "http://terminology.hl7.org/ValueSet/v3-ActCode";

    /** A plain (scheme less) reference that has to be made absolute. */
    private static final String RELATIVE_REFERENCE = "2.16.840.1.113883.2.9.3.3.5.1000";

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        FrameworkTypeLocatorBase locator = newLocator();
        assertNotNull("could not create a FrameworkTypeLocatorBase instance", locator);

        // 1) An already absolute reference is returned unchanged.
        URI expectedAbsolute = new URI(ABSOLUTE_REFERENCE);
        URI absoluteResult = locator.makeAbsoluteValueSetReference(ABSOLUTE_REFERENCE);
        assertNotNull(absoluteResult);
        assertTrue("the result of an absolute reference must be absolute", absoluteResult.isAbsolute());
        assertEquals(expectedAbsolute, absoluteResult);

        // 2) A relative reference is prefixed with the HL7 value set prefix.
        URI relativeResult = locator.makeAbsoluteValueSetReference(RELATIVE_REFERENCE);
        assertNotNull(relativeResult);
        assertTrue("a relative reference must be turned into an absolute URI", relativeResult.isAbsolute());
        assertTrue(relativeResult.toString(), relativeResult.toString().endsWith(RELATIVE_REFERENCE));

        // 3) The resulting URI is exactly prefix + reference (prefix taken from the constant itself).
        String prefix = hl7ValueSetPrefix();
        if (prefix != null) {
            assertEquals(new URI(prefix + RELATIVE_REFERENCE), relativeResult);
        }

        // 4) Every relative reference receives the very same prefix.
        String otherReference = "some-relative-value-set-reference";
        URI otherResult = locator.makeAbsoluteValueSetReference(otherReference);
        assertNotNull(otherResult);
        assertTrue(otherResult.isAbsolute());
        assertTrue(otherResult.toString(), otherResult.toString().endsWith(otherReference));
        if (prefix != null) {
            assertEquals(new URI(prefix + otherReference), otherResult);
        }
    }

    /**
     * Creates an instance of the (possibly abstract) base class: a real instance is preferred,
     * otherwise a mock that delegates to the real implementation is used.
     */
    private static FrameworkTypeLocatorBase newLocator() {
        Class<?> type = FrameworkTypeLocatorBase.class;
        if (!Modifier.isAbstract(type.getModifiers())) {
            List<Constructor<?>> constructors = new ArrayList<>(Arrays.asList(type.getDeclaredConstructors()));
            constructors.sort((a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));
            for (Constructor<?> constructor : constructors) {
                try {
                    constructor.setAccessible(true);
                    Class<?>[] parameterTypes = constructor.getParameterTypes();
                    Object[] arguments = new Object[parameterTypes.length];
                    for (int i = 0; i < parameterTypes.length; i++) {
                        arguments[i] = argument(parameterTypes[i]);
                    }
                    Object instance = constructor.newInstance(arguments);
                    initializeLoggers(type, instance);
                    return (FrameworkTypeLocatorBase) instance;
                } catch (Throwable ignored) {
                    // try the next candidate constructor
                }
            }
        }
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        initializeLoggers(type, locator);
        return locator;
    }

    /** Builds a usable argument for a constructor parameter. */
    private static Object argument(Class<?> parameterType) {
        if (parameterType.isPrimitive()) {
            if (parameterType == boolean.class) {
                return Boolean.FALSE;
            }
            if (parameterType == char.class) {
                return (char) 0;
            }
            if (parameterType == byte.class) {
                return (byte) 0;
            }
            if (parameterType == short.class) {
                return (short) 0;
            }
            if (parameterType == int.class) {
                return 0;
            }
            if (parameterType == long.class) {
                return 0L;
            }
            if (parameterType == float.class) {
                return 0F;
            }
            return (double) 0;
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            return Mockito.mock(parameterType);
        } catch (Throwable error) {
            return null;
        }
    }

    /** Makes sure that a logger field (needed by the traced implementation) is present. */
    private static void initializeLoggers(Class<?> type, Object instance) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                        continue;
                    }
                    if (field.getType().isPrimitive()) {
                        continue;
                    }
                    if (field.getName().toLowerCase(Locale.ROOT).indexOf("log") < 0) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.get(instance) == null) {
                        field.set(instance, Mockito.mock(field.getType()));
                    }
                } catch (Throwable ignored) {
                    // best effort only
                }
            }
        }
    }

    /** Reads the HL7_VALUE_SET_PREFIX constant used by the implementation. */
    private static String hl7ValueSetPrefix() {
        for (Class<?> current = FrameworkTypeLocatorBase.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField("HL7_VALUE_SET_PREFIX");
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
                // constant not accessible - fall back to the generic assertions
            }
        }
        return null;
    }
}
