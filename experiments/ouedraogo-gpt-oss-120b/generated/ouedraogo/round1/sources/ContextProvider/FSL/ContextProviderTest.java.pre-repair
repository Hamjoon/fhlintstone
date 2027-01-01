package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ContextProviderTest {

    /* ----------------------------------------------------------------------
     *  Basic version handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFhirVersion() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<FhirVersionEnum> opt = provider.getFhirVersion();
        assertTrue("FHIR version should be present after set", opt.isPresent());
        assertEquals(FhirVersionEnum.R4, opt.get());
    }

    @Test
    public void testSetFhirVersionTwiceSameVersionDoesNotThrow() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        // second call with the same version – still allowed because the context has not been created yet
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFhirVersionAfterContextCreatedDifferentThrows() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        // force context creation
        provider.newJsonParser();
        // now try to change the version – should throw
        provider.setFhirVersion(FhirVersionEnum.DSTU3);
    }

    @Test
    public void testSetFhirVersionAfterContextCreatedSameVersionDoesNotThrow() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        // force context creation
        IParser parser = provider.newJsonParser();
        assertNotNull(parser);
        // setting the *same* version again is a no‑op and must not fail
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
    }

    /* ----------------------------------------------------------------------
     *  Parser creation
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testNewJsonParserWithoutVersionThrows() {
        ContextProvider provider = new ContextProvider();
        provider.newJsonParser(); // no version set → IllegalStateException
    }

    @Test
    public void testNewJsonParserReturnsParserInstance() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        IParser parser = provider.newJsonParser();
        assertNotNull("Parser must not be null", parser);
    }

    /* ----------------------------------------------------------------------
     *  Element definition – by name
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetElementDefinitionByNameExists() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> opt = provider.getElementDefinition("Patient");
        assertTrue("Element definition for 'Patient' should be present", opt.isPresent());
    }

    @Test
    public void testGetElementDefinitionByNameNotExists() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> opt = provider.getElementDefinition("NonExistentElementXYZ");
        assertFalse("Element definition for an unknown name must be empty", opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Element definition – by class
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetElementDefinitionByClassExists() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> opt = provider.getElementDefinition(Patient.class);
        assertTrue("Element definition for Patient.class should be present", opt.isPresent());
    }

    @Test
    public void testGetElementDefinitionByClassNullReturnsEmpty() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<BaseRuntimeElementDefinition<?>> opt = provider.getElementDefinition((Class<? extends org.hl7.fhir.instance.model.api.IBase>) null);
        assertFalse("Passing null class should result in empty Optional", opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Resource definition – by name
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetResourceDefinitionByNameExists() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> opt = provider.getResourceDefinition("Patient");
        assertTrue("Resource definition for 'Patient' should be present", opt.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByNameNotExists() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> opt = provider.getResourceDefinition("NonExistentResourceXYZ");
        assertFalse("Resource definition for an unknown name must be empty", opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Resource definition – by resource instance
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetResourceDefinitionByResourceInstance() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Patient patient = new Patient(); // concrete implementation of IBaseResource
        Optional<RuntimeResourceDefinition> opt = provider.getResourceDefinition(patient);
        assertTrue("Resource definition for a Patient instance should be present", opt.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByResourceNullReturnsEmpty() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        Optional<RuntimeResourceDefinition> opt = provider.getResourceDefinition((Patient) null);
        assertFalse("Passing null resource should result in empty Optional", opt.isPresent());
    }
}
