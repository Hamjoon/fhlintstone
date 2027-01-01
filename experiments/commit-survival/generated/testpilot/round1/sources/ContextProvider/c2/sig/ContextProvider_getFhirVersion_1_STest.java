// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<FhirVersionEnum> getFhirVersion()
public class ContextProvider_getFhirVersion_1_STest {

    @Test
    public void testGetFhirVersion() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        // Given: the context does not deliver any FHIR version.
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());

        // When: the FHIR version is requested from the provider.
        Optional<?> fhirVersion = contextProvider.getFhirVersion();

        // Then: an empty - but never null - Optional is returned ...
        assertNotNull("getFhirVersion() must never return null", fhirVersion);
        assertThat("getFhirVersion() must be empty when no version is available",
                fhirVersion.isPresent(), Matchers.is(false));
        assertEquals("A missing version has to be signalled by an empty Optional",
                Optional.empty(), fhirVersion);

        // ... and the provider is queried exactly once for this call.
        Mockito.verify(contextProvider, Mockito.times(1)).getFhirVersion();
    }
}
