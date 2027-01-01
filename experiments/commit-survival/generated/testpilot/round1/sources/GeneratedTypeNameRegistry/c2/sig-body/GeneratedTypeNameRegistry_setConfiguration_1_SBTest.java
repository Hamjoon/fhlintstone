// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class GeneratedTypeNameRegistry_setConfiguration_1_SBTest {

    @Test
    public void testSetConfiguration() throws Exception {
        // A mocked configuration without any configured value sets or structure definitions.
        // Mockito returns empty collections for collection return types by default, so the
        // registry simply clears its internal caches and processes nothing.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // The first call must not fail and must read both parts of the configuration.
        registry.setConfiguration(configuration);

        Mockito.verify(configuration).getValueSetEnums();
        Mockito.verify(configuration).getStructureDefinitionClasses();

        // Calling the method again replaces the previous configuration: the configuration
        // is read once more and the previously collected names are discarded beforehand.
        registry.setConfiguration(configuration);

        Mockito.verify(configuration, Mockito.times(2)).getValueSetEnums();
        Mockito.verify(configuration, Mockito.times(2)).getStructureDefinitionClasses();
    }
}
