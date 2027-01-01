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
        // A completely empty configuration: no structure definitions / value sets are known,
        // therefore the registry cannot resolve any structure definition URI.
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);

        // The registry is created without arguments (its default/empty state).
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        URI structureDefinitionURI = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

        // The result type is deliberately kept generic so that the test does not depend
        // on the concrete type used inside the Optional.
        Optional<?> className = registry.getClassName(structureDefinitionURI);

        // Contract: the lookup must never return null, it always signals the outcome via Optional.
        assertNotNull("getClassName(URI) must never return null", className);

        // Nothing was registered for this URI, so the lookup has to stay empty.
        assertThat("An unknown structure definition URI must not be resolved",
                className.isPresent(), Matchers.is(false));

        // Repeated lookups must be stable and must not throw.
        Optional<?> again = registry.getClassName(structureDefinitionURI);
        assertNotNull("Repeated lookups must also return an Optional", again);
        assertEquals("Repeated lookups must deliver the same result", className, again);

        // A syntactically different URI is handled the same way (no accidental matching).
        Optional<?> other = registry.getClassName(URI.create("http://hl7.org/fhir/StructureDefinition/encounter"));
        assertNotNull(other);
        assertThat(other.isPresent(), Matchers.is(false));

        // The mocked configuration is simply unused by the registry in this scenario.
        assertNotNull(configuration);
    }
}
