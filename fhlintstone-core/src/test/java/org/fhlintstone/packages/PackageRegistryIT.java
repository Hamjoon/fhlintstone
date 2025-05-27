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
package org.fhlintstone.packages;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import ca.uhn.fhir.context.FhirContext;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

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
        "test-data-pkg0001.tgz, org.fhlintstone.test.pkg0001, 0.1.0, http://fhlintstone.org/test/pkg0001",
        "test-data-pkg0002.tgz, org.fhlintstone.test.pkg0002, 0.1.0, http://fhlintstone.org/test/pkg0002",
        "test-data-pkg0003.tgz, org.fhlintstone.test.pkg0003, 0.1.0, http://fhlintstone.org/test/pkg0003",
        "test-data-pkg0004.tgz, org.fhlintstone.test.pkg0004, 0.1.0, #"
    })
    void test_Register_MustAcceptValidFile(
            String fileName, String packageName, String packageVersion, String canonicalURL) throws Exception {
        final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
        final var fhirPackage = this.registry.register(packageFile);
        assertEquals(packageFile, fhirPackage.getSourceFile());
        assertEquals(packageName, fhirPackage.getName());
        assertEquals(packageVersion, fhirPackage.getVersion());
        final var fhirCanonicalURL = fhirPackage.getCanonicalURL();
        if (canonicalURL.equals("#")) {
            assertTrue(fhirCanonicalURL.isEmpty());
        } else {
            assertEquals(canonicalURL, fhirCanonicalURL.orElseThrow().toString());
        }
    }

    @ParameterizedTest
    @CsvSource({
        "test-data-pkg0001.tgz, hl7.fhir.r4.core, 4.0.1",
        "test-data-pkg0002.tgz, hl7.fhir.r4.core, 4.0.1",
        "test-data-pkg0002.tgz, org.fhlintstone.test.pkg0001, 0.1.0",
        "test-data-pkg0003.tgz, hl7.fhir.r4.core, 4.0.1",
    })
    void test_Register_MustTransferDependencies(String fileName, String dependency, String version) throws Exception {
        final var packageFile = new File(String.format("target/maven-shared-archive-resources/%s", fileName));
        final var fhirPackage = this.registry.register(packageFile);
        final var dependencies = fhirPackage.getDependencies();
        assertTrue(dependencies.containsKey(dependency));
        assertEquals(version, dependencies.get(dependency));
    }

    @ParameterizedTest
    @CsvSource({
        "target/test-classes/not_a_package_file.tgz",
        "target/maven-shared-archive-resources/test-data-pkg0005.tgz",
        "target/maven-shared-archive-resources/test-data-pkg0006.tgz",
    })
    void test_Register_MustFailOnInvalidFile(String fileName) {
        final var invalidPackageFile = new File(fileName);
        assertTrue(invalidPackageFile.exists());
        assertThrows(PackageFileException.class, () -> {
            this.registry.register(invalidPackageFile);
        });
    }

    @Test
    void test_Register_MustFailOnNonexistentFile() {
        final var invalidPackageFile = new File("target/maven-shared-archive-resources/THIS_FILE_DOES_NOT_EXIST");
        assertFalse(invalidPackageFile.exists());
        assertThrows(PackageFileException.class, () -> {
            this.registry.register(invalidPackageFile);
        });
    }

    @Test
    void test_Register_MustFailOnDirectory() {
        final var invalidPackageFile = new File("target/maven-shared-archive-resources");
        assertTrue(invalidPackageFile.isDirectory());
        assertThrows(PackageFileException.class, () -> {
            this.registry.register(invalidPackageFile);
        });
    }

    @Test
    void test_Clear_MustRemovePackages() throws PackageFileException {
        final var packageFile = new File(String.format("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var fhirPackage = this.registry.register(packageFile);
        final var resources = this.registry.getResources(fhirPackage);
        assertEquals(2, resources.size());
        this.registry.clear();
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> this.registry.getResources(fhirPackage));
    }

    @Test
    void test_GetResources_ForEntireRegisteredPackage() throws PackageFileException {
        final var fhirPackage =
                this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var resources = this.registry.getResources(fhirPackage);
        assertEquals(2, resources.size());
    }

    @Test
    void test_GetResources_ForEntireUnregisteredPackage() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        assertThrows(IllegalArgumentException.class, () -> {
            this.registry.getResources(mock(IFhirPackage.class));
        });
    }

    @Test
    void test_GetResources_WithTypeFilter_ForRegisteredPackage() throws PackageFileException {
        final var fhirPackage =
                this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystems = this.registry.getResources(FhirResourceType.CODE_SYSTEM, fhirPackage);
        assertEquals(1, codeSystems.size());
        final var valueSets = this.registry.getResources(FhirResourceType.VALUE_SET, fhirPackage);
        assertEquals(1, valueSets.size());
        final var structureDefinitions = this.registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, fhirPackage);
        assertEquals(0, structureDefinitions.size());
    }

    @Test
    void test_GetResources_WithTypeFilter_ForUnregisteredPackage() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        assertThrows(IllegalArgumentException.class, () -> {
            this.registry.getResources(FhirResourceType.CODE_SYSTEM, mock(IFhirPackage.class));
        });
    }

    @Test
    void test_GetResources_ByURI() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystems = this.registry.getResources(new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertEquals(1, codeSystems.size());
        final var valueSets = this.registry.getResources(new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertEquals(1, valueSets.size());
        final var structureDefinitions =
                this.registry.getResources(new URI("http://fhlintstone.org/test/pkg0003/does_not_exist"));
        assertEquals(0, structureDefinitions.size());
    }

    @Test
    void test_GetResources_ByURI_WithTypeFilter() throws PackageFileException, URISyntaxException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        var codeSystems = this.registry.getResources(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertEquals(1, codeSystems.size());
        codeSystems = this.registry.getResources(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertEquals(0, codeSystems.size());
        var valueSets = this.registry.getResources(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertEquals(1, valueSets.size());
        valueSets = this.registry.getResources(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertEquals(0, valueSets.size());
    }

    @Test
    void test_GetUniqueResource_ByURI() throws PackageFileException, URISyntaxException, AmbiguousResourceURIException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var codeSystems =
                this.registry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertTrue(codeSystems.isPresent());
        final var valueSets = this.registry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertTrue(valueSets.isPresent());
        final var structureDefinitions =
                this.registry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0003/does_not_exist"));
        assertFalse(structureDefinitions.isPresent());
        // TODO #11 add tests for non-unique resources
    }

    @Test
    void test_GetUniqueResource_ByURI_WithTypeFilter()
            throws PackageFileException, URISyntaxException, AmbiguousResourceURIException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        var codeSystems = this.registry.getUniqueResource(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertTrue(codeSystems.isPresent());
        codeSystems = this.registry.getUniqueResource(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.org/test/pkg0003/cs/letters"));
        assertFalse(codeSystems.isPresent());
        var valueSets = this.registry.getUniqueResource(
                FhirResourceType.VALUE_SET, new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertTrue(valueSets.isPresent());
        valueSets = this.registry.getUniqueResource(
                FhirResourceType.CODE_SYSTEM, new URI("http://fhlintstone.org/test/pkg0003/letters"));
        assertFalse(valueSets.isPresent());
        // TODO #11 add tests for non-unique resources
    }

    @Test
    void test_GetUnmetPackageDependencies_CoreOnly() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertEquals(1, unmetDependencies.size());
        assertTrue(unmetDependencies.contains("hl7.fhir.r4.core#4.0.1"));
    }

    @Test
    void test_GetUnmetPackageDependencies_CoreAndCustom() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0002.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertEquals(2, unmetDependencies.size());
        assertTrue(unmetDependencies.contains("hl7.fhir.r4.core#4.0.1"));
        assertTrue(unmetDependencies.contains("org.fhlintstone.test.pkg0001#0.1.0"));
    }

    @Test
    void test_GetUnmetPackageDependencies_WithCorePresent() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0001.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertTrue(unmetDependencies.isEmpty());
    }

    @Test
    void test_GetUnmetPackageDependencies_SelectingLatestPatch() throws PackageFileException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        /// pkg0007 declares a dependency to 4.0.x
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0007.tgz"));
        final var unmetDependencies = this.registry.getUnmetPackageDependencies();
        assertTrue(unmetDependencies.isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
        "http://fhlintstone.org/test/pkg0003/cs/letters, http://fhlintstone.org/test/pkg0003",
        "http://fhlintstone.org/test/pkg0003/letters, http://fhlintstone.org/test/pkg0003",
        "http://hl7.org/fhir/StructureDefinition/Patient, http://hl7.org/fhir",
    })
    void test_GetPackage(String resourceURI, String packageCanonicalURL)
            throws PackageFileException, URISyntaxException, AmbiguousResourceURIException {
        this.registry.register(new File("target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"));
        this.registry.register(new File("target/maven-shared-archive-resources/test-data-pkg0003.tgz"));
        final var pkg = this.registry.getPackageOfResource(new URI(resourceURI));
        assertEquals(
                packageCanonicalURL,
                pkg.orElseThrow().getCanonicalURL().orElseThrow().toString());
    }
}
