package de.fhlintstone.process.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;

/**
 * Tests for {@link ProcessConfiguration}.
 */
public class ProcessConfigurationTest {

    private static final String OUTPUT_PATH = "/tmp/generated-sources";
    private static final String NAMESPACE = "de.fhlintstone.fhir.r4";

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OBSERVATION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    /**
     * A minimally configured instance used by several tests.
     */
    private static ProcessConfiguration minimalConfiguration() {
        return ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();
    }

    @Test
    public void testBuilderCreatesNonNullInstance() {
        ProcessConfiguration configuration = ProcessConfiguration.builder().build();
        assertNotNull(configuration);
    }

    @Test
    public void testDefaultsAreEmpty() {
        ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNull("fhirVersion must default to null", configuration.getFhirVersion());
        assertNull("outputPath must default to null", configuration.getOutputPath());
        assertEquals("defaultNamespace must default to an empty Optional",
                Optional.empty(), configuration.getDefaultNamespace());
        assertTrue("defaultNamespace must not be null", configuration.getDefaultNamespace().isPresent() == false);
    }

    @Test
    public void testCollectionDefaultsAreEmptyAndImmutable() {
        ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNotNull(configuration.getPackageSources());
        assertTrue(configuration.getPackageSources().isEmpty());
        assertEquals(0, configuration.getPackageSources().size());

        assertNotNull(configuration.getValueSetEnums());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertEquals(0, configuration.getValueSetEnums().size());

        assertNotNull(configuration.getStructureDefinitionClasses());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
        assertEquals(0, configuration.getStructureDefinitionClasses().size());
    }

    @Test
    public void testGettersReturnConfiguredScalarValues() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withOutputPath(OUTPUT_PATH)
                .build();

        assertSame(FhirVersionEnum.DSTU3, configuration.getFhirVersion());
        assertEquals(OUTPUT_PATH, configuration.getOutputPath());
    }

    @Test
    public void testGettersSupportDifferentFhirVersions() {
        assertEquals(FhirVersionEnum.STU3,
                ProcessConfiguration.builder().withFhirVersion(FhirVersionEnum.STU3).build().getFhirVersion());
        assertEquals(FhirVersionEnum.R4B,
                ProcessConfiguration.builder().withFhirVersion(FhirVersionEnum.R4B).build().getFhirVersion());
        assertEquals(FhirVersionEnum.R5,
                ProcessConfiguration.builder().withFhirVersion(FhirVersionEnum.R5).build().getFhirVersion());
    }

    @Test
    public void testDefaultNamespaceIsNotSetByDefault() {
        ProcessConfiguration configuration = minimalConfiguration();

        assertFalse(configuration.getDefaultNamespace().isPresent());
        assertEquals(Optional.empty(), configuration.getDefaultNamespace());
    }

    @Test
    public void testDefaultNamespaceCanBeSet() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();

        assertTrue(configuration.getDefaultNamespace().isPresent());
        assertEquals(NAMESPACE, configuration.getDefaultNamespace().get());
    }

    @Test
    public void testDefaultNamespaceCanBeSetExplicitlyToEmpty() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withDefaultNamespace(Optional.<String>empty())
                .build();

        assertEquals(Optional.empty(), configuration.getDefaultNamespace());
        assertFalse(configuration.getDefaultNamespace().isPresent());
    }

    @Test
    public void testSettingScalarValuesDoesNotAffectCollections() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();

        assertTrue(configuration.getPackageSources().isEmpty());
        assertTrue(configuration.getValueSetEnums().isEmpty());
        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testGetStructureDefinitionWithoutAnyConfigurationIsEmpty() {
        ProcessConfiguration configuration = minimalConfiguration();

        Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(PATIENT_URI);

        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testGetStructureDefinitionOnCompletelyEmptyConfigurationIsEmpty() {
        ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertFalse(configuration.getStructureDefinition(OBSERVATION_URI).isPresent());
    }

    @Test
    public void testGetStructureDefinitionWithNullUriOnEmptyConfigurationIsEmpty() {
        ProcessConfiguration configuration = minimalConfiguration();

        Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(null);

        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionWithDifferentUrisIsEmpty() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();

        assertFalse(configuration.getStructureDefinition(URI.create("http://example.org/not-a-structure-definition"))
                .isPresent());
        assertFalse(configuration.getStructureDefinition(new URI("urn:oid:1.2.276.0.723098"))
                .isPresent());
    }

    @Test
    public void testEqualsWithIdenticalContent() {
        ProcessConfiguration first = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();
        ProcessConfiguration second = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualsReflexiveAndTypeSafe() {
        ProcessConfiguration configuration = minimalConfiguration();

        assertEquals(configuration, configuration);
        assertNotEquals(configuration, null);
        assertNotEquals(configuration, new Object());
    }

    @Test
    public void testNotEqualsForDifferentFhirVersion() {
        ProcessConfiguration r4 = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();
        ProcessConfiguration stu3 = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.STU3)
                .withOutputPath(OUTPUT_PATH)
                .build();

        assertNotEquals(r4, stu3);
    }

    @Test
    public void testNotEqualsForDifferentOutputPath() {
        ProcessConfiguration first = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();
        ProcessConfiguration second = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/some/other/path")
                .build();

        assertNotEquals(first, second);
    }

    @Test
    public void testNotEqualsForDifferentDefaultNamespace() {
        ProcessConfiguration first = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();
        ProcessConfiguration second = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of("de.other.namespace"))
                .build();

        assertNotEquals(first, second);
        assertNotEquals(first, ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build());
    }

    @Test
    public void testToStringContainsConfiguredValues() {
        ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();

        String description = configuration.toString();
        assertNotNull(description);
        assertTrue(description.contains(OUTPUT_PATH));
        assertTrue(description.contains("ProcessConfiguration"));
    }

    @Test
    public void testRepeatedBuildsWithSameSettingsProduceEqualInstances() {
        for (int i = 0; i < 3; i++) {
            assertEquals(minimalConfiguration(), minimalConfiguration());
        }
    }
}
