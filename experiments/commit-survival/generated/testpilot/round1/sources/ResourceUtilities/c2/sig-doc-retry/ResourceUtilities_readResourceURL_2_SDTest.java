// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// The examined resource type of the FHIR instance model.
import org.hl7.fhir.instance.model.api.IBaseResource;

import java.lang.reflect.Array;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// /**
//      * Read the URL string of a resource (which might contain a |x.y.z version
//      * suffix!).
//      *
//      * @param resource the {@link IBaseResource} to examine
//      * @return the URL string associated with the resource
//      */
// de.fhlintstone.fhir.ResourceUtilities
// public Optional<String> readResourceURL(IBaseResource resource)
public class ResourceUtilities_readResourceURL_2_SDTest {

    /**
     * Every method that has been called on the examined (top level) resource.
     * Used to verify that the examined resource stays unmodified.
     */
    private final List<String> examinedResourceCalls = new ArrayList<String>();

    /**
     * The examined resource - used to distinguish its own calls from the calls
     * of nested (child) mocks.
     */
    private IBaseResource examinedResource;

    /**
     * A stub that behaves like a "plain" FHIR resource: it reports itself as a
     * "Patient" carrying the id "4711" and delivers harmless default values for
     * every other query (so that no unexpected {@link NullPointerException} can
     * escape from the code under test).  The accessors are answered reflectively,
     * therefore the test does not depend on the exact accessor names offered by
     * the {@link IBaseResource} flavour that happens to be on the class path.
     */
    private class RecordingAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            String methodName = invocation.getMethod().getName();

            if (invocation.getMock() == examinedResource) {
                examinedResourceCalls.add(methodName);
            }

            // --- the "identity" of the examined resource -------------------
            if ("getId".equals(methodName)) {
                return "4711";
            }
            if ("fhirType".equals(methodName)
                    || "getResourceType".equals(methodName)
                    || "getName".equals(methodName)
                    || "getDisplayString".equals(methodName)) {
                return "Patient";
            }

            // --- standard Object behaviour ---------------------------------
            if ("hashCode".equals(methodName)) {
                return Integer.valueOf(0);
            }
            if ("equals".equals(methodName)) {
                Object[] arguments = invocation.getArguments();
                return arguments.length > 0 && arguments[0] == invocation.getMock();
            }
            if ("toString".equals(methodName)) {
                return "Mock<" + invocation.getMethod().getDeclaringClass().getSimpleName() + ">";
            }

            // --- everything else: harmless default values ------------------
            Class<?> returnType = invocation.getMethod().getReturnType();

            if (returnType == String.class
                    || returnType == Character.class
                    || returnType == Object.class
                    || returnType.isEnum()) {
                return null;
            }
            if (returnType.isPrimitive() || void.class.equals(returnType)) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (Modifier.isFinal(returnType.getModifiers())) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            try {
                return Mockito.mock(returnType, this);
            } catch (RuntimeException cannotBeMocked) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        }
    }

    @Test
    public void testReadResourceURL() throws Exception {
        // arrange -------------------------------------------------------------
        ResourceUtilities utilities = new ResourceUtilities();

        // A mocked resource: it reports itself as a "Patient" with id "4711"
        // and carries no further information (no meta data => no version suffix).
        IBaseResource resource = Mockito.mock(IBaseResource.class, new RecordingAnswer());
        examinedResource = resource;

        // act -----------------------------------------------------------------
        Optional<String> url = utilities.readResourceURL(resource);

        // assert --------------------------------------------------------------
        // readResourceURL() must always deliver an Optional - never a raw null.
        assertNotNull("readResourceURL() must never return null", url);

        if (url.isPresent()) {
            String value = url.get();

            // If a URL could be determined it has to be a meaningful, non blank
            // string (a possible "|x.y.z" version suffix is allowed behind it).
            assertThat("The read resource URL must not be empty",
                    value, Matchers.not(Matchers.isEmptyString()));
            assertThat("The read resource URL must not consist of blanks only",
                    value.trim(), Matchers.not(Matchers.isEmptyString()));
            assertThat("The read resource URL must not contain whitespace",
                    value, Matchers.not(Matchers.containsString(" ")));
        }

        // The examined resource must not be modified while reading its URL.
        for (String calledMethod : examinedResourceCalls) {
            assertFalse("readResourceURL() must not modify the examined resource "
                            + "(called '" + calledMethod + "')",
                    calledMethod.startsWith("set"));
        }
    }
}
