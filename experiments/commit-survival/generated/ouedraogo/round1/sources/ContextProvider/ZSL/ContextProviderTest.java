
package de.fhlintstone.process;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for {@link ContextProvider}.
 *
 * <p>Tests cover the default constructor, the FHIR version handling
 * (including the immutability of the version once a context has been
 * created) and all look-up methods which lazily instantiate the
 * {@link ca.uhn.fhir.context.FhirContext}.</p>
 */
public class ContextProviderTest {

    /** Name of the Patient resource / element. */
    private static final String PATIENT = "Patient";

    /** Name of the Observation resource / element. */
    private static final String OBSERVATION = "Observation";

    /** A name which is definitely not known to any FHIR version. */
    private static final String UNKNOWN_NAME = "ThisElementDoesNotExistAtAll";

    private ContextProvider contextProvider;

    /**
     * Create a fresh provider before every test.
     */
    @Before
    public void setUp() {
        contextProvider = new ContextProvider();
    }

    // ------------------------------------------------------------------
    // constructor / getFhirVersion()
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesProviderWithoutFhirVersion() {
        ContextProvider provider = new ContextProvider();

        assertNotNull(provider);
        assertThat(provider.getFhirVersion(), is(Optional.<FhirVersionEnum>empty()));
        assertFalse(provider.getFhirVersion().isPresent());
    }

    @Test
    public void testProviderCanBeUsedAsIContextProvider() {
        IContextProvider provider = new ContextProvider();

        assertNotNull(provider);
        assertThat(provider.getFhirVersion(), is(Optional.<FhirVersionEnum>empty()));
    }

    @Test
    public void testGetFhirVersionReturnsTheStoredVersion() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));
        assertTrue(contextProvider.getFhirVersion().isPresent());
        assertEquals(FhirVersionEnum.R4, contextProvider.getFhirVersion().orElseThrow());
    }

    // ------------------------------------------------------------------
    // setFhirVersion()
    // ------------------------------------------------------------------

    @Test
    public void testSetFhirVersionStoresTheGivenVersion() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));
    }

    @Test
    public void testSetFhirVersionMayBeChangedBeforeTheContextIsCreated() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        contextProvider.setFhirVersion(FhirVersionEnum.DSTU3);

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.DSTU3)));
    }

    @Test
    public void testSetFhirVersionWithSameVersionAfterContextCreationIsAllowed() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(contextProvider.newJsonParser());

        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));
        assertNotNull(contextProvider.newJsonParser());
    }

    @Test
    public void testSetFhirVersionWithDifferentVersionAfterContextCreationThrows() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        // force the lazy instantiation of the FHIR context
        assertNotNull(contextProvider.newJsonParser());

        try {
            contextProvider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected an IllegalStateException when changing the FHIR version after context instantiation");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Changing the FHIR version after context instantiation is not allowed."));
        }

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));
    }

    @Test
    public void testGetFhirVersionIsUnchangedAfterFailedVersionChange() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(contextProvider.getElementDefinition(PATIENT));

        try {
            contextProvider.setFhirVersion(FhirVersionEnum.DSTU3);
            fail("Expected an IllegalStateException when changing the FHIR version after context instantiation");
        } catch (final IllegalStateException e) {
            assertNotNull(e.getMessage());
        }

        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));
    }

    // ------------------------------------------------------------------
    // newJsonParser()
    // ------------------------------------------------------------------

    @Test
    public void testNewJsonParserThrowsIfNoFhirVersionIsSet() {
        try {
            contextProvider.newJsonParser();
            fail("Expected an IllegalStateException when no FHIR version has been set");
        } catch (final IllegalStateException e) {
            assertThat(e.getMessage(),
                    containsString("Unable to instantiate the context without a FHIR version set."));
        }
    }

    @Test
    public void testNewJsonParserReturnsParserForConfiguredVersion() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        IParser parser = contextProvider.newJsonParser();

        assertThat(parser, is(notNullValue()));
    }

    @Test
    public void testNewJsonParserReturnsWorkingParser() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        IParser parser = contextProvider.newJsonParser();
        Patient patient = new Patient();
        patient.setId("Patient/example");

        String json = parser.encodeResourceToString(patient);

        assertThat(json, containsString(PATIENT));
        assertThat(json, containsString("example"));

        IBaseResource parsed = parser.parseResource(json);
        assertThat(parsed, is(instanceOf(Patient.class)));
        assertThat(((Patient) parsed).getIdElement().getValue(), is("Patient/example"));
    }

    @Test
    public void testNewJsonParserReusesTheSameContext() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        IParser firstParser = contextProvider.newJsonParser();
        IParser secondParser = contextProvider.newJsonParser();

        assertThat(firstParser, is(notNullValue()));
        assertThat(secondParser, is(notNullValue()));

        // both parsers are based on the same (cached) context, therefore the
        // element definitions delivered by the provider are identical instances
        Optional<BaseRuntimeElementDefinition<?>> first = contextProvider.getElementDefinition(PATIENT);
        Optional<BaseRuntimeElementDefinition<?>> second = contextProvider.getElementDefinition(PATIENT);

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertSame(first.get(), second.get());
    }

    // ------------------------------------------------------------------
    // getElementDefinition(String)
    // ------------------------------------------------------------------

    @Test
    public void testGetElementDefinitionByNameReturnsDefinition() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(PATIENT);

        assertThat(definition, is(notNullValue()));
        assertTrue(definition.isPresent());
        assertEquals(PATIENT, definition.get().getName());
        assertThat(definition.get(), is(instanceOf(RuntimeResourceDefinition.class)));
    }

    @Test
    public void testGetElementDefinitionByNameForSecondResource() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(OBSERVATION);

        assertTrue(definition.isPresent());
        assertEquals(OBSERVATION, definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionByUnknownNameReturnsEmptyOptional() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(UNKNOWN_NAME);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByUnknownNameDoesNotBreakProvider() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        assertFalse(contextProvider.getElementDefinition(UNKNOWN_NAME).isPresent());

        // the provider is still usable afterwards
        assertTrue(contextProvider.getElementDefinition(PATIENT).isPresent());
    }

    @Test
    public void testGetElementDefinitionByNameWithoutVersionReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(PATIENT);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
        assertFalse(contextProvider.getFhirVersion().isPresent());
    }

    // ------------------------------------------------------------------
    // getElementDefinition(Class)
    // ------------------------------------------------------------------

    @Test
    public void testGetElementDefinitionByClassReturnsDefinition() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(Patient.class);

        assertThat(definition, is(notNullValue()));
        assertTrue(definition.isPresent());
        assertEquals(PATIENT, definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionByClassForSecondResource() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(Observation.class);

        assertTrue(definition.isPresent());
        assertEquals(OBSERVATION, definition.get().getName());
    }

    @Test
    public void testGetElementDefinitionByUnknownClassReturnsEmptyOptional() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<BaseRuntimeElementDefinition<?>> definition =
                contextProvider.getElementDefinition((Class<? extends org.hl7.fhir.instance.model.api.IBase>)
                        IBaseResource.class);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetElementDefinitionByClassWithoutVersionReturnsEmptyOptional() {
        Optional<BaseRuntimeElementDefinition<?>> definition = contextProvider.getElementDefinition(Patient.class);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    // ------------------------------------------------------------------
    // getResourceDefinition(String)
    // ------------------------------------------------------------------

    @Test
    public void testGetResourceDefinitionByNameReturnsDefinition() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(PATIENT);

        assertThat(definition, is(notNullValue()));
        assertTrue(definition.isPresent());
        assertEquals(PATIENT, definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByNameForSecondResource() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(OBSERVATION);

        assertTrue(definition.isPresent());
        assertEquals(OBSERVATION, definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByUnknownNameReturnsEmptyOptional() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(UNKNOWN_NAME);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByNameWithoutVersionReturnsEmptyOptional() {
        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(PATIENT);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    // ------------------------------------------------------------------
    // getResourceDefinition(IBaseResource)
    // ------------------------------------------------------------------

    @Test
    public void testGetResourceDefinitionByResourceInstanceReturnsDefinition() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(new Patient());

        assertThat(definition, is(notNullValue()));
        assertTrue(definition.isPresent());
        assertEquals(PATIENT, definition.get().getName());
        assertThat(definition.get(), is(instanceOf(RuntimeResourceDefinition.class)));
    }

    @Test
    public void testGetResourceDefinitionByResourceInstanceForSecondResource() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(new Observation());

        assertTrue(definition.isPresent());
        assertEquals(OBSERVATION, definition.get().getName());
    }

    @Test
    public void testGetResourceDefinitionByResourceInstanceMatchesNameLookup() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> byName = contextProvider.getResourceDefinition(PATIENT);
        Optional<RuntimeResourceDefinition> byInstance = contextProvider.getResourceDefinition(new Patient());

        assertTrue(byName.isPresent());
        assertTrue(byInstance.isPresent());
        assertSame(byName.get(), byInstance.get());
    }

    @Test
    public void testGetResourceDefinitionByNullResourceReturnsEmptyOptional() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition((IBaseResource) null);

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    @Test
    public void testGetResourceDefinitionByResourceWithoutVersionReturnsEmptyOptional() {
        Optional<RuntimeResourceDefinition> definition = contextProvider.getResourceDefinition(new Patient());

        assertThat(definition, is(notNullValue()));
        assertFalse(definition.isPresent());
    }

    // ------------------------------------------------------------------
    // combined behaviour
    // ------------------------------------------------------------------

    @Test
    public void testAllLookUpsShareOneInstantiatedContext() {
        contextProvider.setFhirVersion(FhirVersionEnum.R4);

        // no context may be created by the version handling alone
        assertThat(contextProvider.getFhirVersion(), is(Optional.of(FhirVersionEnum.R4)));

        IParser parser = contextProvider.newJsonParser();
        assertThat(parser, is(notNullValue()));

        Optional<BaseRuntimeElementDefinition<?>> elementDefinition = contextProvider.getElementDefinition(PATIENT);
        Optional<RuntimeResourceDefinition> resourceDefinition = contextProvider.getResourceDefinition(PATIENT);
        Optional<RuntimeResourceDefinition> resourceByInstance =
                contextProvider.getResourceDefinition(new Patient());

        assertTrue(elementDefinition.isPresent());
        assertTrue(resourceDefinition.isPresent());
        assertTrue(resourceByInstance.isPresent());
        assertSame(resourceDefinition.get(), resourceByInstance.get());
        assertSame(elementDefinition.get(), resourceDefinition.get());
    }
}
