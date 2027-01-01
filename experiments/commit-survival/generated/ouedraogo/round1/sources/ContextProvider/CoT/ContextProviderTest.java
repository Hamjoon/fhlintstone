package de.fhlintstone.process;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ContextProvider}.
 */
public class ContextProviderTest {

    private static final String RESOURCE_NAME_PATIENT = "Patient";
    private static final String UNKNOWN_ELEMENT_NAME = "com.example.NotAKnownElement";
    private static final String UNKNOWN_RESOURCE_NAME = "com.example.NotAKnownResource";

    private static final String MSG_NO_VERSION = "Unable to instantiate the context without a FHIR version set.";
    private static final String MSG_VERSION_IMMUTABLE =
            "Changing the FHIR version after context instantiation is not allowed.";

    /**
     * A provider whose FHIR context has already been instantiated (expensive), reused by all
     * read-only test cases to keep the test suite fast.
     */
    private static ContextProvider warmedUpProvider;

    @BeforeClass
    public static void initSharedProvider() {
        warmedUpProvider = new ContextProvider();
        warmedUpProvider.setFhirVersion(FhirVersionEnum.R4);
        // forces the lazy FhirContext instantiation inside ContextProvider#get()
        assertNotNull(warmedUpProvider.newJsonParser());
    }

    // -----------------------------------------------------------------------------------------
    // Constructor / getFhirVersion()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesProviderWithoutFhirVersion() {
        ContextProvider provider = new ContextProvider();

        assertNotNull(provider);
        assertThat(provider, Matchers.instanceOf(IContextProvider.class));
        assertFalse("A new provider must not have a FHIR version.", provider.getFhirVersion().isPresent());
        assertEquals(Optional.empty(), provider.getFhirVersion());
    }

    @Test
    public void testGetFhirVersionReturnsEmptyOptionalBeforeAnySetterCall() {
        ContextProvider provider = new ContextProvider();

        Optional<FhirVersionEnum> version = provider.getFhirVersion();

        assertNotNull(version);
        assertTrue(version.isEmpty());
    }

    // -----------------------------------------------------------------------------------------
    // setFhirVersion()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testSetFhirVersionStoresTheGivenVersion() {
        ContextProvider provider = new ContextProvider();

        provider.setFhirVersion(FhirVersionEnum.R4);

        assertTrue(provider.getFhirVersion().isPresent());
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().get());
        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test
    public void testSetFhirVersionMayBeOverwrittenWhileNoContextExistsYet() {
        ContextProvider provider = new ContextProvider();

        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.setFhirVersion(FhirVersionEnum.DSTU3);

        assertEquals("Overwriting is allowed until the context is instantiated.",
                Optional.of(FhirVersionEnum.DSTU3), provider.getFhirVersion());
    }

    @Test
    public void testSetFhirVersionIsRepeatedlyIdempotentBeforeContextCreation() {
        ContextProvider provider = new ContextProvider();

        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.setFhirVersion(FhirVersionEnum.R4);
        provider.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test
    public void testProvidersDoNotShareTheirState() {
        ContextProvider first = new ContextProvider();
        ContextProvider second = new ContextProvider();

        first.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), first.getFhirVersion());
        assertFalse(second.getFhirVersion().isPresent());
    }

    @Test
    public void testSetNullFhirVersionIsRejected() {
        ContextProvider provider = new ContextProvider();

        try {
            provider.setFhirVersion(null);
            fail("Setting a null FHIR version must not silently succeed.");
        } catch (final NullPointerException | IllegalStateException expected) {
            // Optional.of(null) -> NullPointerException, or the immutability guard -> IllegalStateException
            assertNotNull(expected);
        }
        assertFalse("The version must not have been stored.", provider.getFhirVersion().isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // newJsonParser()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testNewJsonParserCreatesContextFromConfiguredVersion() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);

        IParser parser = provider.newJsonParser();

        assertNotNull(parser);
        assertEquals("The version must be kept after context instantiation.",
                Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test
    public void testNewJsonParserCanBeCalledMultipleTimes() {
        IParser first = warmedUpProvider.newJsonParser();
        IParser second = warmedUpProvider.newJsonParser();

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(Optional.of(FhirVersionEnum.R4), warmedUpProvider.getFhirVersion());
    }

    @Test
    public void testNewJsonParserWithoutFhirVersionThrowsIllegalStateException() {
        ContextProvider provider = new ContextProvider();

        try {
            provider.newJsonParser();
            fail("Expected an IllegalStateException because no FHIR version was set.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(MSG_NO_VERSION));
        }
        assertFalse("The failed call must not store a version.", provider.getFhirVersion().isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // Immutability of the FHIR version once the context exists
    // -----------------------------------------------------------------------------------------

    @Test
    public void testSetDifferentFhirVersionAfterContextInstantiationThrows() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(provider.newJsonParser());

        try {
            provider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected an IllegalStateException because the context is already instantiated.");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString(MSG_VERSION_IMMUTABLE));
        }

        assertEquals("The original version must be preserved.",
                Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    @Test
    public void testProviderStaysUsableAfterRejectedVersionChange() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(provider.newJsonParser());

        try {
            provider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected an IllegalStateException.");
        } catch (final IllegalStateException expected) {
            assertNotNull(expected);
        }

        assertNotNull("The provider must still deliver parsers.", provider.newJsonParser());
        assertTrue(provider.getResourceDefinition(RESOURCE_NAME_PATIENT).isPresent());
    }

    @Test
    public void testSetSameFhirVersionAfterContextInstantiationIsAllowed() {
        ContextProvider provider = new ContextProvider();
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(provider.newJsonParser());

        provider.setFhirVersion(FhirVersionEnum.R4);

        assertEquals(Optional.of(FhirVersionEnum.R4), provider.getFhirVersion());
    }

    // -----------------------------------------------------------------------------------------
    // getElementDefinition(String)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetElementDefinitionByKnownNameReturnsDefinition() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition(RESOURCE_NAME_PATIENT);

        assertTrue(definition.isPresent());
        assertEquals(RESOURCE_NAME_PATIENT, definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionByUnknownNameReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition(UNKNOWN_ELEMENT_NAME);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByNullNameReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition((String) null);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByNameWithoutFhirVersionReturnsEmptyOptional() {
        ContextProvider provider = new ContextProvider();

        Optional<BaseRuntimeElementDefinition<?>> definition = provider.getElementDefinition(RESOURCE_NAME_PATIENT);

        assertNotNull(definition);
        assertFalse("The internal IllegalStateException must be swallowed.", definition.isPresent());
        assertFalse(provider.getFhirVersion().isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // getElementDefinition(Class)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetElementDefinitionByKnownTypeReturnsDefinition() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition(Patient.class);

        assertTrue(definition.isPresent());
        assertEquals(RESOURCE_NAME_PATIENT, definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionByUnsupportedTypeReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition(IBaseResource.class);

        assertNotNull(definition);
        assertFalse("A plain FHIR interface has no element definition.", definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByNullTypeReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition =
                warmedUpProvider.getElementDefinition((Class<? extends org.hl7.fhir.instance.model.api.IBase>) null);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByTypeWithoutFhirVersionReturnsEmptyOptional() {
        ContextProvider provider = new ContextProvider();

        Optional<BaseRuntimeElementDefinition<?>> definition = provider.getElementDefinition(Patient.class);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // getResourceDefinition(String)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetResourceDefinitionByKnownNameReturnsDefinition() {
        Optional<RuntimeResourceDefinition> definition =
                warmedUpProvider.getResourceDefinition(RESOURCE_NAME_PATIENT);

        assertTrue(definition.isPresent());
        assertEquals(RESOURCE_NAME_PATIENT, definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByUnknownNameReturnsEmptyOptional() {
        Optional<RuntimeResourceDefinition> definition =
                warmedUpProvider.getResourceDefinition(UNKNOWN_RESOURCE_NAME);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByNullNameReturnsEmptyOptional() {
        Optional<RuntimeResourceDefinition> definition =
                warmedUpProvider.getResourceDefinition((String) null);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByNameWithoutFhirVersionReturnsEmptyOptional() {
        ContextProvider provider = new ContextProvider();

        Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(RESOURCE_NAME_PATIENT);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // getResourceDefinition(IBaseResource)
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetResourceDefinitionByResourceInstanceReturnsDefinition() {
        Optional<RuntimeResourceDefinition> definition = warmedUpProvider.getResourceDefinition(new Patient());

        assertTrue(definition.isPresent());
        assertEquals(RESOURCE_NAME_PATIENT, definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByNullResourceReturnsEmptyOptional() {
        Optional<RuntimeResourceDefinition> definition =
                warmedUpProvider.getResourceDefinition((IBaseResource) null);

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByResourceWithoutFhirVersionReturnsEmptyOptional() {
        ContextProvider provider = new ContextProvider();

        Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(new Patient());

        assertNotNull(definition);
        assertFalse(definition.isPresent());
    }
}
