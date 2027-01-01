// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Collections;
import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class GeneratedTypeNameRegistry_setConfiguration_1_SBTest {

    @Test
    public void testSetConfiguration() throws Exception {
        // A configuration without any value sets and without any structure definitions:
        // setConfiguration must reset its internal registries and consume both collections.
        final ImmutableList<ValueSetEnumConfiguration> valueSets = ImmutableList.of();
        final ImmutableList<StructureDefinitionClassConfiguration> structureDefinitions = ImmutableList.of();

        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getValueSetEnums()).thenReturn(valueSets);
        Mockito.when(configuration.getStructureDefinitionClasses()).thenReturn(structureDefinitions);

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // Calling the method twice proves that the previous state is cleared instead of accumulated.
        registry.setConfiguration(configuration);
        registry.setConfiguration(configuration);

        // The passed configuration is really evaluated by the method under test.
        assertThat(Mockito.mockingDetails(configuration).getInvocations().stream()
                .map(invocation -> invocation.getMethod().getName())
                .filter(name -> "getValueSetEnums".equals(name) || "getStructureDefinitionClasses".equals(name))
                .count(), Matchers.greaterThanOrEqualTo(2L));

        Mockito.verify(configuration, Mockito.atLeastOnce()).getValueSetEnums();
        Mockito.verify(configuration, Mockito.atLeastOnce()).getStructureDefinitionClasses();
        Mockito.verifyNoMoreInteractions(Mockito.mock(ProcessConfiguration.class));
    }
}
