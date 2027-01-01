package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import org.junit.Before;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextProviderTest {

    private ContextProvider provider;

    @Before
    public void setUp() {
        provider = new ContextProvider();
    }

    /*** getFhirVersion ***/
    @Test
    public void testGetFhirVersion_InitiallyEmpty() {
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertFalse("Version should be empty before it is set", version.isPresent());
    }

    @Test
    public void testGetFhirVersion_AfterSet() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertTrue("Version should be present after set", version.isPresent());
        assertEquals(FhirVersionEnum.R4, version.get());
    }

    /*** setFhirVersion ***/
    @Test
    public void testSetFhirVersion_TwiceSameVersion_NoException() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // second call with the same version should be a no‑op, not an exception
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertThat(provider.getFhirVersion().orElse(null), is(FhirVersionEnum.R4));
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFhirVersion_ChangeAfterContextCreation_Throws() {
        // instantiate a parser – this forces the internal FhirContext to be created
        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.newJsonParser(); // context is now instantiated
        // attempt to change to a different version
        provider.setFhirVersion(FhirVersionEnum.DSTU3);
    }

    /*** newJsonParser ***/
    @Test
    public void testNewJsonParser_ReturnsParser() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        IParser parser = provider.newJsonParser();
        assertNotNull("Parser should not be null", parser);
        // Simple round‑trip: serialize a Patient to JSON and back
        Patient patient = new Patient();
        patient.setId("patient-1");
        String json = parser.encodeResourceToString(patient);
        assertThat(json, containsString("\"id\":\"patient-1\""));
        IBaseResource parsed = parser.parseResource(json);
        assertTrue(parsed instanceof Patient);
        assertEquals("patient-1", ((Patient) parsed).getIdElement().getIdPart());
    }

    @Test(expected = IllegalStateException.class)
    public void testNewJsonParser_WithoutVersion_Throws() {
        // No version has been set – the provider must refuse to create a parser
        provider.newJsonParser();
    }

    /*** getElementDefinition(String) ***/
    @Test
    public void testGetElementDefinitionByName_KnownElement() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition("Patient");
        assertTrue("Definition for 'Patient' should be present", def.isPresent());
        assertThat(def.get().getName(), equalTo("Patient"));
    }

    @Test
    public void testGetElementDefinitionByName_UnknownElement_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition("NonExistingElementXYZ");
        assertFalse("Definition for an unknown element should be empty", def.isPresent());
    }

    /*** getElementDefinition(Class) ***/
    @Test
    public void testGetElementDefinitionByClass_KnownClass() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition(Patient.class);
        assertTrue("Definition for Patient class should be present", def.isPresent());
        assertThat(def.get().getName(), equalTo("Patient"));
    }

    @Test
    public void testGetElementDefinitionByClass_UnknownClass_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Use a class that is not a FHIR element – java.lang.String does not implement IBase
        // The method expects a Class<? extends IBase>, so we need a dummy implementation.
        class Dummy implements org.hl7.fhir.instance.model.api.IBase {}
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition(Dummy.class);
        assertFalse("Definition for an unknown FHIR type should be empty", def.isPresent());
    }

    /*** getResourceDefinition(String) ***/
    @Test
    public void testGetResourceDefinitionByName_KnownResource() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> def = provider.getResourceDefinition("Patient");
        assertTrue("Resource definition for 'Patient' should be present", def.isPresent());
        assertEquals("Patient", def.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByName_UnknownResource_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> def = provider.getResourceDefinition("NonExistingResourceXYZ");
        assertFalse("Resource definition for an unknown name should be empty", def.isPresent());
    }

    /*** getResourceDefinition(IBaseResource) ***/
    @Test
    public void testGetResourceDefinitionByInstance_KnownResource() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Patient patient = new Patient();
        patient.setId("patient-2");
        Optional<RuntimeResourceDefinition> def = provider.getResourceDefinition(patient);
        assertTrue("Resource definition for a Patient instance should be present", def.isPresent());
        assertEquals("Patient", def.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByInstance_NullResource_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Passing null should be handled gracefully – the implementation will throw
        // a NullPointerException before reaching the provider, but we can verify that
        // the method does not return a definition.
        try {
            provider.getResourceDefinition((IBaseResource) null);
            fail("Expected NullPointerException when passing null resource");
        } catch (NullPointerException expected) {
            // Expected path – the provider simply propagates the NPE.
        }
    }
}
