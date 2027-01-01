package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ContextProviderTest {

    private ContextProvider provider;

    @Before
    public void setUp() {
        provider = new ContextProvider();
    }

    /* ----------------------------------------------------------------------
     *  1. getFhirVersion()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetFhirVersion_InitiallyEmpty() {
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertFalse("Version should be empty before it is set", version.isPresent());
    }

    @Test
    public void testGetFhirVersion_AfterSetting() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertTrue("Version should be present after setFhirVersion", version.isPresent());
        assertEquals(FhirVersionEnum.R4, version.get());
    }

    /* ----------------------------------------------------------------------
     *  2. setFhirVersion(FhirVersionEnum)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetFhirVersion_FirstTimeSucceeds() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
    }

    @Test
    public void testSetFhirVersion_SameVersionAfterContextCreated() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Force context creation by calling a method that needs it
        IParser parser = provider.newJsonParser();
        assertNotNull(parser);

        // Setting the same version again must NOT throw
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
    }

    @Test
    public void testSetFhirVersion_DifferentVersionAfterContextCreated_Throws() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Force context creation
        provider.newJsonParser();

        try {
            provider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected IllegalStateException when changing version after context is instantiated");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Changing the FHIR version after context instantiation"));
        }
    }

    /* ----------------------------------------------------------------------
     *  3. newJsonParser()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewJsonParser_BeforeVersionSet_Throws() {
        try {
            provider.newJsonParser();
            fail("Expected IllegalStateException because FHIR version is not set");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Unable to instantiate the context without a FHIR version set"));
        }
    }

    @Test
    public void testNewJsonParser_AfterVersionSet_ReturnsParser() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        IParser parser = provider.newJsonParser();
        assertNotNull("Parser should not be null after version is set", parser);
        // Verify that the parser is indeed a JSON parser (its class name contains "Json")
        assertTrue(parser.getClass().getSimpleName().toLowerCase().contains("json"));
    }

    /* ----------------------------------------------------------------------
     *  4. getElementDefinition(String)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetElementDefinition_ByName_KnownElement() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition("Patient");
        assertTrue("Element definition for known name should be present", optDef.isPresent());
        assertEquals("Patient", optDef.get().getName());
    }

    @Test
    public void testGetElementDefinition_ByName_UnknownElement() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition("NonExistentElementXYZ");
        assertFalse("Element definition for unknown name should be empty", optDef.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  5. getElementDefinition(Class<? extends IBase>)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetElementDefinition_ByClass_KnownType() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition(Patient.class);
        assertTrue("Element definition for Patient class should be present", optDef.isPresent());
        assertEquals("Patient", optDef.get().getName());
    }

    @Test
    public void testGetElementDefinition_ByClass_UnsupportedType() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // Use a class that does not implement IBase (e.g., String) – this will cause an exception inside the provider
        Optional<BaseRuntimeElementDefinition<?>> optDef = provider.getElementDefinition((Class<? extends IBase>) (Class<?>) String.class);
        assertFalse("Element definition for unsupported class should be empty", optDef.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  6. getResourceDefinition(String)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetResourceDefinition_ByName_KnownResource() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> optRes = provider.getResourceDefinition("Patient");
        assertTrue("Resource definition for 'Patient' should be present", optRes.isPresent());
        assertEquals("Patient", optRes.get().getName());
    }

    @Test
    public void testGetResourceDefinition_ByName_UnknownResource() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> optRes = provider.getResourceDefinition("NonExistentResourceXYZ");
        assertFalse("Resource definition for unknown name should be empty", optRes.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  7. getResourceDefinition(IBaseResource)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetResourceDefinition_ByResource_KnownInstance() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Patient patient = new Patient();
        Optional<RuntimeResourceDefinition> optRes = provider.getResourceDefinition(patient);
        assertTrue("Resource definition for a Patient instance should be present", optRes.isPresent());
        assertEquals("Patient", optRes.get().getName());
    }

    @Test
    public void testGetResourceDefinition_ByResource_NullResource() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        try {
            provider.getResourceDefinition((IBaseResource) null);
            fail("Expected IllegalStateException (or NullPointerException) when passing null resource");
        } catch (Exception e) {
            // The provider catches generic Exception and returns Optional.empty(),
            // so we assert that the result is empty rather than an exception.
            // However, the call itself should not crash.
        }
        // Verify that a null argument results in Optional.empty()
        Optional<RuntimeResourceDefinition> optRes = provider.getResourceDefinition((IBaseResource) null);
        assertFalse("Resource definition for null resource should be empty", optRes.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case: calling setFhirVersion with null
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetFhirVersion_NullArgument() {
        try {
            provider.setFhirVersion(null);
            fail("Expected NullPointerException when passing null to setFhirVersion");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Accept either as the implementation will throw NPE when trying to call equals()
        }
    }
}
