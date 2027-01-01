// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CapabilityStatement;

public class ResourceUtilities_readResourceURL_2_SBTest {

    @Test
    public void testReadResourceURL() {
        // given
        final String expectedUrl = "http://hl7.org/fhir/CapabilityStatement/example";

        final CapabilityStatement resource = new CapabilityStatement();
        resource.setUrl(expectedUrl);

        final IBaseResource baseResource = resource;

        // when
        final Optional<String> result = new ResourceUtilities().readResourceURL(baseResource);

        // then
        assertThat("readResourceURL must return a non-null Optional", result, Matchers.notNullValue());
        assertThat("the Optional must contain a value", result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo(expectedUrl));
    }
}
