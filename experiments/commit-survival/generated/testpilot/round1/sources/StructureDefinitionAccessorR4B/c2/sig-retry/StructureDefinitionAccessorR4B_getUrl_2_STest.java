// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getUrl()
public class StructureDefinitionAccessorR4B_getUrl_2_STest {

    @Test
    public void testGetUrl() {
        // given
        final String expectedUrl = "http://hl7.org/fhir/StructureDefinition/Patient";

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(expectedUrl);

        // the accessor requires an IAccessorCache as first constructor argument
        StructureDefinitionAccessorR4B accessor =
                new StructureDefinitionAccessorR4B(null, structureDefinition);

        // when
        Optional<String> url = accessor.getUrl();

        // then
        assertNotNull("getUrl() must never return null", url);
        assertTrue("getUrl() must return a value when the url is set", url.isPresent());
        assertThat(url.get(), Matchers.is(expectedUrl));
        assertThat(accessor.getUrl(), Matchers.equalTo(Optional.of(expectedUrl)));
    }
}
