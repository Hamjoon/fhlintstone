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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.implementations.TypeSpecification;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("IntegrationTest")
class StructureDefinitionIntrospectorIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IFrameworkTypeLocator frameworkTypeLocator;
    static IPackageRegistry packageRegistry;

    StructureDefinitionIntrospector introspector;

    MockitoSession mockito;

    @BeforeAll
    static void loadPackages() throws PackageFileException {
        // loading the packages takes a really long time, so this is only done once for the entire test class
        contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        resourceUtilities = new ResourceUtilities();
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
        frameworkTypeLocator = new LocatorSelector(contextProvider);
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        registerFile("test-data-pkg0011.tgz");
        registerFile("test-data-pkg0016.tgz");
    }

    private static void registerFile(String fileName) throws PackageFileException {
        packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.STRICT_STUBS)
                .startMocking();
        this.introspector =
                new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @ParameterizedTest
    @CsvSource({
        "http://fhlintstone.de/test/pkg0010/test-patient, NONE",
        "http://fhlintstone.de/test/pkg0010/test-extension-string, SIMPLE",
        "http://fhlintstone.de/test/pkg0010/test-extension-date, SIMPLE",
        "http://fhlintstone.de/test/pkg0010/test-extension-integer, SIMPLE",
        "http://fhlintstone.de/test/pkg0010/test-extension-boolean, SIMPLE",
        "http://fhlintstone.de/test/pkg0011/test-patient, NONE",
        "http://fhlintstone.de/test/pkg0011/test-extension-single, COMPLEX",
        "http://fhlintstone.de/test/pkg0011/test-extension-multiple, COMPLEX"
    })
    void test_GetExtensionType(String resourceURI, String expectedExtensionType) throws FhirException {
        final var resource =
                packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = accessorProvider.provideStructureDefinitionAccessor(resource);
        final var type = this.introspector.getExtensionType(accessor);
        assertThat(type).isEqualTo(ExtensionType.valueOf(expectedExtensionType));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://hl7.org/fhir/StructureDefinition/Patient, RESOURCE",
                "http://hl7.org/fhir/StructureDefinition/BackboneElement, BLOCK",
                "http://hl7.org/fhir/StructureDefinition/Reference, DATATYPE",
                "http://fhlintstone.de/test/pkg0016/test-patient, RESOURCE",
                "http://fhlintstone.de/test/pkg0016/test-sub-patient, RESOURCE",
                "http://fhlintstone.de/test/pkg0016/test-extension-simple, (none)",
                "http://fhlintstone.de/test/pkg0016/test-extension-complex, BLOCK"
            },
            nullValues = {"(none)"})
    void test_GetClassAnnotation(String resourceURI, String expectedAnnotation) throws FhirException {
        final var resource =
                packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = accessorProvider.provideStructureDefinitionAccessor(resource);
        final var annotation = this.introspector.getClassAnnotation(accessor);
        if (expectedAnnotation != null) {
            assertThat(annotation).contains(ClassAnnotation.valueOf(expectedAnnotation));
        } else {
            assertThat(annotation).isEmpty();
        }
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://hl7.org/fhir/StructureDefinition/Patient,           org.hl7.fhir.r4.model.Patient",
                "http://hl7.org/fhir/StructureDefinition/BackboneElement,   org.hl7.fhir.r4.model.BackboneElement",
                "http://hl7.org/fhir/StructureDefinition/Reference,         org.hl7.fhir.r4.model.Reference",
                "http://fhlintstone.de/test/pkg0016/test-patient,           org.hl7.fhir.r4.model.Patient",
                "http://fhlintstone.de/test/pkg0016/test-sub-patient,       org.hl7.fhir.r4.model.Patient",
                "http://fhlintstone.de/test/pkg0016/test-extension-simple,  org.hl7.fhir.r4.model.Extension",
                "http://fhlintstone.de/test/pkg0016/test-extension-complex, org.hl7.fhir.r4.model.Extension"
            },
            nullValues = {"(none)"})
    void test_GetFrameworkSuperclass(String resourceURI, String expectedName) throws FhirException {
        final var resource =
                packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = accessorProvider.provideStructureDefinitionAccessor(resource);
        final var superclass = this.introspector.getFrameworkSuperclass(accessor);
        if (expectedName != null) {
            assertThat(superclass).hasValueSatisfying(name -> {
                assertThat(name).hasToString(expectedName);
            });
        } else {
            assertThat(superclass).isEmpty();
        }
    }

    @Test
    void test_GetFrameworkSuperclasses_forFrameworkClass() throws FhirException {
        // GIVEN a type specification that points directly to a framework class
        final var typeSpecification = TypeSpecification.builder()
                .withType("Patient", URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))
                .build();

        // WHEN the superclasses are determined
        final var superclasses = this.introspector.getFrameworkSuperclasses(ImmutableList.of(typeSpecification));

        // THEN a single mapped type pointing to the framework class must be returned
        assertThat(superclasses).singleElement().satisfies(superclass -> {
            assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Patient");
        });
    }

    @Test
    void test_GetFrameworkSuperclasses_forGeneratedClass_usingTypeCode() throws FhirException {
        // GIVEN a type specification that points directly to a framework class
        final var typeSpecification = TypeSpecification.builder()
                .withType("TestPatient", URI.create("http://fhlintstone.de/test/pkg0016/test-patient"))
                .build();

        // WHEN the superclasses are determined
        final var superclasses = this.introspector.getFrameworkSuperclasses(ImmutableList.of(typeSpecification));

        // THEN a single mapped type pointing to the framework class must be returned
        assertThat(superclasses).singleElement().satisfies(superclass -> {
            assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Patient");
        });
    }

    @Test
    void test_GetFrameworkSuperclasses_forGeneratedClass_usingProfile() throws FhirException {
        // GIVEN a type specification that points directly to a framework class
        final var typeSpecification = TypeSpecification.builder()
                .withType("Patient", URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))
                .withProfile("TestPatient", URI.create("http://fhlintstone.de/test/pkg0016/test-patient"))
                .build();

        // WHEN the superclasses are determined
        final var superclasses = this.introspector.getFrameworkSuperclasses(ImmutableList.of(typeSpecification));

        // THEN a single mapped type pointing to the framework class must be returned
        assertThat(superclasses).singleElement().satisfies(superclass -> {
            assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Patient");
        });
    }

    @Test
    void test_GetFrameworkSuperclasses_forGeneratedClass_usingMultipleProfiles() throws FhirException {
        // GIVEN a type specification that points directly to a framework class
        final var typeSpecification = TypeSpecification.builder()
                .withType("Patient", URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))
                .withProfile("TestPatient", URI.create("http://fhlintstone.de/test/pkg0016/test-patient"))
                .withProfile("TestSubPatient", URI.create("http://fhlintstone.de/test/pkg0016/test-sub-patient"))
                .build();

        // WHEN the superclasses are determined
        final var superclasses = this.introspector.getFrameworkSuperclasses(ImmutableList.of(typeSpecification));

        // THEN a single mapped type pointing to the framework class must be returned
        assertThat(superclasses).singleElement().satisfies(superclass -> {
            assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Patient");
        });
    }

    @Test
    void test_GetFrameworkSuperclasses_forMultipleGeneratedClasses() throws FhirException {
        // GIVEN a type specification that points directly to a framework class
        final var typeSpecification1 = TypeSpecification.builder()
                .withType("Patient", URI.create("http://hl7.org/fhir/StructureDefinition/Patient"))
                .withProfile("TestPatient", URI.create("http://fhlintstone.de/test/pkg0016/test-patient"))
                .build();
        final var typeSpecification2 = TypeSpecification.builder()
                .withType("Extension", URI.create("http://hl7.org/fhir/StructureDefinition/Extension"))
                .withProfile(
                        "TestExtensionSimple", URI.create("http://fhlintstone.de/test/pkg0016/test-extension-simple"))
                .build();

        // WHEN the superclasses are determined
        final var superclasses =
                this.introspector.getFrameworkSuperclasses(ImmutableList.of(typeSpecification1, typeSpecification2));

        // THEN a single mapped type pointing to the framework class must be returned
        assertThat(superclasses)
                .hasSize(2)
                .anySatisfy(superclass -> {
                    assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Patient");
                })
                .anySatisfy(superclass -> {
                    assertThat(superclass.getType()).hasToString("org.hl7.fhir.r4.model.Extension");
                });
    }
}
