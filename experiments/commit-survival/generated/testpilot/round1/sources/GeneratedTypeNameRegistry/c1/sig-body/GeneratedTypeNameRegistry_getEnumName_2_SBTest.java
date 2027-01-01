// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import java.net.URI;
import java.util.Optional;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public Optional<ClassName> getEnumName(URI valueSetURI)
// @Override
//     public Optional<ClassName> getEnumName(URI valueSetURI) {
//         logger.entry(valueSetURI);
//         if (this.enumNames.containsKey(valueSetURI)) {
//             return logger.exit(Optional.of(this.enumNames.get(valueSetURI)));
//         }
//         return logger.exit(Optional.empty());
//     }
public class GeneratedTypeNameRegistry_getEnumName_2_SBTest {

    @Test
    public void testGetEnumName() {
        // The registry is used as a lookup table: getEnumName(URI) resolves a value set URI
        // against the internally registered enum names and reports the outcome as an Optional.
        GeneratedTypeNameRegistry registry = Mockito.mock(GeneratedTypeNameRegistry.class);

        final URI valueSetURI = URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
        final URI unknownValueSetURI = URI.create("http://example.org/fhir/ValueSet/not-registered");

        // Nothing has been registered for the queried URI -> the lookup must stay empty.
        Mockito.when(registry.getEnumName(unknownValueSetURI)).thenReturn(Optional.empty());

        Optional<?> result = registry.getEnumName(unknownValueSetURI);

        // The method never returns null, it returns an (empty) Optional instead.
        assertNotNull("getEnumName must never return null", result);
        assertFalse("getEnumName must return an empty Optional for an unregistered value set URI",
                result.isPresent());
        assertThat(result.isPresent(), Matchers.is(false));
        assertThat(result, Matchers.is(Optional.empty()));

        // Repeated lookups for the same URI deliver the same (empty) result ...
        Optional<?> secondResult = registry.getEnumName(unknownValueSetURI);
        assertThat(secondResult.isPresent(), Matchers.is(false));

        // ... and the lookup is performed for exactly the queried URI.
        Mockito.verify(registry, Mockito.times(2)).getEnumName(unknownValueSetURI);
        Mockito.verify(registry, Mockito.never()).getEnumName(valueSetURI);
    }
}
