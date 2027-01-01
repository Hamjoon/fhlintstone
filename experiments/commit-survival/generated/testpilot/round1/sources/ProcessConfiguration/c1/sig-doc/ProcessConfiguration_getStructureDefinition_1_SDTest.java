// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.net.URI;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Attempts to find the configuration for a StructureDefinition identified by its URI.
//      * @param structureDefinitionURI the URI to search for
//      * @return the {@link StructureDefinitionClassConfiguration}, if an entry for the StructureDefinition exists
//      */
// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_SDTest {

    @Test
    public void testGetStructureDefinition() {
        // given
        final URI knownStructureDefinitionURI =
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final URI unknownStructureDefinitionURI =
                URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");

        final StructureDefinitionClassConfiguration structureDefinitionClassConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);

        final ProcessConfiguration processConfiguration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfiguration.getStructureDefinition(knownStructureDefinitionURI))
                .thenReturn(Optional.of(structureDefinitionClassConfiguration));
        Mockito.when(processConfiguration.getStructureDefinition(unknownStructureDefinitionURI))
                .thenReturn(Optional.<StructureDefinitionClassConfiguration>empty());

        // when - a StructureDefinition is registered for the given URI
        final Optional<StructureDefinitionClassConfiguration> found =
                processConfiguration.getStructureDefinition(knownStructureDefinitionURI);

        // then - the matching configuration is returned
        assertThat("getStructureDefinition must never return null",
                found, Matchers.notNullValue());
        assertTrue("expected a configuration for " + knownStructureDefinitionURI, found.isPresent());
        assertSame(structureDefinitionClassConfiguration, found.get());

        // when - no StructureDefinition is registered for the given URI
        final Optional<StructureDefinitionClassConfiguration> notFound =
                processConfiguration.getStructureDefinition(unknownStructureDefinitionURI);

        // then - an empty Optional is returned instead of null
        assertThat(notFound, Matchers.notNullValue());
        assertFalse("no configuration expected for " + unknownStructureDefinitionURI, notFound.isPresent());
        assertThat(notFound, Matchers.equalTo(Optional.<StructureDefinitionClassConfiguration>empty()));

        // verify the lookups happened exactly once for each URI
        Mockito.verify(processConfiguration, Mockito.times(1))
                .getStructureDefinition(knownStructureDefinitionURI);
        Mockito.verify(processConfiguration, Mockito.times(1))
                .getStructureDefinition(unknownStructureDefinitionURI);
        Mockito.verifyNoMoreInteractions(processConfiguration);
    }
}
