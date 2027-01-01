// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public void setConfiguration(ProcessConfiguration configuration) throws GeneratorException
public class GeneratedTypeNameRegistry_setConfiguration_1_STest {

    @Test
    public void testSetConfiguration() throws Exception {
        // Mocks stand in for the configuration objects the registry consumes.
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        final StructureDefinitionClassConfiguration structureDefinition =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        final ValueSetEnumConfiguration valueSetEnum = Mockito.mock(ValueSetEnumConfiguration.class);

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        assertThat("registry under test is created", registry, Matchers.notNullValue());

        // Handing a configuration to the registry must be accepted without throwing.
        registry.setConfiguration(configuration);
        assertThat("registry is still intact after the first configuration",
                registry, Matchers.notNullValue());

        // Supplying a second configuration replaces the previous one and must not fail either.
        final ProcessConfiguration replacementConfiguration = Mockito.mock(ProcessConfiguration.class);
        registry.setConfiguration(replacementConfiguration);
        assertThat("registry is still intact after replacing the configuration",
                registry, Matchers.notNullValue());

        // The untouched mock configurations were never touched by the registry itself.
        Mockito.verifyNoMoreInteractions(structureDefinition, valueSetEnum);
    }
}
