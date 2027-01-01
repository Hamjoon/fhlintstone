package de.fhlintstone.process;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;

import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextProviderTest {

    /** Helper to create a fresh provider for each test */
    private ContextProvider newProvider() {
        return new ContextProvider();
    }

    @Test
    public void getFhirVersion_InitiallyEmpty() {
        ContextProvider provider = newProvider();
        assertFalse(provider.getFhirVersion().isPresent());
    }

    @Test
    public void setFhirVersion_StoresVersionWhenContextNotCreated() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertTrue(provider.getFhirVersion().isPresent());
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().get());
    }

    @Test
    public void newJsonParser_ProducesWorkingParserAfterVersionSet() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        IParser parser = provider.newJsonParser();

        // Build a minimal Patient and encode to JSON
        Patient patient = new Patient();
        patient.setId("example");
        patient.addIdentifier()
               .setSystem("http://hospital.org")
               .setValue("12345");

        String json = parser.encodeResourceToString(patient);
        // Verify that the JSON contains expected fragments
        assertThat(json, containsString("\"resourceType\":\"Patient\""));
        assertThat(json, containsString("\"id\":\"example\""));
        assertThat(json, containsString("\"system\":\"http://hospital.org\""));
        assertThat(json, containsString("\"value\":\"12345\""));
    }

    @Test
    public void getElementDefinition_ByName_KnownElementReturnsDefinition() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        // "Patient" is a known resource name in R4
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition("Patient");
        assertTrue(optDef.isPresent());
        BaseRuntimeElementDefinition<?> def = optDef.get();
        assertEquals("Patient", def.getName());
    }

    @Test
    public void getElementDefinition_ByName_UnknownElementReturnsEmpty() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition("NonExistentElement");
        assertFalse(optDef.isPresent());
    }

    @Test
    public void getElementDefinition_ByClass_KnownClassReturnsDefinition() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition(Patient.class);
        assertTrue(optDef.isPresent());
        BaseRuntimeElementDefinition<?> def = optDef.get();
        // The definition name for Patient class should be "Patient"
        assertEquals("Patient", def.getName());
    }

    @Test
    public void getElementDefinition_ByClass_UnknownClassReturnsEmpty() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        // Create an anonymous subclass of IBase that is not known to the context
        class Unknown implements IBase {}
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition(Unknown.class);
        assertFalse(optDef.isPresent());
    }

    @Test
    public void getResourceDefinition_ByName_KnownResourceReturnsDefinition() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> optDef = provider.getResourceDefinition("Patient");
        assertTrue(optDef.isPresent());
        RuntimeResourceDefinition def = optDef.get();
        assertEquals("Patient", def.getName());
    }

    @Test
    public void getResourceDefinition_ByName_UnknownResourceReturnsEmpty() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> optDef = provider.getResourceDefinition("NonExistentResource");
        assertFalse(optDef.isPresent());
    }

    @Test
    public void getResourceDefinition_ByInstance_KnownInstanceReturnsDefinition() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        Patient patient = new Patient();
        Optional<RuntimeResourceDefinition> optDef = provider.getResourceDefinition((IBaseResource) patient);
        assertTrue(optDef.isPresent());
        RuntimeResourceDefinition def = optDef.get();
        assertEquals("Patient", def.getName());
    }

    @Test
    public void getResourceDefinition_ByInstance_NullOrUnknownReturnsEmpty() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        // Pass a null reference – the provider will attempt to call get() first,
        // which will succeed, then the underlying context will return null.
        // We expect an empty Optional rather than an exception.
        Optional<RuntimeResourceDefinition> optDef = provider.getResourceDefinition((IBaseResource) null);
        assertFalse(optDef.isPresent());
    }

    @Test
    public void setFhirVersion_ChangingVersionAfterContextCreatedThrows() {
        ContextProvider provider = newProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Force context creation
        provider.newJsonParser();

        try {
            provider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected IllegalStateException when changing version after context creation");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Changing the FHIR version after context instantiation is not allowed"));
        }
    }

    @Test
    public void newJsonParser_WithoutVersionSetThrowsIllegalStateException() {
        ContextProvider provider = newProvider();

        try {
            provider.newJsonParser();
            fail("Expected IllegalStateException because FHIR version is not set");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Unable to instantiate the context without a FHIR version set"));
        }
    }

    @Test
    public void getElementDefinition_WithoutVersionSetThrowsIllegalStateException() {
        ContextProvider provider = newProvider();

        try {
            provider.getElementDefinition("Patient");
            fail("Expected IllegalStateException because FHIR version is not set");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Unable to instantiate the context without a FHIR version set"));
        }
    }

    @Test
    public void getResourceDefinition_WithoutVersionSetThrowsIllegalStateException() {
        ContextProvider provider = newProvider();

        try {
            provider.getResourceDefinition("Patient");
            fail("Expected IllegalStateException because FHIR version is not set");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Unable to instantiate the context without a FHIR version set"));
        }
    }
}
