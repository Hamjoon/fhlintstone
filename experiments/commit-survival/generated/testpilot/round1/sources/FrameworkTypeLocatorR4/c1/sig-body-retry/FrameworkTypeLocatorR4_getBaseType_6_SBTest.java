// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.hl7.fhir.r4.model.Base;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Verifies that {@code FrameworkTypeLocatorR4#getBaseType()} really delivers the
 * base type {@code org.hl7.fhir.r4.model.Base}.
 *
 * <p>The test deliberately does not reference {@code com.squareup.javapoet} (that
 * library is not part of the test class path), therefore the accessor is looked up
 * and invoked reflectively and the result is compared through its textual
 * representation.</p>
 */
public class FrameworkTypeLocatorR4_getBaseType_6_SBTest {

    /** "org.hl7.fhir.r4.model.Base" - derived from the real class, never hard coded twice. */
    private static final String EXPECTED_BASE_TYPE = Base.class.getName();

    /**
     * Creates an instance whose real implementation is used, so that the production
     * code of getBaseType() is executed. A plain instantiation is preferred, a mock
     * with CALLS_REAL_METHODS is used as a fallback.
     */
    private static Object newLocator() {
        try {
            Constructor<FrameworkTypeLocatorR4> ctor =
                    FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Throwable directInstantiationFailed) {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    /** Finds a no-argument method with the given name (public/inherited first, then declared). */
    private static Method locateNoArgMethod(Object target, String name) {
        Class<?> type = target.getClass();

        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == 0) {
                method.setAccessible(true);
                return method;
            }
        }

        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // continue up the hierarchy
            }
        }

        throw new AssertionError("No no-argument method '" + name + "' found on " + type);
    }

    /** Normalises the textual representation of the returned type name. */
    private static String describe(Object value) {
        String text = String.valueOf(value).trim();
        if (text.startsWith("class ")) {
            text = text.substring("class ".length()).trim();
        }
        while (text.endsWith(";")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        return text;
    }

    @Test
    public void testGetBaseType() throws Throwable {
        Object locator = newLocator();
        assertNotNull("Could not create a FrameworkTypeLocatorR4 instance", locator);

        Method getBaseType = locateNoArgMethod(locator, "getBaseType");

        Object result;
        try {
            result = getBaseType.invoke(locator);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw (cause == null) ? e : cause;
        }

        // The returned type name must not be null ...
        assertNotNull("getBaseType() must not return null", result);

        // ... and it must denote org.hl7.fhir.r4.model.Base ...
        String actual = describe(result);
        assertTrue("getBaseType() returned an unexpected type: " + actual,
                actual.contains(EXPECTED_BASE_TYPE));

        // ... which is verified additionally by its string representation.
        assertEquals("getBaseType() must return the base type org.hl7.fhir.r4.model.Base",
                EXPECTED_BASE_TYPE, actual);
    }
}
