// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.hl7.fhir.r4.model.Base;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Test for {@code FrameworkTypeLocatorR4#getBaseType()}.
 * <p>
 * The original version of this test referenced {@code com.squareup.javapoet.TypeName} and
 * {@code com.squareup.javapoet.ClassName} directly, which are not available on the test class path.
 * Therefore the returned value is now inspected purely through reflection, which keeps the same
 * expectations (a non null type name referring to {@code org.hl7.fhir.r4.model.Base}) without
 * requiring the missing dependency.
 */
public class FrameworkTypeLocatorR4_getBaseType_6_SBTest {

    /**
     * Creates an instance of the class under test. If a no-argument constructor is available it is used,
     * otherwise a stub is created that delegates to the real implementation (the tested method does not
     * rely on any injected state).
     */
    @SuppressWarnings("unchecked")
    private static FrameworkTypeLocatorR4 createLocator() throws Exception {
        try {
            Constructor<FrameworkTypeLocatorR4> ctor =
                    (Constructor<FrameworkTypeLocatorR4>) FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (NoSuchMethodException noDefaultCtor) {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        }
    }

    private static Method findGetBaseType(Class<?> type) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredMethod("getBaseType");
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException("No method 'getBaseType()' found on " + type.getName());
    }

    private static Object invokeGetBaseType(FrameworkTypeLocatorR4 locator) throws Exception {
        Method method = findGetBaseType(locator.getClass());
        method.setAccessible(true);
        try {
            return method.invoke(locator);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    /**
     * Determines the canonical name of the returned type name without depending on the concrete
     * type name implementation. Supports plain {@link Class} objects as well as type name objects
     * exposing a {@code canonicalName()} accessor.
     */
    private static String canonicalNameOf(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Class) {
            return ((Class<?>) value).getName();
        }
        for (String candidate : new String[]{"canonicalName", "getCanonicalName"}) {
            try {
                Method method = value.getClass().getMethod(candidate);
                method.setAccessible(true);
                Object result = method.invoke(value);
                if (result != null) {
                    return String.valueOf(result);
                }
            } catch (Exception ignored) {
                // try the next accessor
            }
        }
        return String.valueOf(value);
    }

    private static String simpleNameOf(Object value, String canonicalName) {
        if (value != null && !(value instanceof Class)) {
            for (String candidate : new String[]{"simpleName", "getSimpleName"}) {
                try {
                    Method method = value.getClass().getMethod(candidate);
                    method.setAccessible(true);
                    Object result = method.invoke(value);
                    if (result != null) {
                        return String.valueOf(result);
                    }
                } catch (Exception ignored) {
                    // try the next accessor
                }
            }
        }
        int lastDot = canonicalName.lastIndexOf('.');
        return lastDot >= 0 ? canonicalName.substring(lastDot + 1) : canonicalName;
    }

    private static Boolean booleanFlag(Object value, String methodName) {
        if (value == null) {
            return null;
        }
        try {
            Method method = value.getClass().getMethod(methodName);
            method.setAccessible(true);
            Object result = method.invoke(value);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
        } catch (Exception ignored) {
            // accessor not available - nothing to verify
        }
        return null;
    }

    @Test
    public void testGetBaseType() throws Exception {
        FrameworkTypeLocatorR4 locator = createLocator();

        Object baseType = invokeGetBaseType(locator);

        // the locator must return a type name at all
        assertThat(baseType, is(notNullValue()));

        // it refers to the framework base type org.hl7.fhir.r4.model.Base
        String canonicalName = canonicalNameOf(baseType);
        assertThat(canonicalName, is(notNullValue()));
        assertThat(canonicalName, is(equalTo(Base.class.getName())));
        assertThat(canonicalName, endsWith(".Base"));

        // the returned type name is a plain class type named 'Base'
        assertEquals("Base", simpleNameOf(baseType, canonicalName));

        // if the type name exposes an 'isClass' flag it must be a plain (non parameterized) class type
        Boolean isClass = booleanFlag(baseType, "isClass");
        if (isClass != null) {
            assertTrue(isClass.booleanValue());
        }
    }
}
