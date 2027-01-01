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
        // the URI of the single StructureDefinition that is registered in the configuration
        final URI registeredURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        // a URI that is not registered in the configuration
        final URI unregisteredURI = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");

        // the configuration entry that is expected to be found for the registered URI
        final StructureDefinitionClassConfiguration registeredConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);

        final ProcessConfiguration processConfiguration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfiguration.getStructureDefinition(registeredURI))
                .thenReturn(Optional.of(registeredConfiguration));

        // lookup of a StructureDefinition that exists in the configuration
        final Optional<StructureDefinitionClassConfiguration> found =
                processConfiguration.getStructureDefinition(registeredURI);

        assertTrue("an existing StructureDefinition must be returned", found.isPresent());
        assertThat(found, Matchers.equalTo(Optional.of(registeredConfiguration)));
        assertThat(found.get(), Matchers.sameInstance(registeredConfiguration));

        // lookup of a StructureDefinition that does not exist in the configuration
        final Optional<StructureDefinitionClassConfiguration> notFound =
                processConfiguration.getStructureDefinition(unregisteredURI);

        assertFalse("a non existing StructureDefinition must not be returned", notFound.isPresent());
        assertThat(notFound, Matchers.equalTo(Optional.<StructureDefinitionClassConfiguration>empty()));

        Mockito.verify(processConfiguration).getStructureDefinition(registeredURI);
        Mockito.verify(processConfiguration).getStructureDefinition(unregisteredURI);
        Mockito.verifyNoMoreInteractions(processConfiguration);
    }
}
