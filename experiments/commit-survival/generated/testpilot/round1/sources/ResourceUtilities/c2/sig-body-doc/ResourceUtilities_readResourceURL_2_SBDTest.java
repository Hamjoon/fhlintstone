// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import org.hl7.fhir.r4.model.CapabilityStatement;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class ResourceUtilities_readResourceURL_2_SBDTest {

    @Test
    public void testReadResourceURL() {
        final ResourceUtilities utilities = new ResourceUtilities();

        // --- a resource that does carry a URL ------------------------------------
        final CapabilityStatement capabilityStatement = new CapabilityStatement();
        capabilityStatement.setUrl("http://example.org/fhir/CapabilityStatement/example");

        final Optional<String> result = utilities.readResourceURL(capabilityStatement);

        assertThat("readResourceURL must never return null", result, is(notNullValue()));
        assertTrue("The URL of the resource must be reported", result.isPresent());
        assertEquals("http://example.org/fhir/CapabilityStatement/example", result.get());
        assertThat(result.get(), equalTo("http://example.org/fhir/CapabilityStatement/example"));

        // --- a metadata resource without a URL yields an empty Optional ----------
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("ExampleValueSet");

        final Optional<String> emptyResult = utilities.readResourceURL(valueSet);

        assertThat("readResourceURL must never return null", emptyResult, is(notNullValue()));
        assertFalse("A resource without a URL must result in an empty Optional", emptyResult.isPresent());
    }
}
