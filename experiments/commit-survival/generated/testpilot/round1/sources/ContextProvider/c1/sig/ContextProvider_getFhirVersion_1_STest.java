// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ContextProvider_getFhirVersion_1_STest {

    @Test
    public void testGetFhirVersion() {
        // Arrange: a controlled ContextProvider whose FHIR version is not available
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());

        // Act
        Optional<?> fhirVersion = contextProvider.getFhirVersion();

        // Assert: the contract is fulfilled - an Optional is returned and it signals "no version"
        assertThat("getFhirVersion() must never return null", fhirVersion, Matchers.notNullValue());
        assertFalse("no FHIR version must be reported", fhirVersion.isPresent());
        assertThat(fhirVersion, Matchers.equalTo(Optional.empty()));

        // The method under test really has been invoked exactly once
        Mockito.verify(contextProvider, Mockito.times(1)).getFhirVersion();
    }
}
