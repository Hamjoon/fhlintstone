
/*
 * Tests for {@link GeneratedTypeNameRegistry}.
 */
package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests covering the public API of {@link GeneratedTypeNameRegistry}.
 */
public class GeneratedTypeNameRegistryTest {

    private static final String GLOBAL_NAMESPACE = "de.fhlintstone.fhir.r4";
    private static final String LOCAL_NAMESPACE = "com.example.custom.model";

    private static final URI GENDER_VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI NAME_USE_VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/name-use");
    private static final URI PATIENT_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI ENCOUNTER_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
    private static final URI UNKNOWN_URI = URI.create("http://example.com/does/not/exist");

    private static final String NESTED_ELEMENT_ID = "Patient.name";

    private GeneratedTypeNameRegistry registry;

    @Before
    public void setUp() {
        this.registry = new GeneratedTypeNameRegistry();
    }

    // ------------------------------------------------------------------
    // Lookups on a registry without any configuration
    // ------------------------------------------------------------------

    @Test
    public void testRegistryIsInstantiated() {
        assertNotNull(this.registry);
    }

    @Test
    public void testGetEnumNameReturnsEmptyIfNothingIsConfigured() {
        final Optional<ClassName> result = this.registry.getEnumName(GENDER_VALUE_SET_URI);

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetClassNameReturnsEmptyIfNothingIsConfigured() {
        final Optional<ClassName> result = this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI);

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetNestedClassNameReturnsEmptyIfNothingIsConfigured() {
        final Optional<ClassName> result =
                this.registry.getNestedClassName(PATIENT_STRUCTURE_DEFINITION_URI, NESTED_ELEMENT_ID);

        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetEnumNameReturnsEmptyForVariousUnknownUris() {
        final List<URI> uris = Arrays.asList(
                GENDER_VALUE_SET_URI,
                NAME_USE_VALUE_SET_URI,
                PATIENT_STRUCTURE_DEFINITION_URI,
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name"),
                UNKNOWN_URI);

        for (final URI uri : uris) {
            assertFalse("Unexpected enum name for " + uri, this.registry.getEnumName(uri).isPresent());
        }
    }

    @Test
    public void testGetClassNameReturnsEmptyForFragmentUris() {
        final URI fragmentURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient#Patient.name");

        assertFalse(this.registry.getClassName(fragmentURI).isPresent());
        assertFalse(this.registry.getClassName(UNKNOWN_URI).isPresent());
    }

    @Test
    public void testRepeatedLookupsReturnConsistentResults() {
        final Optional<ClassName> first = this.registry.getEnumName(GENDER_VALUE_SET_URI);
        final Optional<ClassName> second = this.registry.getEnumName(GENDER_VALUE_SET_URI);

        assertEquals(first, second);
        assertEquals(Optional.empty(), first);
    }

    // ------------------------------------------------------------------
    // setConfiguration()
    // ------------------------------------------------------------------

    @Test
    public void testSetConfigurationWithEmptyConfigurationLeavesRegistryEmpty() throws Exception {
        final ProcessConfiguration configuration =
                newProcessConfiguration(Collections.emptyList(), Collections.emptyList(), Optional.empty());

        this.registry.setConfiguration(configuration);

        assertFalse(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
        assertFalse(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
        assertFalse(this.registry
                .getNestedClassName(PATIENT_STRUCTURE_DEFINITION_URI, NESTED_ELEMENT_ID).isPresent());

        Mockito.verify(configuration).getValueSetEnums();
        Mockito.verify(configuration).getStructureDefinitionClasses();
    }

    @Test
    public void testSetConfigurationRegistersEnumNameUsingGlobalDefaultNamespace() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        final Optional<ClassName> result = this.registry.getEnumName(GENDER_VALUE_SET_URI);
        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.equalTo(ClassName.get(GLOBAL_NAMESPACE, "AdministrativeGender")));

        // An enum registration must never be resolvable as a class name
        assertFalse(this.registry.getClassName(GENDER_VALUE_SET_URI).isPresent());
    }

    @Test
    public void testSetConfigurationRegistersMultipleEnumNames() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Arrays.asList(
                        newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty()),
                        newEnum(NAME_USE_VALUE_SET_URI, "NameUse", Optional.empty())),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        assertThat(this.registry.getEnumName(GENDER_VALUE_SET_URI),
                Matchers.equalTo(Optional.of(ClassName.get(GLOBAL_NAMESPACE, "AdministrativeGender"))));
        assertThat(this.registry.getEnumName(NAME_USE_VALUE_SET_URI),
                Matchers.equalTo(Optional.of(ClassName.get(GLOBAL_NAMESPACE, "NameUse"))));
        assertFalse(this.registry.getEnumName(UNKNOWN_URI).isPresent());
    }

    @Test
    public void testSetConfigurationPrefersLocalTargetNamespaceForEnum() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(
                        newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        assertThat(this.registry.getEnumName(GENDER_VALUE_SET_URI),
                Matchers.equalTo(Optional.of(ClassName.get(LOCAL_NAMESPACE, "AdministrativeGender"))));
    }

    @Test
    public void testSetConfigurationRegistersStructureDefinitionClassName() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        final Optional<ClassName> result = this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI);
        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.equalTo(ClassName.get(GLOBAL_NAMESPACE, "Patient")));

        // A class registration must never be resolvable as an enum name
        assertFalse(this.registry.getEnumName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
    }

    @Test
    public void testSetConfigurationPrefersLocalTargetNamespaceForStructureDefinition() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(newStructureDefinition(
                        PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        assertThat(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI),
                Matchers.equalTo(Optional.of(ClassName.get(LOCAL_NAMESPACE, "Patient"))));
    }

    @Test
    public void testSetConfigurationProcessesEnumsAndClassesTogether() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        assertThat(this.registry.getEnumName(GENDER_VALUE_SET_URI),
                Matchers.equalTo(Optional.of(ClassName.get(GLOBAL_NAMESPACE, "AdministrativeGender"))));
        assertThat(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI),
                Matchers.equalTo(Optional.of(ClassName.get(GLOBAL_NAMESPACE, "Patient"))));
        assertFalse(this.registry.getEnumName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
        assertFalse(this.registry.getClassName(GENDER_VALUE_SET_URI).isPresent());
    }

    @Test
    public void testSetConfigurationThrowsIfNamespaceIsMissingForEnum() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(
                        newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.emptyList(),
                Optional.empty());

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when no target namespace is available");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("namespace"));
        }
    }

    @Test
    public void testSetConfigurationThrowsIfNamespaceIsMissingForStructureDefinition() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.empty());

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when no target namespace is available");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("namespace"));
        }
    }

    @Test
    public void testSetConfigurationThrowsIfEnumNameIsMissing() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, null, Optional.of(GLOBAL_NAMESPACE))),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the enum name is missing");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be specified"));
        }

        assertFalse(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
    }

    @Test
    public void testSetConfigurationThrowsIfEnumNameIsEmpty() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "", Optional.of(GLOBAL_NAMESPACE))),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the enum name is empty");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be specified"));
        }
    }

    @Test
    public void testSetConfigurationThrowsIfEnumNameIsNoValidJavaIdentifier() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(
                        newEnum(GENDER_VALUE_SET_URI, "1AdministrativeGender", Optional.of(GLOBAL_NAMESPACE))),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the enum name is not a valid Java type name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("not a valid Java type name"));
        }
    }

    @Test
    public void testSetConfigurationThrowsIfEnumNameIsAJavaKeyword() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "class", Optional.of(GLOBAL_NAMESPACE))),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the enum name is a Java keyword");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("not a valid Java type name"));
        }
    }

    @Test
    public void testSetConfigurationThrowsIfStructureDefinitionClassNameIsMissing() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(newStructureDefinition(
                        PATIENT_STRUCTURE_DEFINITION_URI, null, Optional.of(GLOBAL_NAMESPACE))),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the class name is missing");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("must be specified"));
        }

        assertFalse(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
    }

    @Test
    public void testSetConfigurationThrowsIfStructureDefinitionClassNameIsNoValidJavaIdentifier() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(newStructureDefinition(
                        PATIENT_STRUCTURE_DEFINITION_URI, "Patient Name", Optional.of(GLOBAL_NAMESPACE))),
                Optional.of(GLOBAL_NAMESPACE));

        try {
            this.registry.setConfiguration(configuration);
            fail("Expected a GeneratorException when the class name is not a valid Java type name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("not a valid Java type name"));
        }
    }

    // ------------------------------------------------------------------
    // Clearing behaviour / nesting / isolation
    // ------------------------------------------------------------------

    @Test
    public void testSetConfigurationClearsPreviouslyRegisteredEnumNames() throws Exception {
        final ProcessConfiguration withEnum = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.emptyList(),
                Optional.of(GLOBAL_NAMESPACE));
        final ProcessConfiguration empty =
                newProcessConfiguration(Collections.emptyList(), Collections.emptyList(), Optional.empty());

        this.registry.setConfiguration(withEnum);
        assertTrue(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());

        this.registry.setConfiguration(empty);
        assertFalse(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
        assertEquals(Optional.empty(), this.registry.getEnumName(GENDER_VALUE_SET_URI));
    }

    @Test
    public void testSetConfigurationClearsPreviouslyRegisteredClassNames() throws Exception {
        final ProcessConfiguration withClass = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));
        final ProcessConfiguration empty =
                newProcessConfiguration(Collections.emptyList(), Collections.emptyList(), Optional.empty());

        this.registry.setConfiguration(withClass);
        assertTrue(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());

        this.registry.setConfiguration(empty);
        assertFalse(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
        assertEquals(Optional.empty(), this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void testSetConfigurationReplacesPreviouslyRegisteredEntries() throws Exception {
        final ProcessConfiguration first = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.singletonList(newStructureDefinition(
                        PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));
        final ProcessConfiguration second = newProcessConfiguration(
                Collections.singletonList(
                        newEnum(NAME_USE_VALUE_SET_URI, "NameUse", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(newStructureDefinition(
                        ENCOUNTER_STRUCTURE_DEFINITION_URI, "Encounter", Optional.of(LOCAL_NAMESPACE))),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(first);
        this.registry.setConfiguration(second);

        assertFalse(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
        assertFalse(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
        assertThat(this.registry.getEnumName(NAME_USE_VALUE_SET_URI),
                Matchers.equalTo(Optional.of(ClassName.get(LOCAL_NAMESPACE, "NameUse"))));
        assertThat(this.registry.getClassName(ENCOUNTER_STRUCTURE_DEFINITION_URI),
                Matchers.equalTo(Optional.of(ClassName.get(LOCAL_NAMESPACE, "Encounter"))));
    }

    @Test
    public void testNestedClassNameLookupDoesNotMatchTopLevelClassEntry() throws Exception {
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.emptyList(),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));

        this.registry.setConfiguration(configuration);

        // The nested lookup builds "…/Patient#Patient.name", which is not registered
        assertFalse(this.registry
                .getNestedClassName(PATIENT_STRUCTURE_DEFINITION_URI, NESTED_ELEMENT_ID).isPresent());
        // The plain class entry is still available
        assertTrue(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
    }

    @Test
    public void testNestedClassNameLookupDistinguishesParentUris() {
        assertFalse(this.registry
                .getNestedClassName(PATIENT_STRUCTURE_DEFINITION_URI, NESTED_ELEMENT_ID).isPresent());
        assertFalse(this.registry
                .getNestedClassName(ENCOUNTER_STRUCTURE_DEFINITION_URI, "Encounter.status").isPresent());
        assertFalse(this.registry.getNestedClassName(UNKNOWN_URI, NESTED_ELEMENT_ID).isPresent());
    }

    @Test
    public void testRegistriesAreIndependent() throws Exception {
        final GeneratedTypeNameRegistry otherRegistry = new GeneratedTypeNameRegistry();
        final ProcessConfiguration configuration = newProcessConfiguration(
                Collections.singletonList(newEnum(GENDER_VALUE_SET_URI, "AdministrativeGender", Optional.empty())),
                Collections.singletonList(
                        newStructureDefinition(PATIENT_STRUCTURE_DEFINITION_URI, "Patient", Optional.empty())),
                Optional.of(GLOBAL_NAMESPACE));

        otherRegistry.setConfiguration(configuration);

        assertTrue(otherRegistry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
        assertTrue(otherRegistry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());

        assertFalse(this.registry.getEnumName(GENDER_VALUE_SET_URI).isPresent());
        assertFalse(this.registry.getClassName(PATIENT_STRUCTURE_DEFINITION_URI).isPresent());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private ProcessConfiguration newProcessConfiguration(
            final List<ValueSetEnumConfiguration> valueSetEnums,
            final List<StructureDefinitionClassConfiguration> structureDefinitions,
            final Optional<String> defaultNamespace) {
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.doReturn(valueSetEnums).when(configuration).getValueSetEnums();
        Mockito.doReturn(structureDefinitions).when(configuration).getStructureDefinitionClasses();
        Mockito.doReturn(defaultNamespace).when(configuration).getDefaultNamespace();
        return configuration;
    }

    private ValueSetEnumConfiguration newEnum(
            final URI valueSetURI, final String enumName, final Optional<String> targetNamespace) {
        final ValueSetEnumConfiguration valueSet = Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.doReturn(valueSetURI).when(valueSet).getValueSet();
        Mockito.doReturn(enumName).when(valueSet).getEnumName();
        Mockito.doReturn(targetNamespace).when(valueSet).getTargetNamespace();
        return valueSet;
    }

    private StructureDefinitionClassConfiguration newStructureDefinition(
            final URI structureDefinitionURI, final String className, final Optional<String> targetNamespace) {
        final StructureDefinitionClassConfiguration structureDefinition =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.doReturn(structureDefinitionURI).when(structureDefinition).getStructureDefinition();
        Mockito.doReturn(className).when(structureDefinition).getClassName();
        Mockito.doReturn(targetNamespace).when(structureDefinition).getTargetNamespace();
        Mockito.doReturn(Collections.emptyList()).when(structureDefinition).getNestedClasses();
        return structureDefinition;
    }
}

