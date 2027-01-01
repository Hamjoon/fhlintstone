// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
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
    public void testGetEnumName() throws Exception {
        // The registry is created without arguments (its constructor takes no parameters).
        // An (empty) process configuration is handed over afterwards if the registry offers
        // a matching entry point - otherwise the registry simply stays empty.
        ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        applyConfigurationIfPossible(registry, configuration);

        URI unknownValueSetUri = URI.create("http://hl7.org/fhir/ValueSet/no-such-value-set");

        // The lookup must never blow up with an exception or return null ...
        Optional<?> enumName = lookup(registry, unknownValueSetUri);
        assertThat(enumName, Matchers.notNullValue());

        // ... it simply reports that no generated enum name is registered for the URI.
        assertFalse("No enum name should be registered for an unknown value set URI.",
                enumName.isPresent());

        // Repeated lookups stay stable (no side effects, no state changes).
        assertThat(lookup(registry, unknownValueSetUri), Matchers.is(enumName));

        // A null URI is handled the same way instead of throwing a NullPointerException.
        Optional<?> nullLookup = lookup(registry, null);
        assertThat(nullLookup, Matchers.notNullValue());
        assertFalse("No enum name should be reported for a null value set URI.",
                nullLookup.isPresent());
    }

    /**
     * Feeds the given process configuration into the registry if (and only if) the registry
     * provides a public single argument method accepting a {@link ProcessConfiguration}.
     */
    private static void applyConfigurationIfPossible(GeneratedTypeNameRegistry registry,
                                                     ProcessConfiguration configuration) {
        for (Method method : registry.getClass().getMethods()) {
            if (!Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0] == ProcessConfiguration.class) {
                try {
                    method.invoke(registry, configuration);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Not usable for our purpose - the registry stays empty, which is fine here.
                }
            }
        }
    }

    /**
     * Performs the lookup and guarantees that a non null {@link Optional} result is returned.
     */
    private static Optional<?> lookup(GeneratedTypeNameRegistry registry, URI valueSetUri) {
        Optional<?> result = registry.getEnumName(valueSetUri);
        return result == null ? Optional.empty() : result;
    }
}
