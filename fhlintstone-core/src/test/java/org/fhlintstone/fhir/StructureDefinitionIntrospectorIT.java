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
package org.fhlintstone.fhir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import java.io.File;
import java.net.URI;
import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageFileException;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class StructureDefinitionIntrospectorIT {

    IContextProvider contextProvider;

    IResourceUtilities resourceUtilities;

    IPackageRegistry packageRegistry;

    IAccessorProvider accessorProvider;

    StructureDefinitionIntrospector introspector;

    MockitoSession mockito;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.STRICT_STUBS)
                .startMocking();
        this.contextProvider = new ContextProvider();
        this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
        this.resourceUtilities = new ResourceUtilities();
        this.accessorProvider = new AccessorProvider(this.contextProvider);
        this.packageRegistry = new PackageRegistry(this.contextProvider, this.resourceUtilities);
        this.introspector = new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry);
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @ParameterizedTest
    @CsvSource({
        "test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-patient, NONE",
        "test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-string, SIMPLE",
        "test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-date, SIMPLE",
        "test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-integer, SIMPLE",
        "test-data-pkg0010.tgz, http://fhlintstone.org/test/pkg0010/test-extension-boolean, SIMPLE",
        "test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-patient, NONE",
        "test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-extension-single, COMPLEX",
        "test-data-pkg0011.tgz, http://fhlintstone.org/test/pkg0011/test-extension-multiple, COMPLEX"
    })
    void test_GetExtensionType(String fileName, String resourceURI, String expectedExtensionType)
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile(fileName);
        final var resource =
                this.packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = this.accessorProvider.provideStructureDefinitionAccessor(resource);
        final var type = this.introspector.getExtensionType(accessor);
        assertEquals(ExtensionType.valueOf(expectedExtensionType), type);
    }

    @ParameterizedTest
    @CsvSource({
        "http://hl7.org/fhir/StructureDefinition/Patient, RESOURCE",
        "http://hl7.org/fhir/StructureDefinition/BackboneElement, DATATYPE"
    })
    void test_GetClassAnnotation_ForCoreTypes(String resourceURI, String expectedAnnotation)
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        final var resource =
                this.packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = this.accessorProvider.provideStructureDefinitionAccessor(resource);
        final var annotation = this.introspector.getClassAnnotation(accessor);
        assertTrue(annotation.isPresent());
        assertEquals(ClassAnnotation.valueOf(expectedAnnotation), annotation.get());
    }

    @ParameterizedTest
    @CsvSource({
        "test-data-pkg0016.tgz, http://fhlintstone.org/test/pkg0016/test-patient, RESOURCE",
        "test-data-pkg0016.tgz, http://fhlintstone.org/test/pkg0016/test-sub-patient, RESOURCE",
        "test-data-pkg0016.tgz, http://fhlintstone.org/test/pkg0016/test-extension-simple, DATATYPE",
        "test-data-pkg0016.tgz, http://fhlintstone.org/test/pkg0016/test-extension-complex, DATATYPE"
    })
    void test_GetClassAnnotation_ForCustomTypes(String fileName, String resourceURI, String expectedAnnotation)
            throws PackageFileException, AmbiguousResourceURIException, GeneratorException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile(fileName);
        final var resource =
                this.packageRegistry.getUniqueResource(URI.create(resourceURI)).orElseThrow();
        final var accessor = this.accessorProvider.provideStructureDefinitionAccessor(resource);
        final var annotation = this.introspector.getClassAnnotation(accessor);
        assertTrue(annotation.isPresent());
        assertEquals(ClassAnnotation.valueOf(expectedAnnotation), annotation.get());
    }

    private void registerFile(String fileName) throws PackageFileException {
        this.packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }
}
