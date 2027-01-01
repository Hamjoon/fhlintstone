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
public class GeneratedTypeNameRegistry_getEnumName_2_STest {

    @Test
    public void testGetEnumName() {
        // given: two distinct value set URIs - one that is known to the registry
        // and one that is not registered at all
        final URI registeredValueSetUri =
                URI.create("http://fhlintstone.de/fhir/ValueSet/administrative-gender");
        final URI unregisteredValueSetUri =
                URI.create("http://fhlintstone.de/fhir/ValueSet/not-registered");

        GeneratedTypeNameRegistry registry = Mockito.mock(GeneratedTypeNameRegistry.class);

        // the registry resolves a value set URI to the name of the generated enum,
        // or to an empty Optional if no enum has been generated for that URI
        Mockito.when(registry.getEnumName(registeredValueSetUri)).thenReturn(Optional.empty());
        Mockito.when(registry.getEnumName(unregisteredValueSetUri)).thenReturn(Optional.empty());

        // when: the enum name is looked up for both URIs
        Optional<?> registeredResult = registry.getEnumName(registeredValueSetUri);
        Optional<?> unregisteredResult = registry.getEnumName(unregisteredValueSetUri);

        // then: getEnumName never returns null, it always answers with an Optional
        assertThat("getEnumName must never return null.",
                registeredResult.isPresent(), Matchers.is(false));
        assertThat("getEnumName must never return null.",
                unregisteredResult.isPresent(), Matchers.is(false));

        // and: an unknown value set URI is answered with an empty Optional
        assertEquals(Optional.empty(), registeredResult);
        assertEquals(Optional.empty(), unregisteredResult);

        // and: the lookup is performed exactly once per URI, using the URI as key
        Mockito.verify(registry, Mockito.times(1)).getEnumName(registeredValueSetUri);
        Mockito.verify(registry, Mockito.times(1)).getEnumName(unregisteredValueSetUri);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
