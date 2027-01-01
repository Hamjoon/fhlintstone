// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public Optional<ClassName> getClassName(URI structureDefinitionURI)
public class GeneratedTypeNameRegistry_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // given - a registry that is fed with an (empty) process configuration,
        // therefore no structure definition URI is known to it
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry(configuration);

        URI queriedURI = URI.create("http://fhlintstone.de/fhir/StructureDefinition/demo-patient");
        URI otherURI = URI.create("http://fhlintstone.de/fhir/StructureDefinition/demo-observation");

        // when
        Optional<ClassName> className = registry.getClassName(queriedURI);

        // then
        assertThat("getClassName must never return null", className, Matchers.notNullValue());
        assertFalse("An unregistered structure definition must not be resolved to a class name",
                className.isPresent());
        assertThat(className, Matchers.equalTo(Optional.<ClassName>empty()));

        // a second, equally unknown URI behaves in the very same way
        assertThat(registry.getClassName(otherURI), Matchers.equalTo(Optional.<ClassName>empty()));

        // repeated lookups are stable and side effect free
        assertThat("Repeated lookups must return the same result",
                registry.getClassName(queriedURI), Matchers.equalTo(className));
    }
}
