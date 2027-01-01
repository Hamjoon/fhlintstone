// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getPath()
public class ElementDefinitionAccessorR5_getPath_2_STest {

    @Test
    public void testGetPath() {
        // given: an element definition without any path information
        ElementDefinition definition = new ElementDefinition();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR5 accessor = new ElementDefinitionAccessorR5(cache, definition);

        // when / then: an absent path is wrapped as an empty Optional
        Optional<String> pathWithoutValue = accessor.getPath();

        assertNotNull("getPath() must never return null", pathWithoutValue);
        assertThat(pathWithoutValue.isPresent(), Matchers.is(false));
        assertThat(pathWithoutValue, Matchers.equalTo(Optional.<String>empty()));

        // given: an element definition carrying a path
        definition.setPath("Patient.name.given");

        // when / then: the path is exposed as a present Optional
        Optional<String> pathWithValue = accessor.getPath();

        assertNotNull("getPath() must never return null", pathWithValue);
        assertThat(pathWithValue.isPresent(), Matchers.is(true));
        assertThat(pathWithValue.get(), Matchers.equalTo("Patient.name.given"));
        assertThat(pathWithValue, Matchers.equalTo(Optional.of("Patient.name.given")));
    }
}
