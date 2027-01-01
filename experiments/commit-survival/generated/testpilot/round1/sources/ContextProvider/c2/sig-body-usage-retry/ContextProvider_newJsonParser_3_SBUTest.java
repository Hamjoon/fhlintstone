// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import de.fhlintstone.process.ContextProvider;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

public class ContextProvider_newJsonParser_3_SBUTest {

    @Test
    public void testNewJsonParser() throws Exception {
        // Build the object under test. The constructor may be private (singleton style),
        // therefore it is resolved reflectively so that the test does not depend on its
        // visibility. If there is no parameterless constructor, a FhirContext based one
        // is used instead.
        ContextProvider provider = null;
        try {
            final Constructor<ContextProvider> noArgConstructor =
                    ContextProvider.class.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            provider = noArgConstructor.newInstance();
        } catch (final NoSuchMethodException ignored) {
            final Constructor<ContextProvider> contextConstructor =
                    ContextProvider.class.getDeclaredConstructor(FhirContext.class);
            contextConstructor.setAccessible(true);
            provider = contextConstructor.newInstance(FhirContext.forR4());
        }

        assertNotNull("the provider under test must exist", provider);

        // --- exercise -------------------------------------------------------
        final IParser parser = provider.newJsonParser();

        // --- verify ---------------------------------------------------------
        assertNotNull("newJsonParser() must never return null", parser);
        assertThat("newJsonParser() must return an IParser",
                parser, Matchers.instanceOf(IParser.class));
        assertThat("every invocation must hand out a fresh parser instance",
                parser, Matchers.not(Matchers.sameInstance(provider.newJsonParser())));

        // The delivered parser really has to be a working JSON parser:
        // encode a resource and read it back again.
        final Patient patient = new Patient();
        patient.setId("Patient/example");

        final String json = parser.encodeResourceToString(patient);
        assertThat("the encoded resource must be JSON",
                json, Matchers.containsString("resourceType"));
        assertThat("the encoded resource must describe a Patient",
                json, Matchers.containsString("Patient"));

        final Patient reparsed = (Patient) parser.parseResource(json);
        assertNotNull("parsing the encoded resource must yield a resource", reparsed);
        assertThat(reparsed, Matchers.instanceOf(Patient.class));
        assertEquals("the resource identity must survive the round trip",
                "example", reparsed.getId());
    }
}
