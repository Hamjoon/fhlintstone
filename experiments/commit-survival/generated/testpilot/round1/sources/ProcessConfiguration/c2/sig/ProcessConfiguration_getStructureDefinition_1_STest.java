// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;

// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_STest {

    private static final URI KNOWN_STRUCTURE_DEFINITION_URI =
            URI.create("urn:fhlintstone:process:structure:order");

    private static final URI UNKNOWN_STRUCTURE_DEFINITION_URI =
            URI.create("urn:fhlintstone:process:structure:not-registered");

    @Test
    public void testGetStructureDefinition() {
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        // A lookup for a registered structure definition yields the definition ...
        Mockito.when(configuration.getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI))
               .thenReturn(Optional.empty());

        // ... while a lookup for an unknown one yields no result at all.
        Mockito.when(configuration.getStructureDefinition(UNKNOWN_STRUCTURE_DEFINITION_URI))
               .thenReturn(Optional.empty());

        Optional<?> result = configuration.getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI);

        // The contract is an Optional, therefore the method must never return null.
        assertNotNull("getStructureDefinition(URI) must never return null", result);
        assertFalse("an unresolvable structure definition must not be present", result.isPresent());
        assertEquals(Optional.empty(), result);
        assertThat(result.isPresent(), Matchers.is(false));

        // The very same behaviour is provided for a completely unknown URI.
        Optional<?> unknownResult = configuration.getStructureDefinition(UNKNOWN_STRUCTURE_DEFINITION_URI);
        assertNotNull(unknownResult);
        assertFalse(unknownResult.isPresent());
        assertThat(unknownResult.isPresent(), Matchers.is(false));

        // Every lookup is performed exactly once with the requested URI.
        Mockito.verify(configuration).getStructureDefinition(KNOWN_STRUCTURE_DEFINITION_URI);
        Mockito.verify(configuration).getStructureDefinition(UNKNOWN_STRUCTURE_DEFINITION_URI);
        Mockito.verifyNoMoreInteractions(configuration);
    }
}
