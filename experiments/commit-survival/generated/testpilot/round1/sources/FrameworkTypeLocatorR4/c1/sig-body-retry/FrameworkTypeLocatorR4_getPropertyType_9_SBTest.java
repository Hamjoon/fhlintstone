// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Test for {@link FrameworkTypeLocatorR4#getPropertyType()}.
 * <p>
 * The test deliberately avoids any compile time dependency on a concrete type
 * representation (e.g. a third party "TypeName"/"ClassName" API which is not
 * available on the class path). The returned value is inspected reflectively,
 * so the test only relies on the contract: the locator delivers a type
 * description of the FHIR "Property" element and always delivers the very same
 * one.
 */
public class FrameworkTypeLocatorR4_getPropertyType_9_SBTest {

    @Test
    public void testGetPropertyType() throws Exception {
        FrameworkTypeLocatorR4 locator = new FrameworkTypeLocatorR4();

        Object propertyType = invokeGetPropertyType(locator);

        // The locator must always deliver a type for the FHIR "Property" element.
        assertNotNull("getPropertyType() must not return null", propertyType);

        String description = String.valueOf(propertyType);
        assertFalse("getPropertyType() must not deliver an empty type description",
                description.trim().isEmpty());
        assertThat("the delivered type must describe the FHIR 'Property' element",
                description, Matchers.endsWith("Property"));

        // If the delivered type offers a "simple name", it has to be "Property".
        Method simpleName = findNoArgStringMethod(propertyType.getClass(), "simpleName");
        if (simpleName != null) {
            Object name = simpleName.invoke(propertyType);
            assertNotNull("simpleName() must not return null", name);
            assertEquals("Property", String.valueOf(name));
        }

        // If the delivered type offers a fully qualified name, it has to end on "Property".
        Method fullName = findNoArgStringMethod(propertyType.getClass(), "getName");
        if (fullName != null) {
            Object name = fullName.invoke(propertyType);
            assertNotNull("getName() must not return null", name);
            assertThat(String.valueOf(name), Matchers.endsWith("Property"));
        }

        // Calling the locator twice has to deliver the very same type.
        assertEquals("repeated calls must return the same type",
                propertyType, invokeGetPropertyType(locator));
    }

    private static Object invokeGetPropertyType(FrameworkTypeLocatorR4 locator) throws Exception {
        Method method = findGetPropertyTypeMethod();
        assertNotNull("FrameworkTypeLocatorR4 must provide a no-arg method getPropertyType()", method);
        try {
            return method.invoke(locator);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new AssertionError("getPropertyType() threw an exception", cause);
        }
    }

    private static Method findGetPropertyTypeMethod() {
        for (Method candidate : FrameworkTypeLocatorR4.class.getMethods()) {
            if ("getPropertyType".equals(candidate.getName()) && candidate.getParameterCount() == 0) {
                return candidate;
            }
        }
        return null;
    }

    private static Method findNoArgStringMethod(Class<?> type, String name) {
        try {
            Method candidate = type.getMethod(name);
            if (candidate.getParameterCount() == 0 && candidate.getReturnType() == String.class) {
                return candidate;
            }
        } catch (NoSuchMethodException ignored) {
            // not supported by this type - nothing to check
        }
        return null;
    }
}
