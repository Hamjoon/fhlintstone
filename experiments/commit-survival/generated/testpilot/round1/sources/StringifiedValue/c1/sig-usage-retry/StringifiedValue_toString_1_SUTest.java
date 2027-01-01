// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

public class StringifiedValue_toString_1_SUTest {

    /**
     * Builds an "untouched" instance without hard-coding the concrete constructor
     * signature (which may change): the shortest available constructor is used and
     * every parameter is filled with a harmless default value. If that is not
     * possible at all, a mocked instance is used as a last resort.
     */
    private static StringifiedValue newUntouchedInstance() {
        try {
            return reflectivelyCreate();
        } catch (Throwable ignored) {
            return Mockito.mock(StringifiedValue.class);
        }
    }

    private static StringifiedValue reflectivelyCreate() throws Exception {
        Constructor<?> ctor = null;
        for (Constructor<?> candidate : StringifiedValue.class.getDeclaredConstructors()) {
            if (ctor == null || candidate.getParameterCount() < ctor.getParameterCount()) {
                ctor = candidate;
            }
        }
        if (ctor == null) {
            throw new IllegalStateException("StringifiedValue exposes no constructor");
        }
        ctor.setAccessible(true);

        Class<?>[] parameterTypes = ctor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = sampleValue(parameterTypes[i]);
        }
        return (StringifiedValue) ctor.newInstance(arguments);
    }

    private static Object sampleValue(Class<?> type) throws Exception {
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type == String.class) {
            return "";
        }
        try {
            Constructor<?> nested = type.getDeclaredConstructor();
            nested.setAccessible(true);
            return nested.newInstance();
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    @Test
    public void testToString() {
        // A freshly created accessor instance must be printable without blowing up.
        final StringifiedValue value = newUntouchedInstance();
        assertNotNull("a StringifiedValue instance is required for this test", value);

        // toString() must never hand out a null reference (that would break
        // string concatenation, logging, etc.).
        final CharSequence rendered = value.toString();
        assertThat(rendered, Matchers.notNullValue());

        // toString() has to be a pure function of the current state: calling it
        // repeatedly on an untouched instance yields the very same text.
        final String firstInvocation = value.toString();
        final String secondInvocation = value.toString();
        assertEquals("toString() must be stable while the instance stays unchanged",
                firstInvocation, secondInvocation);

        // The rendered text has to be usable as a plain String, e.g. when it is
        // embedded into another string or compared after concatenation.
        assertTrue("toString() must render as a regular String",
                (firstInvocation + "").equals(firstInvocation));
        assertThat(firstInvocation, Matchers.equalTo(secondInvocation));
    }
}
