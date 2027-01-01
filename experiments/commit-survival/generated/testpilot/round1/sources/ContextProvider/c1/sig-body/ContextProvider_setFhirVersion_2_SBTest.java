// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException
public class ContextProvider_setFhirVersion_2_SBTest {

    @Test
    public void testSetFhirVersion() throws Exception {
        ContextProvider contextProvider = new ContextProvider();

        FhirVersionEnum[] allVersions = FhirVersionEnum.values();
        FhirVersionEnum firstVersion = allVersions[0];
        FhirVersionEnum otherVersion = allVersions.length > 1 ? allVersions[1] : allVersions[0];

        // No FHIR context has been instantiated yet, therefore the version is simply stored.
        contextProvider.setFhirVersion(firstVersion);
        assertThat(readFhirVersion(contextProvider), Matchers.equalTo(Optional.of(firstVersion)));

        // Still no context, so the version may be replaced without raising an error.
        contextProvider.setFhirVersion(otherVersion);
        assertThat(readFhirVersion(contextProvider), Matchers.equalTo(Optional.of(otherVersion)));

        // Setting the very same version again is a no-op and does not fail.
        contextProvider.setFhirVersion(otherVersion);
        assertThat(readFhirVersion(contextProvider), Matchers.equalTo(Optional.of(otherVersion)));

        // Pretend that a FHIR context has already been instantiated.
        Field fhirContextField = ContextProvider.class.getDeclaredField("fhirContext");
        fhirContextField.setAccessible(true);
        fhirContextField.set(contextProvider, Optional.of(new Object()));

        // The already used version is still accepted ...
        contextProvider.setFhirVersion(otherVersion);
        assertThat(readFhirVersion(contextProvider), Matchers.equalTo(Optional.of(otherVersion)));

        // ... but changing it afterwards is rejected.
        try {
            contextProvider.setFhirVersion(firstVersion);
            fail("Changing the FHIR version after context instantiation should not be allowed.");
        } catch (IllegalStateException expected) {
            // expected
        }

        // The rejected call must not have modified the stored version.
        assertThat(readFhirVersion(contextProvider), Matchers.equalTo(Optional.of(otherVersion)));
    }

    /**
     * Reads the internally stored (optional) FHIR version of the given provider.
     */
    private static Object readFhirVersion(ContextProvider contextProvider) throws Exception {
        Field fhirVersionField = ContextProvider.class.getDeclaredField("fhirVersion");
        fhirVersionField.setAccessible(true);
        return fhirVersionField.get(contextProvider);
    }
}
