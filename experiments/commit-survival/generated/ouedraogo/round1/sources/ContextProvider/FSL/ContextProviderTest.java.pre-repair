package de.fhlintstone.process;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;

/**
 * Test cases for {@link ContextProvider}.
 */
public class ContextProviderTest {

    private static final String PATIENT_JSON = "{\"resourceType\":\"Patient\",\"id\":\"example\"}";

    private ContextProvider provider;

    @Before
    public void setUp() {
        provider = new ContextProvider();
    }

    /**
     * Creates a provider that already has a FHIR version assigned (but no context yet).
     */
    private ContextProvider versionedProvider(final FhirVersionEnum version) {
        final ContextProvider result = new ContextProvider();
        result.setFhirVersion(version);
        return result;
    }

    @Test
    public void testNewInstanceIsAnIContextProviderWithoutFhirVersion() {
        final IContextProvider contextProvider = new ContextProvider();
        assertNotNull(contextProvider);
        assertFalse(contextProvider.getFhirVersion().isPresent());
        assertEquals(Optional.empty(), contextProvider.getFhirVersion());
    }

    @Test
    public void testSetFhirVersionStoresTheGivenVersion() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertTrue(provider.getFhirVersion().isPresent());
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().get());
    }

    @Test
    public void testSetFhirVersionCanBeChangedWhileNoContextExists() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().get());

        // no context has been instantiated yet, therefore the version may still be replaced
        provider.setFhirVersion(FhirVersionEnum.STU3);
        assertEquals(FhirVersionEnum.STU3, provider.getFhirVersion().get());
    }

    @Test(expected = NullPointerException.class)
    public void testSetNullFhirVersionIsRejected() {
        provider.setFhirVersion(null);
    }

    @Test
    public void testNewJsonParserWithoutFhirVersionThrowsIllegalStateException() {
        try {
            provider.newJsonParser();
            fail("Expected an IllegalStateException because no FHIR version has been set");
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage().contains("without a FHIR version"));
        }
    }

    @Test
    public void testNewJsonParserUsesTheConfiguredFhirVersion() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);

        final IParser parser = r4Provider.newJsonParser();
        assertNotNull(parser);

        // the underlying context is created once and reused afterwards
        assertNotNull(r4Provider.newJsonParser());
        assertEquals(FhirVersionEnum.R4, r4Provider.getFhirVersion().get());
    }

    @Test
    public void testSetSameFhirVersionAfterContextInstantiationIsAllowed() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertNotNull(r4Provider.newJsonParser());

        // setting the very same version again must not fail
        r4Provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, r4Provider.getFhirVersion().get());
    }

    @Test
    public void testChangingFhirVersionAfterContextInstantiationThrowsIllegalStateException() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertNotNull(r4Provider.newJsonParser());

        try {
            r4Provider.setFhirVersion(FhirVersionEnum.STU3);
            fail("Expected an IllegalStateException because the context is already instantiated");
        } catch (final IllegalStateException e) {
            assertTrue(e.getMessage().contains("Changing the FHIR version"));
        }

        // the version has not been modified
        assertEquals(FhirVersionEnum.R4, r4Provider.getFhirVersion().get());
    }

    @Test
    public void testGetElementDefinitionByElementName() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);

        final Optional<BaseRuntimeElementDefinition<?>> definition = r4Provider.getElementDefinition("Patient");
        assertTrue(definition.isPresent());
        assertEquals("Patient", definition.get().getName());

        // repeated lookups are served from the same cached context
        assertSame(definition.get(), r4Provider.getElementDefinition("Patient").get());
    }

    @Test
    public void testGetElementDefinitionByElementType() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);

        final Class<? extends IBase> patientType =
                r4Provider.getElementDefinition("Patient").get().getClassForType();
        final Optional<BaseRuntimeElementDefinition<?>> definition = r4Provider.getElementDefinition(patientType);

        assertTrue(definition.isPresent());
        assertEquals("Patient", definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionForUnknownElementNameIsEmpty() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertFalse(r4Provider.getElementDefinition("ThisElementDoesNotExist").isPresent());
    }

    @Test
    public void testGetElementDefinitionForUnsupportedTypeIsEmpty() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertFalse(r4Provider.getElementDefinition(IBase.class).isPresent());
    }

    @Test
    public void testGetElementDefinitionWithoutFhirVersionIsEmpty() {
        assertFalse(provider.getElementDefinition("Patient").isPresent());
        assertFalse(provider.getElementDefinition(IBase.class).isPresent());
    }

    @Test
    public void testGetResourceDefinitionByResourceName() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);

        final Optional<RuntimeResourceDefinition> definition = r4Provider.getResourceDefinition("Patient");
        assertTrue(definition.isPresent());
        assertEquals("Patient", definition.get().getName());

        assertSame(definition.get(), r4Provider.getResourceDefinition("Patient").get());
    }

    @Test
    public void testGetResourceDefinitionByResourceInstance() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);

        final IParser parser = r4Provider.newJsonParser();
        final IBaseResource resource = parser.parseResource(PATIENT_JSON);
        assertNotNull(resource);

        final Optional<RuntimeResourceDefinition> definition = r4Provider.getResourceDefinition(resource);
        assertTrue(definition.isPresent());
        assertEquals("Patient", definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionForUnknownResourceNameIsEmpty() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertFalse(r4Provider.getResourceDefinition("ThisResourceDoesNotExist").isPresent());
    }

    @Test
    public void testGetResourceDefinitionForNullResourceIsEmpty() {
        final ContextProvider r4Provider = versionedProvider(FhirVersionEnum.R4);
        assertFalse(r4Provider.getResourceDefinition((IBaseResource) null).isPresent());
    }

    @Test
    public void testGetResourceDefinitionWithoutFhirVersionIsEmpty() {
        assertFalse(provider.getResourceDefinition("Patient").isPresent());
        assertFalse(provider.getResourceDefinition((IBaseResource) null).isPresent());
    }
}
