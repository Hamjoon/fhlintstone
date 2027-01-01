
/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.process.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ProcessConfiguration}.
 */
public class ProcessConfigurationTest {

    private static final String OUTPUT_PATH = "/tmp/generated/sources";
    private static final String NAMESPACE = "de.fhlintstone.fhir.generated";
    private static final URI STRUCTURE_DEFINITION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI OTHER_STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static StructureDefinitionClassConfiguration mockStructureDefinitionClass(final URI structureDefinitionURI) {
        final StructureDefinitionClassConfiguration configuration =
                Mockito.mock(StructureDefinitionClassConfiguration.class);
        Mockito.when(configuration.getStructureDefinition()).thenReturn(structureDefinitionURI);
        return configuration;
    }

    private static PackageSourceConfiguration mockPackageSource() {
        return Mockito.mock(PackageSourceConfiguration.class);
    }

    private static ValueSetEnumConfiguration mockValueSetEnum() {
        return Mockito.mock(ValueSetEnumConfiguration.class);
    }

    // ------------------------------------------------------------------
    // builder defaults / getters
    // ------------------------------------------------------------------

    @Test
    public void testBuildWithoutAnythingSetsAllDefaults() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNull("fhirVersion must be null if not set", configuration.getFhirVersion());
        assertNull("outputPath must be null if not set", configuration.getOutputPath());
        assertEquals("defaultNamespace must default to Optional.empty()", Optional.empty(), configuration.getDefaultNamespace());
        assertTrue("packageSources must be empty by default", configuration.getPackageSources().isEmpty());
        assertTrue("valueSetEnums must be empty by default", configuration.getValueSetEnums().isEmpty());
        assertTrue("structureDefinitionClasses must be empty by default", configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testGetFhirVersionReturnsConfiguredValue() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
    }

    @Test
    public void testGetFhirVersionReturnsLastConfiguredValue() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.DSTU3)
                .withFhirVersion(FhirVersionEnum.R4)
                .build();

        assertEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
    }

    @Test
    public void testGetOutputPathReturnsConfiguredValue() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withOutputPath(OUTPUT_PATH)
                .build();

        assertEquals(OUTPUT_PATH, configuration.getOutputPath());
    }

    @Test
    public void testGetDefaultNamespaceReturnsConfiguredValue() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();

        assertThat(configuration.getDefaultNamespace(), Matchers.equalTo(Optional.of(NAMESPACE)));
        assertEquals(NAMESPACE, configuration.getDefaultNamespace().get());
    }

    @Test
    public void testGetDefaultNamespaceReturnsEmptyOptionalIfExplicitlyEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withDefaultNamespace(Optional.<String>empty())
                .build();

        assertThat(configuration.getDefaultNamespace(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse(configuration.getDefaultNamespace().isPresent());
    }

    // ------------------------------------------------------------------
    // packageSources (@Singular)
    // ------------------------------------------------------------------

    @Test
    public void testPackageSourcesViaSingularMethod() {
        final PackageSourceConfiguration first = mockPackageSource();
        final PackageSourceConfiguration second = mockPackageSource();

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSource(first)
                .packageSource(second)
                .build();

        assertEquals(2, configuration.getPackageSources().size());
        assertTrue(configuration.getPackageSources().contains(first));
        assertTrue(configuration.getPackageSources().contains(second));
        assertEquals(first, configuration.getPackageSources().get(0));
        assertEquals(second, configuration.getPackageSources().get(1));
    }

    @Test
    public void testPackageSourcesViaCollectionMethod() {
        final PackageSourceConfiguration first = mockPackageSource();
        final PackageSourceConfiguration second = mockPackageSource();

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSources(Arrays.asList(first, second))
                .build();

        assertEquals(2, configuration.getPackageSources().size());
        assertThat(configuration.getPackageSources(), Matchers.contains(first, second));
    }

    @Test
    public void testPackageSourcesWithEmptyCollectionIsEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSources(Collections.<PackageSourceConfiguration>emptyList())
                .build();

        assertTrue(configuration.getPackageSources().isEmpty());
    }

    @Test
    public void testClearPackageSourcesRemovesAllEntries() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSource(mockPackageSource())
                .packageSource(mockPackageSource())
                .clearPackageSources()
                .build();

        assertTrue(configuration.getPackageSources().isEmpty());
    }

    @Test
    public void testClearPackageSourcesWithoutEntriesDoesNotFail() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .clearPackageSources()
                .build();

        assertTrue(configuration.getPackageSources().isEmpty());
    }

    @Test
    public void testPackageSourcesAreImmutable() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSource(mockPackageSource())
                .build();

        final List<PackageSourceConfiguration> packageSources = configuration.getPackageSources();
        try {
            packageSources.add(mockPackageSource());
            fail("Adding an element to the package sources must not be allowed");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, packageSources.size());
    }

    // ------------------------------------------------------------------
    // valueSetEnums (@Singular)
    // ------------------------------------------------------------------

    @Test
    public void testValueSetEnumsViaSingularMethod() {
        final ValueSetEnumConfiguration first = mockValueSetEnum();
        final ValueSetEnumConfiguration second = mockValueSetEnum();

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .valueSetEnum(first)
                .valueSetEnum(second)
                .build();

        assertEquals(2, configuration.getValueSetEnums().size());
        assertThat(configuration.getValueSetEnums(), Matchers.contains(first, second));
    }

    @Test
    public void testValueSetEnumsViaCollectionMethod() {
        final ValueSetEnumConfiguration first = mockValueSetEnum();

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .valueSetEnums(Collections.singletonList(first))
                .build();

        assertEquals(1, configuration.getValueSetEnums().size());
        assertEquals(first, configuration.getValueSetEnums().get(0));
    }

    @Test
    public void testClearValueSetEnumsRemovesAllEntries() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .valueSetEnum(mockValueSetEnum())
                .valueSetEnum(mockValueSetEnum())
                .clearValueSetEnums()
                .build();

        assertTrue(configuration.getValueSetEnums().isEmpty());
    }

    @Test
    public void testValueSetEnumsAreImmutable() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .valueSetEnum(mockValueSetEnum())
                .build();

        try {
            configuration.getValueSetEnums().add(mockValueSetEnum());
            fail("Adding an element to the value set enums must not be allowed");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, configuration.getValueSetEnums().size());
    }

    // ------------------------------------------------------------------
    // structureDefinitionClasses (@Singular)
    // ------------------------------------------------------------------

    @Test
    public void testStructureDefinitionClassesViaSingularMethod() {
        final StructureDefinitionClassConfiguration first = mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);
        final StructureDefinitionClassConfiguration second = mockStructureDefinitionClass(OTHER_STRUCTURE_DEFINITION_URI);

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(first)
                .structureDefinitionClass(second)
                .build();

        assertEquals(2, configuration.getStructureDefinitionClasses().size());
        assertThat(configuration.getStructureDefinitionClasses(), Matchers.contains(first, second));
    }

    @Test
    public void testStructureDefinitionClassesViaCollectionMethod() {
        final StructureDefinitionClassConfiguration first = mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClasses(Collections.singletonList(first))
                .build();

        assertEquals(1, configuration.getStructureDefinitionClasses().size());
        assertEquals(first, configuration.getStructureDefinitionClasses().get(0));
    }

    @Test
    public void testClearStructureDefinitionClassesRemovesAllEntries() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI))
                .clearStructureDefinitionClasses()
                .build();

        assertTrue(configuration.getStructureDefinitionClasses().isEmpty());
    }

    @Test
    public void testStructureDefinitionClassesAreImmutable() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI))
                .build();

        try {
            configuration.getStructureDefinitionClasses().add(mockStructureDefinitionClass(OTHER_STRUCTURE_DEFINITION_URI));
            fail("Adding an element to the structure definition classes must not be allowed");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, configuration.getStructureDefinitionClasses().size());
    }

    @Test
    public void testAllConfigurationTypesCanBeCombined() {
        final PackageSourceConfiguration packageSource = mockPackageSource();
        final ValueSetEnumConfiguration valueSetEnum = mockValueSetEnum();
        final StructureDefinitionClassConfiguration structureDefinitionClass =
                mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);

        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .packageSource(packageSource)
                .valueSetEnum(valueSetEnum)
                .structureDefinitionClass(structureDefinitionClass)
                .build();

        assertEquals(FhirVersionEnum.R4, configuration.getFhirVersion());
        assertEquals(OUTPUT_PATH, configuration.getOutputPath());
        assertEquals(Optional.of(NAMESPACE), configuration.getDefaultNamespace());
        assertEquals(Collections.singletonList(packageSource), configuration.getPackageSources());
        assertEquals(Collections.singletonList(valueSetEnum), configuration.getValueSetEnums());
        assertEquals(Collections.singletonList(structureDefinitionClass), configuration.getStructureDefinitionClasses());
    }

    // ------------------------------------------------------------------
    // getStructureDefinition(URI)
    // ------------------------------------------------------------------

    @Test
    public void testGetStructureDefinitionReturnsEmptyIfNothingIsConfigured() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI);

        assertFalse("No configuration must result in an empty Optional", result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionReturnsEmptyIfNothingIsConfiguredAndUriIsNull() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        final Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(null);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionReturnsMatchingConfiguration() {
        final StructureDefinitionClassConfiguration expected =
                mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(expected)
                .build();

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void testGetStructureDefinitionReturnsEmptyIfUriIsNotConfigured() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI))
                .build();

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(OTHER_STRUCTURE_DEFINITION_URI);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionReturnsEmptyIfUriIsNull() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI))
                .structureDefinitionClass(mockStructureDefinitionClass(OTHER_STRUCTURE_DEFINITION_URI))
                .build();

        final Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(null);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionFindsConfigurationAmongMultipleEntries() {
        final StructureDefinitionClassConfiguration patient =
                mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);
        final StructureDefinitionClassConfiguration observation =
                mockStructureDefinitionClass(OTHER_STRUCTURE_DEFINITION_URI);
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(patient)
                .structureDefinitionClass(observation)
                .build();

        final Optional<StructureDefinitionClassConfiguration> patientResult =
                configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI);
        final Optional<StructureDefinitionClassConfiguration> observationResult =
                configuration.getStructureDefinition(OTHER_STRUCTURE_DEFINITION_URI);

        assertTrue(patientResult.isPresent());
        assertSame(patient, patientResult.get());
        assertTrue(observationResult.isPresent());
        assertSame(observation, observationResult.get());
    }

    @Test
    public void testGetStructureDefinitionIgnoresPackageSourcesAndValueSetEnums() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .packageSource(mockPackageSource())
                .valueSetEnum(mockValueSetEnum())
                .build();

        final Optional<StructureDefinitionClassConfiguration> result =
                configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStructureDefinitionCanBeCalledRepeatedly() {
        final StructureDefinitionClassConfiguration expected =
                mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI);
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .structureDefinitionClass(expected)
                .build();

        assertThat(configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI),
                Matchers.<Optional<StructureDefinitionClassConfiguration>>equalTo(Optional.of(expected)));
        assertThat(configuration.getStructureDefinition(OTHER_STRUCTURE_DEFINITION_URI),
                Matchers.<Optional<StructureDefinitionClassConfiguration>>equalTo(Optional.<StructureDefinitionClassConfiguration>empty()));
        assertThat(configuration.getStructureDefinition(STRUCTURE_DEFINITION_URI),
                Matchers.<Optional<StructureDefinitionClassConfiguration>>equalTo(Optional.of(expected)));
    }

    // ------------------------------------------------------------------
    // equals / hashCode (generated by @EqualsAndHashCode)
    // ------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCodeForIdenticalConfigurations() {
        final ProcessConfiguration one = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();
        final ProcessConfiguration other = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .withDefaultNamespace(Optional.of(NAMESPACE))
                .build();

        assertEquals(one, other);
        assertEquals(one, one);
        assertEquals(one.hashCode(), other.hashCode());
    }

    @Test
    public void testEqualsForDefaultConfigurations() {
        assertEquals(ProcessConfiguration.builder().build(), ProcessConfiguration.builder().build());
    }

    @Test
    public void testNotEqualsForDifferentFhirVersion() {
        final ProcessConfiguration one = ProcessConfiguration.builder().withFhirVersion(FhirVersionEnum.R4).build();
        final ProcessConfiguration other = ProcessConfiguration.builder().withFhirVersion(FhirVersionEnum.DSTU3).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForDifferentOutputPath() {
        final ProcessConfiguration one = ProcessConfiguration.builder().withOutputPath(OUTPUT_PATH).build();
        final ProcessConfiguration other = ProcessConfiguration.builder().withOutputPath("/tmp/other").build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForDifferentDefaultNamespace() {
        final ProcessConfiguration one = ProcessConfiguration.builder()
                .withDefaultNamespace(Optional.of(NAMESPACE)).build();
        final ProcessConfiguration other = ProcessConfiguration.builder()
                .withDefaultNamespace(Optional.of("de.other.namespace")).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForDifferentPackageSources() {
        final ProcessConfiguration one = ProcessConfiguration.builder()
                .packageSource(mockPackageSource()).build();
        final ProcessConfiguration other = ProcessConfiguration.builder()
                .packageSource(mockPackageSource()).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForDifferentValueSetEnums() {
        final ProcessConfiguration one = ProcessConfiguration.builder()
                .valueSetEnum(mockValueSetEnum()).build();
        final ProcessConfiguration other = ProcessConfiguration.builder()
                .valueSetEnum(mockValueSetEnum()).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForDifferentStructureDefinitionClasses() {
        final ProcessConfiguration one = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(STRUCTURE_DEFINITION_URI)).build();
        final ProcessConfiguration other = ProcessConfiguration.builder()
                .structureDefinitionClass(mockStructureDefinitionClass(OTHER_STRUCTURE_DEFINITION_URI)).build();

        assertNotEquals(one, other);
    }

    @Test
    public void testNotEqualsForNullAndOtherTypes() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder().build();

        assertNotEquals(null, configuration);
        assertFalse(configuration.equals("some string"));
        assertFalse(configuration.equals(new Object()));
    }

    @Test
    public void testToStringIsNotEmpty() {
        final ProcessConfiguration configuration = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath(OUTPUT_PATH)
                .build();

        assertNotNull(configuration.toString());
        assertFalse(configuration.toString().isEmpty());
    }

    @Test
    public void testBuilderCreatesIndependentInstances() {
        final ProcessConfiguration.ProcessConfigurationBuilder builder = ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .packageSource(mockPackageSource());

        final ProcessConfiguration first = builder.build();
        final ProcessConfiguration second = builder.build();

        assertEquals(first, second);
        assertEquals(1, first.getPackageSources().size());
        assertEquals(1, second.getPackageSources().size());
    }
}
