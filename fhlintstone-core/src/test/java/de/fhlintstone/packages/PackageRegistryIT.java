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
package de.fhlintstone.packages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import ca.uhn.fhir.context.FhirContext;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("IntegrationTest")
class PackageRegistryIT {

    @Mock
    IContextProvider contextProvider;

    @Mock
    IAccessorProvider accessorProvider;

    IResourceUtilities resourceUtilities;

    FhirContext context;

    MockitoSession mockito;

    private PackageRegistry registry;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.STRICT_STUBS)
                .startMocking();
        this.context = FhirContext.forR4();
        this.resourceUtilities = new ResourceUtilities();
        lenient().when(this.contextProvider.newJsonParser()).thenAnswer(invocation -> {
            return this.context.newJsonParser();
        });
        this.registry = new PackageRegistry(this.contextProvider, this.resourceUtilities);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @ParameterizedTest
    @CsvSource({
        "test-data-pkg0001.tgz, de.fhlintstone.test.pkg0001, 0.1.0, http://fhlintstone.de/test/pkg0001",
        "test-data-pkg0002.tgz, de.fhlintstone.test.pkg0002, 0.1.0, http://fhlintstone.de/test/pkg0002",
        "test-data-pkg0003.tgz, de.fhlintstone.test.pkg0003, 0.1.0, http://fhlintstone.de/test/pkg0003",
        "test-data-pkg0004.tgz, de.fhlintstone.test.pkg0004, 0.1.0, #"
    })
    void test_Register_MustAcceptValidFile(
            String fileName, String packageName, String packageVersion, String canonicalURL) throws Exception {
        final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
        final var fhirPackage = this.registry.register(packageFile);
        assertThat(fhirPackage.getSourceFile()).isEqualTo(packageFile);
        assertThat(fhirPackage.getName()).isEqualTo(packageName);
        assertThat(fhirPackage.getVersion()).isEqualTo(packageVersion);
        final var fhirCanonicalURL = fhirPackage.getCanonicalURL();
        if (canonicalURL.equals("#")) {
            assertThat(fhirCanonicalURL).isEmpty();
        } else {
            assertThat(fhirCanonicalURL.orElseThrow()).hasToString(canonicalURL);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "test-data-pkg0001.tgz, hl7.fhir.r4.core, 4.0.1",
        "test-data-pkg0002.tgz, hl7.fhir.r4.core, 4.0.1",
        "test-data-pkg0002.tgz, de.fhlintstone.test.pkg0001, 0.1.0",
        "test-data-pkg0003.tgz, hl7.fhir.r4.core, 4.0.1",
    })
    void test_Register_MustTransferDependencies(String fileName, String dependency, String version) throws Exception {
        final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
        final var fhirPackage = this.registry.register(packageFile);
        final var dependencies = fhirPackage.getDependencies();
        assertThat(dependencies).containsEntry(dependency, version);
    }

    @ParameterizedTest
    @CsvSource({
        "target/test-classes/not_a_package_file.tgz",
        "target/maven-shared-archive-resources/test-data-pkg0005.tgz",
        "target/maven-shared-archive-resources/test-data-pkg0006.tgz",
    })
    void test_Register_MustFailOnInvalidFile(String fileName) {
        final var invalidPackageFile = new File(fileName);
        assertThat(invalidPackageFile).exists();
        assertThatThrownBy(() -> this.registry.register(invalidPackageFile)).isInstanceOf(PackageFileException.class);
    }

    @Test
    void test_Register_MustFailOnNonexistentFile() {
        final var invalidPackageFile = new File("target/maven-shared-archive-resources/THIS_FILE_DOES_NOT_EXIST");
        assertThat(invalidPackageFile).doesNotExist();
        assertThatThrownBy(() -> this.registry.register(invalidPackageFile)).isInstanceOf(PackageFileException.class);
    }

    @Test
    void test_Register_MustFailOnDirectory() {
        final var invalidPackageFile = new File("target/maven-shared-archive-resources");
        assertThat(invalidPackageFile).isDirectory();
        assertThatThrownBy(() -> this.registry.register(invalidPackageFile)).isInstanceOf(PackageFileException.class);
    }

    @Test
    void test_Clear_MustRemovePackages() throws PackageFileException {
        final var packageFile = new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz");
        final var fhirPackage = this.registry.register(packageFile);
        final var resources = this.registry.getResources(fhirPackage);
        assertThat(resources).hasSize(2);
        this.registry.clear();
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> this.registry.getResources(fhirPackage));
    }

    @Test
    void test_GetResources_ForEntireRegisteredPackage() throws PackageFileException {
        final var fhirPackage =
                this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var resources = this.registry.getResources(fhirPackage);
        assertThat(resources).hasSize(2);
    }

    @Test
    void test_GetResources_ForEntireUnregisteredPackage() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        assertThatThrownBy(() -> this.registry.getResources(mock(IFhirPackage.class)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void test_GetResources_WithTypeFilter_ForRegisteredPackage() throws PackageFileException {
        final var fhirPackage =
                this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystems = this.registry.getResources(FhirResourceType.CODE_SYSTEM, fhirPackage);
        assertThat(codeSystems).hasSize(1);
        final var valueSets = this.registry.getResources(FhirResourceType.VALUE_SET, fhirPackage);
        assertThat(valueSets).hasSize(1);
        final var structureDefinitions = this.registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, fhirPackage);
        assertThat(structureDefinitions).isEmpty();
    }

    @Test
    void test_GetResources_WithTypeFilter_ForUnregisteredPackage() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        assertThatThrownBy(() -> this.registry.getResources(FhirResourceType.CODE_SYSTEM, mock(IFhirPackage.class)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void test_GetResources_ByURI() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystems = this.registry.getResources(new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystems).hasSize(1);
        final var valueSets = this.registry.getResources(new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSets).hasSize(1);
        final var structureDefinitions =
                this.registry.getResources(new URI("http://fhlintstone.de/test/pkg0003/does_not_exist"));
        assertThat(structureDefinitions).isEmpty();
    }

    @Test
    void test_GetResources_ByURI_WithTypeFilter() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        var codeSystems = this.registry.getResources(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystems).hasSize(1);
        codeSystems = this.registry.getResources(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystems).isEmpty();
        var valueSets = this.registry.getResources(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSets).hasSize(1);
        valueSets = this.registry.getResources(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSets).isEmpty();
    }

    @Test
    void test_GetUniqueResource_ByURI() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystem =
                this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystem).isPresent();
        final var valueSet = this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSet).isPresent();
        final var structureDefinition =
                this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0003/does_not_exist"));
        assertThat(structureDefinition).isNotPresent();
    }

    @Test
    void test_GetUniqueResource_ByURI_MultipleVersions() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0027.tgz"));
        final var codeSystemBaseResource =
                this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0027/cs/letters"));
        assertThat(codeSystemBaseResource).isPresent();
        final var codeSystem = (CodeSystem) codeSystemBaseResource.orElseThrow();
        assertThat(codeSystem.getVersion()).isEqualTo("2.0.0");

        final var valueSetBaseResource =
                this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0027/letters"));
        assertThat(valueSetBaseResource).isPresent();
        final var valueSet = (ValueSet) valueSetBaseResource.orElseThrow();
        assertThat(valueSet.getVersion()).isEqualTo("1.0.0");

        final var structureDefinitionBaseResource =
                this.registry.getUniqueResource(new URI("http://fhlintstone.de/test/pkg0027/test-patient"));
        assertThat(structureDefinitionBaseResource).isPresent();
        final var structureDefinition = (StructureDefinition) structureDefinitionBaseResource.orElseThrow();
        assertThat(structureDefinition.getVersion()).isEqualTo("20250201");
    }

    @Test
    void test_GetUniqueResource_ByURI_WithTypeFilter() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        var codeSystem = this.registry.getUniqueResource(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystem).isPresent();
        codeSystem = this.registry.getUniqueResource(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.de/test/pkg0003/cs/letters"));
        assertThat(codeSystem).isNotPresent();
        var valueSet = this.registry.getUniqueResource(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSet).isPresent();
        valueSet = this.registry.getUniqueResource(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.de/test/pkg0003/letters"));
        assertThat(valueSet).isNotPresent();
    }

    @Test
    void test_GetUniqueResource_ByURI_WithTypeFilter_MultipleVersions()
            throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0027.tgz"));
        final var codeSystemBaseResource = this.registry.getUniqueResource(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.de/test/pkg0027/cs/letters"));
        assertThat(codeSystemBaseResource).isPresent();
        final var codeSystem = (CodeSystem) codeSystemBaseResource.orElseThrow();
        assertThat(codeSystem.getVersion()).isEqualTo("2.0.0");

        final var valueSetBaseResource = this.registry.getUniqueResource(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.de/test/pkg0027/letters"));
        assertThat(valueSetBaseResource).isPresent();
        final var valueSet = (ValueSet) valueSetBaseResource.orElseThrow();
        assertThat(valueSet.getVersion()).isEqualTo("1.0.0");

        final var structureDefinitionBaseResource = this.registry.getUniqueResource(
                FhirResourceType.STRUCTURE_DEFINITION, new URI("http://fhlintstone.de/test/pkg0027/test-patient"));
        assertThat(structureDefinitionBaseResource).isPresent();
        final var structureDefinition = (StructureDefinition) structureDefinitionBaseResource.orElseThrow();
        assertThat(structureDefinition.getVersion()).isEqualTo("20250201");
    }

    @Test
    void test_GetUnmetPackageDependencies_CoreOnly() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertThat(unmetDependencies).hasSize(1).contains("hl7.fhir.r4.core#4.0.1");
    }

    @Test
    void test_GetUnmetPackageDependencies_CoreAndCustom() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0002.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertThat(unmetDependencies)
                .hasSize(2)
                .contains("hl7.fhir.r4.core#4.0.1", "de.fhlintstone.test.pkg0001#0.1.0");
    }

    @Test
    void test_GetUnmetPackageDependencies_WithCorePresent() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertThat(unmetDependencies).isEmpty();
    }

    @Test
    void test_GetUnmetPackageDependencies_SelectingLatestPatch() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        // pkg0007 declares a dependency to 4.0.x
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0007.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertThat(unmetDependencies).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
        "http://fhlintstone.de/test/pkg0003/cs/letters, http://fhlintstone.de/test/pkg0003",
        "http://fhlintstone.de/test/pkg0003/letters, http://fhlintstone.de/test/pkg0003",
        "http://hl7.org/fhir/StructureDefinition/Patient, http://hl7.org/fhir",
    })
    void test_GetPackage(String resourceURI, String packageCanonicalURL)
            throws PackageFileException, URISyntaxException, AmbiguousResourceURIException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var pkg = this.registry.getPackageOfResource(new URI(resourceURI));
        assertThat(pkg.orElseThrow().getCanonicalURL().orElseThrow()).hasToString(packageCanonicalURL);
    }
}
