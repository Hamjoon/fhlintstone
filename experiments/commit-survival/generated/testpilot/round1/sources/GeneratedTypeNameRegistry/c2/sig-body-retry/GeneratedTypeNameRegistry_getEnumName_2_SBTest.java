// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import java.net.URI;
import java.util.Optional;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class GeneratedTypeNameRegistry_getEnumName_2_SBTest {

    @Test
    public void testGetEnumName() {
        // A completely mocked configuration means that no structure definition class
        // and no value set enum is known to the registry, therefore its internal
        // "enumNames" map stays empty.
        ProcessConfiguration processConfiguration = Mockito.mock(ProcessConfiguration.class);
        StructureDefinitionClassConfiguration structureDefinitionClassConfiguration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        ValueSetEnumConfiguration valueSetEnumConfiguration =
                Mockito.mock(ValueSetEnumConfiguration.class);

        // The registry is created without any arguments, so nothing gets registered.
        GeneratedTypeNameRegistry generatedTypeNameRegistry =
                new GeneratedTypeNameRegistry();

        URI valueSetURI = URI.create("http://fhlintstone.de/fhir/ValueSet/some-value-set");

        // Nothing was registered for this URI -> the lookup must report "no result".
        Optional<?> enumName = generatedTypeNameRegistry.getEnumName(valueSetURI);

        assertNotNull("getEnumName must never return null, but an Optional.", enumName);
        assertFalse("An unknown value set URI must not be resolved to an enum name.",
                enumName.isPresent());
        assertThat(enumName, Matchers.equalTo(Optional.empty()));

        // The lookup is side effect free and repeatable.
        assertThat(generatedTypeNameRegistry.getEnumName(valueSetURI),
                Matchers.equalTo(Optional.empty()));

        // A different, equally unknown URI behaves in exactly the same way.
        URI otherValueSetURI = URI.create("http://fhlintstone.de/fhir/ValueSet/another-value-set");
        assertThat(generatedTypeNameRegistry.getEnumName(otherValueSetURI),
                Matchers.equalTo(Optional.empty()));

        // Sanity check: the mocked collaborators were not touched by the lookup.
        Mockito.verifyNoMoreInteractions(structureDefinitionClassConfiguration,
                valueSetEnumConfiguration);
    }
}
