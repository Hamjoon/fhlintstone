package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link GeneratedTypeNameRegistry}.
 *
 * <p>Constraint honoured throughout: only types, constructors and methods that appear in the class
 * under test or in the published dependency signatures are used. In particular
 * {@code ProcessConfiguration}, {@code ValueSetEnumConfiguration} and
 * {@code StructureDefinitionClassConfiguration} expose no usable constructor or factory in the
 * given signatures, therefore the configuration driven code paths ({@code processValueSet},
 * {@code processStructureDefinition}, {@code determineNamespace}, {@code validateName}) cannot be
 * driven through their public entry point. The positive lookup paths are therefore exercised by
 * seeding the two internal registries (fields declared in the class under test) reflectively, while
 * all remaining behaviour is verified through the public interface only.</p>
 */
public class GeneratedTypeNameRegistryTest {

    private static final String NAMESPACE = "de.fhlintstone.fhir.r4";

    private static final URI VALUE_SET_ADMINISTRATIVE_GENDER =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI STRUCTURE_DEFINITION_PATIENT =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI STRUCTURE_DEFINITION_OBSERVATION =
            URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    private static final ClassName ADMINISTRATIVE_GENDER_ENUM = ClassName.get(NAMESPACE, "AdministrativeGender");
    private static final ClassName PATIENT_CLASS = ClassName.get(NAMESPACE, "Patient");
    private static final ClassName OBSERVATION_CLASS = ClassName.get(NAMESPACE, "Observation");
    private static final ClassName PATIENT_NAME_CLASS = PATIENT_CLASS.nestedClass("Name");

    private GeneratedTypeNameRegistry registry;

    @Before
    public void setUp() {
        this.registry = new GeneratedTypeNameRegistry();
    }

    // -----------------------------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static Map<URI, ClassName> internalMapOf(final GeneratedTypeNameRegistry target, final String fieldName)
            throws Exception {
        final Field field = GeneratedTypeNameRegistry.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (Map<URI, ClassName>) field.get(target);
    }

    private void registerEnumName(final URI uri, final ClassName className) throws Exception {
        internalMapOf(this.registry, "enumNames").put(uri, className);
    }

    private void registerClassName(final URI uri, final ClassName className) throws Exception {
        internalMapOf(this.registry, "classNames").put(uri, className);
    }

    /**
     * Mirrors the URI composition used by the registry for nested elements:
     * {@code new URI(parentURI.getScheme(), parentURI.getSchemeSpecificPart(), elementId)}.
     */
    private static URI nestedUri(final URI parentUri, final String elementId) throws URISyntaxException {
        return new URI(parentUri.getScheme(), parentUri.getSchemeSpecificPart(), elementId);
    }

    // -----------------------------------------------------------------------------------------
    // instantiatiation / contract
    // -----------------------------------------------------------------------------------------

    @Test
    public void registryIsAvailableThroughItsPublicInterface() {
        final IGeneratedTypeNameRegistry underTest = new GeneratedTypeNameRegistry();

        assertNotNull(underTest);
        assertThat(underTest, Matchers.instanceOf(GeneratedTypeNameRegistry.class));
    }

    // -----------------------------------------------------------------------------------------
    // getEnumName
    // -----------------------------------------------------------------------------------------

    @Test
    public void getEnumNameIsEmptyWhenNothingHasBeenRegistered() {
        final Optional<ClassName> result = this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER);

        assertFalse("No ValueSet has been registered yet.", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getEnumNameReturnsTheRegisteredClassName() throws Exception {
        registerEnumName(VALUE_SET_ADMINISTRATIVE_GENDER, ADMINISTRATIVE_GENDER_ENUM);

        final Optional<ClassName> result = this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER);

        assertTrue(result.isPresent());
        assertSame(ADMINISTRATIVE_GENDER_ENUM, result.get());
        assertEquals(ADMINISTRATIVE_GENDER_ENUM, result.get());
    }

    // -----------------------------------------------------------------------------------------
    // getClassName
    // -----------------------------------------------------------------------------------------

    @Test
    public void getClassNameIsEmptyWhenNothingHasBeenRegistered() {
        final Optional<ClassName> result = this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT);

        assertFalse("No StructureDefinition has been registered yet.", result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getClassNameReturnsTheRegisteredClassName() throws Exception {
        registerClassName(STRUCTURE_DEFINITION_PATIENT, PATIENT_CLASS);

        final Optional<ClassName> result = this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT);

        assertTrue(result.isPresent());
        assertSame(PATIENT_CLASS, result.get());
    }

    // -----------------------------------------------------------------------------------------
    // getNestedClassName
    // -----------------------------------------------------------------------------------------

    @Test
    public void getNestedClassNameIsEmptyWhenNothingHasBeenRegistered() {
        final Optional<ClassName> result = this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name");

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void getNestedClassNameReturnsTheRegisteredNestedClassName() throws Exception {
        registerClassName(nestedUri(STRUCTURE_DEFINITION_PATIENT, "Patient.name"), PATIENT_NAME_CLASS);

        final Optional<ClassName> result =
                this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name");

        assertTrue(result.isPresent());
        assertEquals(PATIENT_CLASS.nestedClass("Name"), result.get());
        assertEquals(PATIENT_NAME_CLASS, result.get());
    }

    @Test
    public void nestedClassLookupIsScopedToTheRequestedElementId() throws Exception {
        registerClassName(nestedUri(STRUCTURE_DEFINITION_PATIENT, "Patient.name"), PATIENT_NAME_CLASS);

        assertTrue(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.birthDate").isPresent());
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_OBSERVATION, "Patient.name").isPresent());
    }

    @Test
    public void nestedClassLookupAppendsTheElementIdAsUriFragment() throws Exception {
        // the scheme specific part of an absolute http URI already carries the authority,
        // hence appending the fragment yields the documented "…/Patient#Patient.name" form
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name"),
                nestedUri(STRUCTURE_DEFINITION_PATIENT, "Patient.name"));

        registerClassName(STRUCTURE_DEFINITION_PATIENT, PATIENT_CLASS);
        assertFalse("The plain StructureDefinition URI must not satisfy a nested lookup.",
                this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());

        registerClassName(URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name"),
                PATIENT_NAME_CLASS);
        assertEquals(Optional.of(PATIENT_NAME_CLASS),
                this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name"));
    }

    @Test
    public void elementIdsWithAdditionalSegmentsOrEmptyOnesStayResolvable() {
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name/family").isPresent());
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "").isPresent());
    }

    @Test
    public void getNestedClassNameRejectsElementIdsThatCannotBeEncodedIntoAUri() throws Exception {
        try {
            this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient name");
            fail("Expected a RuntimeException for an element ID that is not a valid URI fragment.");
        } catch (final RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to create URI for nested class of parent URI"));
            assertThat(e.getMessage(), Matchers.containsString("Patient name"));
            assertThat(e.getCause(), Matchers.instanceOf(URISyntaxException.class));
        }

        // the failed lookup must neither register anything nor corrupt the registry
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // registry behaviour / isolation
    // -----------------------------------------------------------------------------------------

    @Test
    public void lookupsAreRepeatableAndNeverRegisterAnythingImplicitly() {
        assertFalse(this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertFalse(this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertFalse(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
        assertFalse(this.registry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());
        assertFalse(this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
    }

    @Test
    public void unregisteredResourcesAlwaysYieldAnEmptyResult() throws Exception {
        registerEnumName(VALUE_SET_ADMINISTRATIVE_GENDER, ADMINISTRATIVE_GENDER_ENUM);

        assertTrue(this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertFalse(this.registry.getEnumName(STRUCTURE_DEFINITION_OBSERVATION).isPresent());
        assertFalse(this.registry
                .getEnumName(URI.create("http://hl7.org/fhir/ValueSet/administrative-gender/v1")).isPresent());
    }

    @Test
    public void enumNamesAndClassNamesAreKeptInSeparateRegistries() throws Exception {
        registerEnumName(VALUE_SET_ADMINISTRATIVE_GENDER, ADMINISTRATIVE_GENDER_ENUM);
        registerClassName(STRUCTURE_DEFINITION_PATIENT, PATIENT_CLASS);

        assertEquals(Optional.of(ADMINISTRATIVE_GENDER_ENUM),
                this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER));
        assertEquals(Optional.of(PATIENT_CLASS), this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT));

        assertFalse("A ValueSet URI must not resolve as a StructureDefinition class.",
                this.registry.getClassName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertFalse("A StructureDefinition URI must not resolve as an enum name.",
                this.registry.getEnumName(STRUCTURE_DEFINITION_PATIENT).isPresent());
    }

    @Test
    public void registrationsAreNotSharedBetweenRegistryInstances() throws Exception {
        final GeneratedTypeNameRegistry otherRegistry = new GeneratedTypeNameRegistry();

        registerEnumName(VALUE_SET_ADMINISTRATIVE_GENDER, ADMINISTRATIVE_GENDER_ENUM);
        registerClassName(STRUCTURE_DEFINITION_PATIENT, PATIENT_CLASS);
        registerClassName(STRUCTURE_DEFINITION_OBSERVATION, OBSERVATION_CLASS);

        assertTrue(this.registry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertTrue(this.registry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());

        assertFalse(otherRegistry.getEnumName(VALUE_SET_ADMINISTRATIVE_GENDER).isPresent());
        assertFalse(otherRegistry.getClassName(STRUCTURE_DEFINITION_PATIENT).isPresent());
        assertFalse(otherRegistry.getNestedClassName(STRUCTURE_DEFINITION_PATIENT, "Patient.name").isPresent());
    }

    // -----------------------------------------------------------------------------------------
    // configuration entry point
    // -----------------------------------------------------------------------------------------

    @Test
    public void setConfigurationRequiresAnActualConfigurationInstance() {
        try {
            this.registry.setConfiguration(null);
            fail("Supplying no configuration object must not silently succeed.");
        } catch (final GeneratorException e) {
            fail("A missing configuration object is not reported as a GeneratorException: " + e.getMessage());
        }
    }
}
