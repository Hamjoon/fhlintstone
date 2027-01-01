// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import java.net.URI;
import java.util.Optional;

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
// public Optional<ClassName> getEnumName(URI valueSetURI)
public class GeneratedTypeNameRegistry_getEnumName_2_STest {

    @Test
    public void testGetEnumName() {
        // A registry that has been set up from an (empty) process configuration knows
        // about no value set URI at all.
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry(configuration);

        URI unknownValueSetUri = URI.create("http://hl7.org/fhir/ValueSet/no-such-value-set");

        // The lookup must never blow up with an exception or return null ...
        Optional<?> enumName = registry.getEnumName(unknownValueSetUri);
        assertThat(enumName, Matchers.notNullValue());

        // ... it simply reports that no generated enum name is registered for the URI.
        assertFalse("No enum name should be registered for an unknown value set URI.",
                enumName.isPresent());

        // Repeated lookups stay stable (no side effects, no state changes).
        assertThat(registry.getEnumName(unknownValueSetUri), Matchers.is(enumName));

        // A null URI is handled the same way instead of throwing a NullPointerException.
        Optional<?> nullLookup = registry.getEnumName(null);
        assertThat(nullLookup, Matchers.notNullValue());
        assertFalse(nullLookup.isPresent());
    }
}
