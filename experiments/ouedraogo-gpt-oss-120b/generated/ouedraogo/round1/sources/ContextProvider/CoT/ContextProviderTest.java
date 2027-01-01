package de.fhlintstone.process;

import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.instance.model.api.BaseRuntimeElementDefinition;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Observation;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextProviderTest {

    private ContextProvider provider;

    @Before
    public void setUp() {
        provider = new ContextProvider();
    }

    /* -------------------------------------------------
     *  Tests for getFhirVersion() / setFhirVersion(...)
     * ------------------------------------------------- */

    @Test
    public void testGetFhirVersion_InitiallyEmpty() {
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertFalse("Version should be empty before it is set", version.isPresent());
    }

    @Test
    public void testSetFhirVersion_FirstCall_StoresVersion() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<FhirVersionEnum> version = provider.getFhirVersion();
        assertTrue("Version should be present after set", version.isPresent());
        assertEquals(FhirVersionEnum.R4, version.get());
    }

    @Test
    public void testSetFhirVersion_SameVersionAfterContextCreation_NoException() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // force context creation
        IParser parser = provider.newJsonParser();
        assertNotNull(parser);

        // set the same version again – should be a no‑op
        provider.setFhirVersion(FhirVersionEnum.R4);
        // still the same version
        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFhirVersion_DifferentVersionAfterContextCreation_Throws() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // create the context
        provider.newJsonParser();

        // attempt to change the version – must fail
        provider.setFhirVersion(FhirVersionEnum.DSTU3);
    }

    /* -------------------------------------------------
     *  Tests for newJsonParser()
     * ------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testNewJsonParser_WithoutVersionSet_Throws() {
        provider.newJsonParser(); // should fail because version is not defined
    }

    @Test
    public void testNewJsonParser_WithVersionSet_ReturnsParser() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        IParser parser = provider.newJsonParser();
        assertNotNull("Parser must not be null", parser);
        // The parser returned by HAPI implements IParser; we can verify its class name contains 'Json'
        assertThat(parser.getClass().getSimpleName().toLowerCase(), containsString("json"));
    }

    /* -------------------------------------------------
     *  Tests for getElementDefinition(String)
     * ------------------------------------------------- */

    @Test
    public void testGetElementDefinition_ByValidName_ReturnsDefinition() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition("Patient");
        assertTrue("Definition for 'Patient' should be present", def.isPresent());
    }

    @Test
    public void testGetElementDefinition_ByInvalidName_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition("NonExistingElementXYZ");
        assertFalse("Definition for unknown name should be empty", def.isPresent());
    }

    @Test
    public void testGetElementDefinition_ByNullName_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition((String) null);
        assertFalse("Definition for null name should be empty", def.isPresent());
    }

    /* -------------------------------------------------
     *  Tests for getElementDefinition(Class)
     * ------------------------------------------------- */

    @Test
    public void testGetElementDefinition_ByValidClass_ReturnsDefinition() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition(Patient.class);
        assertTrue("Definition for Patient.class should be present", def.isPresent());
    }

    @Test
    public void testGetElementDefinition_ByNullClass_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> def = provider.getElementDefinition((Class<? extends IBase>) null);
        assertFalse("Definition for null class should be empty", def.isPresent());
    }

    /* -------------------------------------------------
     *  Tests for getResourceDefinition(String)
     * ------------------------------------------------- */

    @Test
    public void testGetResourceDefinition_ByValidName_ReturnsDefinition() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<org.hl7.fhir.r4.model.Patient> res = provider.getResourceDefinition("Patient")
                .map(rd -> (org.hl7.fhir.r4.model.Patient) rd.getImplementingClass());
        // The above mapping is just to ensure we really got a patient‑type definition.
        assertTrue("Resource definition for 'Patient' should be present", res.isPresent());
    }

    @Test
    public void testGetResourceDefinition_ByInvalidName_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<org.hl7.fhir.r4.model.Patient> res = provider.getResourceDefinition("NonExistingResourceXYZ")
                .map(rd -> (org.hl7.fhir.r4.model.Patient) rd.getImplementingClass());
        assertFalse("Resource definition for unknown name should be empty", res.isPresent());
    }

    @Test
    public void testGetResourceDefinition_ByNullName_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<org.hl7.fhir.r4.model.Patient> res = provider.getResourceDefinition((String) null)
                .map(rd -> (org.hl7.fhir.r4.model.Patient) rd.getImplementingClass());
        assertFalse("Resource definition for null name should be empty", res.isPresent());
    }

    /* -------------------------------------------------
     *  Tests for getResourceDefinition(IBaseResource)
     * ------------------------------------------------- */

    @Test
    public void testGetResourceDefinition_ByValidResource_ReturnsDefinition() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Patient patient = new Patient();
        Optional<org.hl7.fhir.r4.model.Patient> res = provider.getResourceDefinition(patient)
                .map(rd -> (org.hl7.fhir.r4.model.Patient) rd.getImplementingClass());
        assertTrue("Resource definition for a Patient instance should be present", res.isPresent());
    }

    @Test
    public void testGetResourceDefinition_ByNullResource_ReturnsEmpty() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<org.hl7.fhir.r4.model.Patient> res = provider.getResourceDefinition((IBaseResource) null)
                .map(rd -> (org.hl7.fhir.r4.model.Patient) rd.getImplementingClass());
        assertFalse("Resource definition for null resource should be empty", res.isPresent());
    }

    /* -------------------------------------------------
     *  Additional sanity test – ensure that after an exception
     *  the provider can still be used (context is not left in a
     *  corrupted state).
     * ------------------------------------------------- */

    @Test
    public void testProviderRemainsUsableAfterFailedVersionChange() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.newJsonParser(); // instantiate context

        try {
            provider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException ignored) {
            // expected
        }

        // The original version and context should still be functional
        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
        IParser parser = provider.newJsonParser();
        assertNotNull(parser);
    }
}
