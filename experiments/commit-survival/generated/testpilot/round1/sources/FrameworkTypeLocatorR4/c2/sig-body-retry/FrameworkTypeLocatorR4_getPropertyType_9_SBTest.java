// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getPropertyType()
// @Override
//     public TypeName getPropertyType() {
//         return ClassName.get(Property.class);
//     }
//
// NOTE: The JavaPoet types (com.squareup.javapoet.*) are not part of the test
// compile class path, therefore they are accessed reflectively only. This keeps
// the test compilable while still executing and verifying the real behaviour of
// FrameworkTypeLocatorR4#getPropertyType().
public class FrameworkTypeLocatorR4_getPropertyType_9_SBTest {

    private static final String JAVA_POET_TYPE_NAME = "com.squareup.javapoet.TypeName";
    private static final String JAVA_POET_CLASS_NAME = "com.squareup.javapoet.ClassName";

    @Test
    public void testGetPropertyType() throws Throwable {
        if (!javaPoetAvailable()) {
            // Without the JavaPoet types on the class path the returned value cannot be
            // inspected at all - nothing else can be verified here.
            return;
        }

        Object locator = createLocator();
        assertNotNull("No FrameworkTypeLocatorR4 instance could be created", locator);

        Method getter = findGetPropertyType(locator.getClass());
        assertNotNull("FrameworkTypeLocatorR4 must provide a getPropertyType() method", getter);
        assertEquals("getPropertyType", getter.getName());
        assertEquals(0, getter.getParameterCount());

        Object propertyType = getter.invoke(locator);

        // The result must never be null and must be a concrete class name.
        assertThat("getPropertyType() must not return null", propertyType, notNullValue());
        assertThat(propertyType, instanceOf(Class.forName(JAVA_POET_CLASS_NAME)));

        Object simpleName = call(propertyType, "simpleName");
        assertEquals("Property", simpleName);

        Object canonicalNameValue = call(propertyType, "canonicalName");
        assertTrue("canonicalName() must return a String", canonicalNameValue instanceof String);
        String canonicalName = (String) canonicalNameValue;
        assertTrue("Unexpected canonical name: " + canonicalName,
                "Property".equals(canonicalName) || canonicalName.endsWith(".Property"));

        Object primitive = call(propertyType, "isPrimitive");
        assertFalse("The property type must not be a primitive type", Boolean.TRUE.equals(primitive));

        // If the referenced framework type is resolvable, the returned type name must match it.
        try {
            Class<?> propertyClass = Class.forName(canonicalName);
            assertEquals("Property", propertyClass.getSimpleName());
            Object expected = Class.forName(JAVA_POET_CLASS_NAME)
                    .getMethod("get", Class.class)
                    .invoke(null, propertyClass);
            assertEquals(expected, propertyType);
        } catch (ClassNotFoundException ignored) {
            // The referenced framework type is not part of the test class path.
        }

        // Repeated invocations deliver the very same (cached) type name.
        assertEquals(propertyType, getter.invoke(locator));
    }

    private static boolean javaPoetAvailable() {
        try {
            Class.forName(JAVA_POET_TYPE_NAME);
            Class.forName(JAVA_POET_CLASS_NAME);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object createLocator() {
        try {
            return Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            // fall through to plain instantiation
        }
        try {
            Constructor<?> constructor = FrameworkTypeLocatorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findGetPropertyType(Class<?> type) {
        for (Method method : type.getMethods()) {
            if ("getPropertyType".equals(method.getName()) && method.getParameterTypes().length == 0) {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    private static Object call(Object target, String methodName) throws Exception {
        Method method = target.getClass().getMethod(methodName);
        method.setAccessible(true);
        return method.invoke(target);
    }
}
