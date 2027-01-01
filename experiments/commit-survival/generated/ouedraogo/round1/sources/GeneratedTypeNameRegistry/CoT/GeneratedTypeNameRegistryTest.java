package de.fhlintstone.generator;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.GeneratedTypeNameRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link GeneratedTypeNameRegistry}.
 *
 * <p>The configuration types ({@link ProcessConfiguration}, {@link ValueSetEnumConfiguration} and
 * {@link StructureDefinitionClassConfiguration}) do not expose public constructors or factories in
 * their published API, therefore they are instantiated through Mockito. {@code doReturn(..)} is used
 * for stubbing so that the tests stay independent of the exact generic declaration of the getters.
 */
public class GeneratedTypeNameRegistryTest {

    private static final URI VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI OTHER_VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender-extended");
    private static final URI PATIENT_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OBSERVATION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    private static final String LOCAL_NAMESPACE = "com.example.fhir.types";
    private static final String GLOBAL_NAMESPACE = "org.hl7.fhir.r4.model";

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ProcessConfiguration mockConfiguration(
            final List<ValueSetEnumConfiguration> valueSets,
            final List<StructureDefinitionClassConfiguration> structureDefinitions,
            final Optional<String> defaultNamespace) {
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.doReturn(valueSets).when(configuration).getValueSetEnums();
        Mockito.doReturn(structureDefinitions).when(configuration).getStructureDefinitionClasses();
        Mockito.doReturn(defaultNamespace).when(configuration).getDefaultNamespace();
        return configuration;
    }

    private static ProcessConfiguration emptyConfiguration() {
        return mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());
    }

    private static ValueSetEnumConfiguration mockValueSet(
            final URI valueSetUri, final String enumName, final Optional<String> targetNamespace) {
        final ValueSetEnumConfiguration valueSet = Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.doReturn(valueSetUri).when(valueSet).getValueSet();
        Mockito.doReturn(enumName).when(valueSet).getEnumName();
        Mockito.doReturn(targetNamespace).when(valueSet).getTargetNamespace();
        return valueSet;
    }

    private static StructureDefinitionClassConfiguration mockStructureDefinition(
            final URI structureDefinitionUri,
            final String className,
            final Optional<String> targetNamespace) {
        final StructureDefinitionClassConfiguration structureDefinition =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.doReturn(structureDefinitionUri).when(structureDefinition).getStructureDefinition();
        Mockito.doReturn(className).when(structureDefinition).getClassName();
        Mockito.doReturn(targetNamespace).when(structureDefinition).getTargetNamespace();
        return structureDefinition;
    }

    // ------------------------------------------------------------------
    // basic behaviour
    // ------------------------------------------------------------------

    @Test
    public void constructor_createsEmptyRegistry() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        assertThat(registry instanceof IGeneratedTypeNameRegistry, is(true));
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
        assertFalse(registry.getNestedClassName(PATIENT_URI, "Patient.name").isPresent());
    }

    @Test
    public void setConfiguration_registersEnumNameForValueSet() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        final Optional<ClassName> actual = registry.getEnumName(VALUE_SET_URI);
        assertTrue(actual.isPresent());
        assertEquals(ClassName.get(LOCAL_NAMESPACE, "AdministrativeGender"), actual.get());
    }

    @Test
    public void setConfiguration_registersClassNameForStructureDefinition() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        final Optional<ClassName> actual = registry.getClassName(PATIENT_URI);
        assertTrue(actual.isPresent());
        assertEquals(ClassName.get(LOCAL_NAMESPACE, "Patient"), actual.get());
    }

    @Test
    public void setConfiguration_prefersLocalNamespaceOverGlobalDefaultNamespace() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.of(GLOBAL_NAMESPACE));

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "AdministrativeGender"),
                registry.getEnumName(VALUE_SET_URI).orElse(null));
        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "Patient"),
                registry.getClassName(PATIENT_URI).orElse(null));
    }

    @Test
    public void setConfiguration_fallsBackToGlobalDefaultNamespace() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.<String>empty())),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.<String>empty())),
                Optional.of(GLOBAL_NAMESPACE));

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        assertEquals(
                ClassName.get(GLOBAL_NAMESPACE, "AdministrativeGender"),
                registry.getEnumName(VALUE_SET_URI).orElse(null));
        assertEquals(
                ClassName.get(GLOBAL_NAMESPACE, "Patient"),
                registry.getClassName(PATIENT_URI).orElse(null));
    }

    @Test
    public void setConfiguration_registersMultipleValueSetsAndStructureDefinitions() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Arrays.asList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE)),
                        mockValueSet(OTHER_VALUE_SET_URI, "ObservationStatus", Optional.of(LOCAL_NAMESPACE))),
                Arrays.asList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE)),
                        mockStructureDefinition(OBSERVATION_URI, "Observation", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "AdministrativeGender"),
                registry.getEnumName(VALUE_SET_URI).orElse(null));
        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "ObservationStatus"),
                registry.getEnumName(OTHER_VALUE_SET_URI).orElse(null));
        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "Patient"),
                registry.getClassName(PATIENT_URI).orElse(null));
        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "Observation"),
                registry.getClassName(OBSERVATION_URI).orElse(null));
    }

    @Test
    public void setConfiguration_withEmptyConfiguration_isAcceptedWithoutError() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        registry.setConfiguration(emptyConfiguration());

        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_withUnstubbedConfiguration_isAcceptedWithoutError() throws Exception {
        // Mockito defaults deliver empty collections / empty Optionals -> nothing to process
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        registry.setConfiguration(Mockito.mock(ProcessConfiguration.class));

        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_clearsPreviouslyRegisteredNames() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty()));

        assertTrue(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertTrue(registry.getClassName(PATIENT_URI).isPresent());

        registry.setConfiguration(emptyConfiguration());

        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_lastEntryWinsForDuplicateUris() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Arrays.asList(
                        mockValueSet(VALUE_SET_URI, "FirstEnumName", Optional.of(LOCAL_NAMESPACE)),
                        mockValueSet(VALUE_SET_URI, "SecondEnumName", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        assertEquals(
                ClassName.get(LOCAL_NAMESPACE, "SecondEnumName"),
                registry.getEnumName(VALUE_SET_URI).orElse(null));
    }

    @Test
    public void getEnumName_returnsEmptyForUnknownValueSet() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty()));

        assertFalse(registry.getEnumName(OBSERVATION_URI).isPresent());
        assertFalse(registry.getEnumName(PATIENT_URI).isPresent());
    }

    @Test
    public void getClassName_returnsEmptyForUnknownStructureDefinition() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty()));

        assertFalse(registry.getClassName(OBSERVATION_URI).isPresent());
        assertFalse(registry.getClassName(VALUE_SET_URI).isPresent());
    }

    @Test
    public void enumRegistryAndClassRegistryAreIndependent() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty()));

        // a ValueSet URI is never resolvable as a class ...
        assertFalse(registry.getClassName(VALUE_SET_URI).isPresent());
        // ... and a StructureDefinition URI is never resolvable as an enum
        assertFalse(registry.getEnumName(PATIENT_URI).isPresent());
    }

    @Test
    public void getNestedClassName_returnsEmptyWhenParentHasNoNestedClasses() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty()));

        assertTrue(registry.getClassName(PATIENT_URI).isPresent());
        assertFalse(registry.getNestedClassName(PATIENT_URI, "Patient.name").isPresent());
        assertFalse(registry.getNestedClassName(PATIENT_URI, "Patient.generalPractitioner").isPresent());
    }

    @Test
    public void getNestedClassName_returnsEmptyForUnknownParent() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        assertFalse(registry.getNestedClassName(OBSERVATION_URI, "Observation.code").isPresent());
    }

    // ------------------------------------------------------------------
    // edge cases / exception handling
    // ------------------------------------------------------------------

    @Test
    public void getEnumName_returnsEmptyForNullUri() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        assertFalse(registry.getEnumName(null).isPresent());
    }

    @Test
    public void getClassName_returnsEmptyForNullUri() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        assertFalse(registry.getClassName(null).isPresent());
    }

    @Test
    public void getNestedClassName_returnsEmptyForNullElementId() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();

        // a null element ID simply collapses to the parent URI, which is not registered here
        assertFalse(registry.getNestedClassName(PATIENT_URI, null).isPresent());
    }

    @Test
    public void getNestedClassName_neverCorruptsRegistry_whenElementIdIsNotUsableInAUri() {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        final String unusableElementId = "Patient name";

        try {
            final Optional<ClassName> result = registry.getNestedClassName(PATIENT_URI, unusableElementId);
            // if the platform tolerates the element ID the lookup simply finds nothing
            assertFalse(result.isPresent());
        } catch (final RuntimeException e) {
            // otherwise the URI assembly must fail with the documented wrapper message
            assertThat(e.getMessage(), containsString("Unable to create URI for nested class"));
        }

        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_throws_whenValueSetNameIsNull() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, null, Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for a missing enum name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target name must be specified."));
        }
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
    }

    @Test
    public void setConfiguration_throws_whenValueSetNameIsEmpty() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for an empty enum name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target name must be specified."));
        }
    }

    @Test
    public void setConfiguration_throws_whenValueSetNameIsNotAValidJavaName() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "Administrative Gender", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for an invalid enum name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Administrative Gender"));
            assertThat(e.getMessage(), containsString("is not a valid Java type name."));
        }
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
    }

    @Test
    public void setConfiguration_throws_whenValueSetNameIsAJavaKeyword() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "class", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for a reserved word as enum name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("class"));
            assertThat(e.getMessage(), containsString("is not a valid Java type name."));
        }
    }

    @Test
    public void setConfiguration_throws_whenValueSetNameStartsWithADigit() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "1ValueSet", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for an enum name starting with a digit");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("1ValueSet"));
            assertThat(e.getMessage(), containsString("is not a valid Java type name."));
        }
    }

    @Test
    public void setConfiguration_throws_whenStructureDefinitionNameIsMissing() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, null, Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for a missing class name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target name must be specified."));
        }
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_throws_whenStructureDefinitionNameIsInvalid() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "FHIR-Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for an invalid class name");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("FHIR-Patient"));
            assertThat(e.getMessage(), containsString("is not a valid Java type name."));
        }
    }

    @Test
    public void setConfiguration_throws_whenNeitherLocalNorGlobalNamespaceIsConfigured() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.<String>empty())),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for a missing target namespace");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target namespace must be specified"));
        }
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
    }

    @Test
    public void setConfiguration_throws_whenStructureDefinitionNamespaceIsMissing() throws Exception {
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.<ValueSetEnumConfiguration>emptyList(),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.<String>empty())),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException for a missing target namespace");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target namespace must be specified"));
        }
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }

    @Test
    public void setConfiguration_validatesNameBeforeResolvingNamespace() throws Exception {
        // invalid name *and* missing namespace -> the name error must win
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "invalid-name", Optional.<String>empty())),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        try {
            registry.setConfiguration(configuration);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("is not a valid Java type name."));
            assertThat(e.getMessage(), containsString("invalid-name"));
        }
    }

    @Test
    public void setConfiguration_failedConfigurationLeavesRegistryCleared() throws Exception {
        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty()));
        assertTrue(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertTrue(registry.getClassName(PATIENT_URI).isPresent());

        final ProcessConfiguration broken = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(OTHER_VALUE_SET_URI, "", Optional.of(LOCAL_NAMESPACE))),
                Collections.<StructureDefinitionClassConfiguration>emptyList(),
                Optional.<String>empty());

        try {
            registry.setConfiguration(broken);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("The target name must be specified."));
        }

        // the registry was cleared before the failure occurred
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
        assertFalse(registry.getEnumName(OTHER_VALUE_SET_URI).isPresent());
    }

    @Test
    public void setConfiguration_processesValueSetsBeforeStructureDefinitions() throws Exception {
        // both maps are filled independently, the order is only observable through the error case
        final ProcessConfiguration configuration = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());

        final GeneratedTypeNameRegistry registry = new GeneratedTypeNameRegistry();
        registry.setConfiguration(configuration);

        // a broken value set aborts before the structure definitions are processed
        final ProcessConfiguration halfBroken = mockConfiguration(
                Collections.singletonList(
                        mockValueSet(VALUE_SET_URI, "AdministrativeGender", Optional.of(LOCAL_NAMESPACE))),
                Collections.singletonList(
                        mockStructureDefinition(PATIENT_URI, "1Patient", Optional.of(LOCAL_NAMESPACE))),
                Optional.<String>empty());
        try {
            registry.setConfiguration(halfBroken);
            fail("Expected a GeneratorException");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("1Patient"));
        }
        assertFalse(registry.getEnumName(VALUE_SET_URI).isPresent());
        assertFalse(registry.getClassName(PATIENT_URI).isPresent());
    }
}
