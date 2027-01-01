// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// protected Optional<TypeName> getWiredImplementation(String resourceURI)
public class FrameworkTypeLocatorR4_getWiredImplementation_1_STest {

    @Test
    public void testGetWiredImplementation() {
        // The locator is wired against a processing context, so provide a stubbed one.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // A canonical R4 structure definition URI.
        String patientResourceURI = "http://hl7.org/fhir/StructureDefinition/Patient";

        // The result is typed as Optional<TypeName>; capturing it as Optional<?> keeps the
        // test independent of the concrete type name implementation.
        Optional<?> wiredImplementation = typeLocator.getWiredImplementation(patientResourceURI);

        // The lookup must never return null - it always signals "found / not found" via the Optional.
        assertThat("getWiredImplementation must return an Optional, never null",
                wiredImplementation, notNullValue());
        assertThat(wiredImplementation, instanceOf(Optional.class));

        // Repeated lookups for the very same resource URI have to be stable/idempotent.
        assertEquals(wiredImplementation, typeLocator.getWiredImplementation(patientResourceURI));

        // Sanity check on a second, different resource URI: still a well formed Optional result.
        Optional<?> otherImplementation =
                typeLocator.getWiredImplementation("http://hl7.org/fhir/StructureDefinition/Observation");
        assertNotNull(otherImplementation);
        assertThat(otherImplementation, instanceOf(Optional.class));
    }
}
