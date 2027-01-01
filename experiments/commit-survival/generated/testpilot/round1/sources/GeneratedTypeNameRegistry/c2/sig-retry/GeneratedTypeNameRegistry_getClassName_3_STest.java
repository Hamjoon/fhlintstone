// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public Optional<ClassName> getClassName(URI structureDefinitionURI)
public class GeneratedTypeNameRegistry_getClassName_3_STest {

    @Test
    public void testGetClassName() {
        // given - a registry that was created without any configuration,
        // therefore no structure definition URI is known to it
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI queriedURI = URI.create("http://fhlintstone.de/fhir/StructureDefinition/demo-patient");
        URI otherURI = URI.create("http://fhlintstone.de/fhir/StructureDefinition/demo-observation");

        // when
        Optional<?> className = registry.getClassName(queriedURI);

        // then
        assertThat("getClassName must never return null", className, Matchers.notNullValue());
        assertFalse("An unregistered structure definition must not be resolved to a class name",
                className.isPresent());
        assertEquals(Optional.empty(), className);

        // a second, equally unknown URI behaves in the very same way
        assertEquals(Optional.empty(), registry.getClassName(otherURI));

        // repeated lookups are stable and side effect free
        assertEquals("Repeated lookups must return the same result",
                className, registry.getClassName(queriedURI));
    }
}
