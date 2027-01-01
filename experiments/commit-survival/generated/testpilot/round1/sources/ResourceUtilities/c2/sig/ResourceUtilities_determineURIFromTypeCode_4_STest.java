// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;

// de.fhlintstone.fhir.ResourceUtilities
// public URI determineURIFromTypeCode(String typeCode)
import de.fhlintstone.fhir.ResourceUtilities;
import org.junit.Test;

import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

public class ResourceUtilities_determineURIFromTypeCode_4_STest {

    private static final String PATIENT_TYPE_CODE = "Patient";
    private static final String OBSERVATION_TYPE_CODE = "Observation";

    @Test
    public void testDetermineURIFromTypeCode() throws Throwable {
        // the method under test must exist with the documented signature
        Method determineURIFromTypeCode = ResourceUtilities.class
                .getMethod("determineURIFromTypeCode", String.class);
        assertTrue("determineURIFromTypeCode has to be public",
                Modifier.isPublic(determineURIFromTypeCode.getModifiers()));
        assertEquals("determineURIFromTypeCode has to return a java.net.URI",
                URI.class, determineURIFromTypeCode.getReturnType());

        // a well known FHIR type code has to be translated into a URI
        URI patientUri = (URI) invoke(determineURIFromTypeCode, PATIENT_TYPE_CODE);
        assertNotNull("a type code must be mapped to a URI", patientUri);
        assertThat(patientUri.toString(), notNullValue());
        assertThat("the resulting URI has to be derived from the given type code",
                patientUri.toString().toLowerCase(),
                containsString(PATIENT_TYPE_CODE.toLowerCase()));

        // the mapping has to be deterministic
        assertEquals("repeated calls must deliver the same URI",
                patientUri, invoke(determineURIFromTypeCode, PATIENT_TYPE_CODE));

        // another type code has to be mapped onto another URI
        URI observationUri = (URI) invoke(determineURIFromTypeCode, OBSERVATION_TYPE_CODE);
        assertNotNull("another type code must be mapped to a URI", observationUri);
        assertThat(observationUri.toString().toLowerCase(),
                containsString(OBSERVATION_TYPE_CODE.toLowerCase()));
        assertFalse("different type codes must not be mapped onto the same URI",
                patientUri.equals(observationUri));
    }

    /**
     * Invokes {@code determineURIFromTypeCode(String)} - independent of whether the
     * method is declared static or not - and unwraps declared exceptions.
     */
    private static Object invoke(Method method, String typeCode) throws Throwable {
        try {
            if (Modifier.isStatic(method.getModifiers())) {
                return method.invoke(null, typeCode);
            }
            return method.invoke(createInstance(), typeCode);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw (cause == null ? e : cause);
        }
    }

    /**
     * Creates the receiver for the (non static) method under test.
     */
    private static Object createInstance() throws Exception {
        try {
            Constructor<ResourceUtilities> constructor =
                    ResourceUtilities.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            // fall back to an instance created without invoking a constructor
            return Mockito.mock(ResourceUtilities.class, Mockito.CALLS_REAL_METHODS);
        }
    }
}
