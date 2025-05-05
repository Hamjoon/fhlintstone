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
package org.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.net.URI;
import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageFileException;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DependencyGraphIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IPackageRegistry packageRegistry;

    private IDependencyGraphBuilder dependencyGraphBuilder;

    @BeforeAll
    public static void loadPackages() throws PackageFileException {
        // loading the packages takes a really long time, so this is only done once for the entire test class
        contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        resourceUtilities = new ResourceUtilities();
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        registerFile("test-data-pkg0011.tgz");
    }

    private static void registerFile(String fileName) throws PackageFileException {
        packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    @BeforeEach
    void setUp() {
        this.dependencyGraphBuilder = new DependencyGraphBuilder(packageRegistry, accessorProvider, resourceUtilities);
    }

    @Test
    void test_BuildDependencyGraph_ForSimpleExtensions_CheckCount() throws Exception {
        final var resource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0010/test-patient"));
        this.dependencyGraphBuilder.addResource(resource.orElseThrow());
        final var dependencyGraph = this.dependencyGraphBuilder.build();

        assertEquals(32, dependencyGraph.getNodes().size());
        assertEquals(40, dependencyGraph.getDependencies().size());
    }

    @ParameterizedTest
    @CsvSource({
        "http://hl7.org/fhir/StructureDefinition/Patient, org.hl7.fhir.r4.model.Patient, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/Extension, org.hl7.fhir.r4.model.Extension, StructureDefinition",
        "http://fhlintstone.org/test/pkg0010/test-extension-boolean, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0010/test-extension-string, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0010/test-extension-integer, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0010/test-extension-date, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0010/test-patient, -, StructureDefinition"
    })
    void test_BuildDependencyGraph_ForSimpleExtensions_CheckNodes(
            String resourceURI, String frameworkClass, String resourceType) throws Exception {
        final var resource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0010/test-patient"));
        this.dependencyGraphBuilder.addResource(resource.orElseThrow());
        final var dependencyGraph = this.dependencyGraphBuilder.build();

        final ImmutableList<IDependencyNode> dependencyNodes = dependencyGraph.getNodes();
        final var node = dependencyNodes.stream()
                .filter(n -> n.getResourceURI().toString().equals(resourceURI))
                .findAny();
        assertTrue(node.isPresent());
        if (frameworkClass.equals("-")) {
            assertTrue(node.get().getFrameworkType().isEmpty());
        } else {
            assertEquals(frameworkClass, node.get().getFrameworkType().get().toString());
        }
        if (resourceType.equals("-")) {
            assertTrue(node.get().getResourceType().isEmpty());
        } else {
            assertEquals(resourceType, node.get().getResourceType().get().toString());
        }
    }

    @Test
    void test_BuildDependencyGraph_ForComplexExtensions_CheckCount() throws Exception {
        final var resource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0011/test-patient"));
        this.dependencyGraphBuilder.addResource(resource.orElseThrow());
        final var dependencyGraph = this.dependencyGraphBuilder.build();

        assertEquals(52, dependencyGraph.getNodes().size());
        assertEquals(96, dependencyGraph.getDependencies().size());
    }

    @ParameterizedTest
    @CsvSource({
        "http://hl7.org/fhir/StructureDefinition/Patient, org.hl7.fhir.r4.model.Patient, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/Extension, org.hl7.fhir.r4.model.Extension, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/Period, org.hl7.fhir.r4.model.Period, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/CodeableConcept, org.hl7.fhir.r4.model.CodeableConcept, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/Coding, org.hl7.fhir.r4.model.Coding, StructureDefinition",
        "http://hl7.org/fhir/StructureDefinition/Quantity, org.hl7.fhir.r4.model.Quantity, StructureDefinition",
        "http://fhlintstone.org/test/pkg0011/test-extension-single, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0011/test-extension-multiple, -, StructureDefinition",
        "http://fhlintstone.org/test/pkg0011/test-patient, -, StructureDefinition"
    })
    void test_BuildDependencyGraph_ForComplexExtensions_CheckNodes(
            String resourceURI, String frameworkClass, String resourceType) throws Exception {
        final var resource =
                packageRegistry.getUniqueResource(new URI("http://fhlintstone.org/test/pkg0011/test-patient"));
        this.dependencyGraphBuilder.addResource(resource.orElseThrow());
        final var dependencyGraph = this.dependencyGraphBuilder.build();

        final ImmutableList<IDependencyNode> dependencyNodes = dependencyGraph.getNodes();
        final var node = dependencyNodes.stream()
                .filter(n -> n.getResourceURI().toString().equals(resourceURI))
                .findAny();
        assertTrue(node.isPresent());
        if (frameworkClass.equals("-")) {
            assertTrue(node.get().getFrameworkType().isEmpty());
        } else {
            assertEquals(frameworkClass, node.get().getFrameworkType().get().toString());
        }
        if (resourceType.equals("-")) {
            assertTrue(node.get().getResourceType().isEmpty());
        } else {
            assertEquals(resourceType, node.get().getResourceType().get().toString());
        }
    }
}
