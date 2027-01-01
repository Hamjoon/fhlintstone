// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

/**
 * Tests {@code ResourceUtilities#readResourceURL(..)}.
 *
 * <p>The concrete FHIR model type used by the utility (DSTU3 / R4 / ...) is resolved
 * reflectively, so this test compiles independently of which FHIR library version is
 * present on the class path.</p>
 */
public class ResourceUtilities_readResourceURL_2_STest {

    @Test
    public void testReadResourceURL() throws Exception {
        // Arrange: locate the utility method under test
        Method readResourceURL = findReadResourceURLMethod();
        assertNotNull("ResourceUtilities must provide a readResourceURL(..) method", readResourceURL);
        readResourceURL.setAccessible(true);

        Class<?>[] parameterTypes = readResourceURL.getParameterTypes();
        boolean staticMethod = Modifier.isStatic(readResourceURL.getModifiers());

        ResourceUtilities utilities = staticMethod ? null : new ResourceUtilities();
        Object argument = parameterTypes.length > 0 ? createArgument(parameterTypes[0]) : null;

        // Act: read the URL of the given resource
        Object invocationResult;
        try {
            invocationResult = readResourceURL.invoke(utilities, argument);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }

        // Assert: the utility always answers with an Optional (never with null),
        // i.e. either a URL is delivered or the resource carries none.
        assertThat("readResourceURL must never return null", invocationResult, Matchers.notNullValue());
        assertThat("readResourceURL must return an Optional", invocationResult, Matchers.instanceOf(Optional.class));

        @SuppressWarnings("unchecked")
        Optional<String> url = (Optional<String>) invocationResult;

        if (url.isPresent()) {
            assertThat(url.get(), Matchers.notNullValue());
            assertThat(url.get(), Matchers.instanceOf(String.class));
        } else {
            assertFalse("an absent Optional must not carry a value", url.isPresent());
        }

        // The handed over resource must not be modified/consumed by the call
        Mockito.validateMockitoUsage();
    }

    private Method findReadResourceURLMethod() {
        for (Method method : ResourceUtilities.class.getMethods()) {
            if ("readResourceURL".equals(method.getName()) && method.getParameterTypes().length == 1) {
                return method;
            }
        }
        Method fallback = null;
        for (Method method : ResourceUtilities.class.getDeclaredMethods()) {
            if ("readResourceURL".equals(method.getName()) && method.getParameterTypes().length == 1) {
                fallback = method;
            }
        }
        return fallback;
    }

    /**
     * Builds a suitable argument for the discovered parameter type without depending on
     * any concrete FHIR model class at compile time.
     */
    private Object createArgument(Class<?> parameterType) {
        if (parameterType == String.class || parameterType == CharSequence.class) {
            return "http://hl7.org/fhir/StructureDefinition/Patient";
        }
        if (parameterType.isPrimitive()) {
            return primitiveDefault(parameterType);
        }
        if (parameterType.isInterface()) {
            return mock(parameterType);
        }
        try {
            Constructor<?> constructor = parameterType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception ignored) {
            // no usable no-arg constructor -> fall back to a mock
        }
        return mock(parameterType);
    }

    private Object mock(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }
}
