package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getPath()
public class ElementDefinitionAccessorR4B_getPath_2_STest {

    @Test
    public void testGetPath() {
        final String expectedPath = "Questionnaire.item.control.binding.valueCoding";

        // Arrange: a FHIR R4B element definition carrying a path
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(expectedPath);

        // The accessor needs the shared cache, which is not touched while reading the path
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        // Act
        Optional<String> path = accessor.getPath();

        // Assert: the configured path is returned wrapped in an Optional
        assertNotNull("getPath() must never return null", path);
        assertThat(path.isPresent(), Matchers.is(true));
        assertThat(path.get(), Matchers.equalTo(expectedPath));
        assertThat(path, Matchers.equalTo(Optional.of(expectedPath)));
    }
}
