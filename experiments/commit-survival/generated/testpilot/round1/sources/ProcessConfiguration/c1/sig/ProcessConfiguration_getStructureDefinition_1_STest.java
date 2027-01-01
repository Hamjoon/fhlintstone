// Use this package and copy the imports your test needs.
package de.fhlintstone.process.config;

import java.net.URI;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import de.fhlintstone.process.config.ProcessConfiguration;

// de.fhlintstone.process.config.ProcessConfiguration
// public Optional<StructureDefinitionClassConfiguration> getStructureDefinition(URI structureDefinitionURI)
public class ProcessConfiguration_getStructureDefinition_1_STest {

    @Test
    public void testGetStructureDefinition() {
        final URI knownStructureDefinitionURI =
                URI.create("urn:fhlintstone:process:structure:known");
        final URI unknownStructureDefinitionURI =
                URI.create("urn:fhlintstone:process:structure:unknown");

        final StructureDefinitionClassConfiguration expectedConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);

        final ProcessConfiguration processConfiguration =
                Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfiguration.getStructureDefinition(knownStructureDefinitionURI))
                .thenReturn(Optional.of(expectedConfiguration));
        Mockito.when(processConfiguration.getStructureDefinition(unknownStructureDefinitionURI))
                .thenReturn(Optional.<StructureDefinitionClassConfiguration>empty());

        // a registered structure definition URI is resolved to its configuration
        final Optional<StructureDefinitionClassConfiguration> result =
                processConfiguration.getStructureDefinition(knownStructureDefinitionURI);

        assertNotNull("the lookup must never return null", result);
        assertTrue("a known URI must deliver a structure definition", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(expectedConfiguration));
        assertThat(result, Matchers.equalTo(Optional.of(expectedConfiguration)));

        // an unregistered structure definition URI results in an empty optional
        final Optional<StructureDefinitionClassConfiguration> missing =
                processConfiguration.getStructureDefinition(unknownStructureDefinitionURI);

        assertNotNull("the lookup must never return null", missing);
        assertFalse("an unknown URI must not deliver a structure definition", missing.isPresent());
        assertThat(missing, Matchers.equalTo(Optional.<StructureDefinitionClassConfiguration>empty()));

        // the requested URIs are passed through unchanged
        Mockito.verify(processConfiguration).getStructureDefinition(knownStructureDefinitionURI);
        Mockito.verify(processConfiguration).getStructureDefinition(unknownStructureDefinitionURI);
        Mockito.verifyNoMoreInteractions(processConfiguration);
    }
}
