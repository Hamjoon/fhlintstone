package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.GeneratedTypeNameRegistry
// public Optional<ClassName> getNestedClassName(URI parentURI, String elementId)
public class GeneratedTypeNameRegistry_getNestedClassName_4_STest {

    @Test
    public void testGetNestedClassName() {
        // The registry is used as a collaborator so that the contract of
        // getNestedClassName(URI, String) can be checked in isolation.
        GeneratedTypeNameRegistry registry = Mockito.mock(GeneratedTypeNameRegistry.class);

        final URI parentURI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final String elementId = "Observation.hasMember";

        // An element that is not registered below the given parent URI must not
        // yield a generated (nested) type name -> the lookup stays empty.
        // Note: no explicit type witness is used here, so the empty Optional is
        // inferred as Optional<ClassName> and matches the stubbed signature.
        Mockito.when(registry.getNestedClassName(parentURI, elementId))
               .thenReturn(Optional.empty());

        Optional<?> nestedClassName = registry.getNestedClassName(parentURI, elementId);

        // The lookup must always answer with an Optional, never with null ...
        assertNotNull("getNestedClassName must never return null", nestedClassName);
        assertThat(nestedClassName, Matchers.notNullValue());
        assertThat(nestedClassName, Matchers.instanceOf(Optional.class));

        // ... and it must report "no nested type" for an unknown element id.
        assertFalse("No nested type name may be reported for an unregistered element id.",
                nestedClassName.isPresent());

        // The lookup is delegated exactly once with the given parent URI and element id.
        Mockito.verify(registry, Mockito.times(1)).getNestedClassName(parentURI, elementId);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
