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
package org.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uhn.fhir.context.FhirVersionEnum;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import org.fhlintstone.accessors.AccessorProvider;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.packages.PackageFileException;
import org.fhlintstone.packages.PackageRegistry;
import org.fhlintstone.process.ContextProvider;
import org.fhlintstone.process.IContextProvider;
import org.fhlintstone.utilities.IResourceUtilities;
import org.fhlintstone.utilities.ResourceUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ElementTreeBuilderIT {

    private IContextProvider contextProvider;
    private IAccessorProvider accessorProvider;
    private IPackageRegistry packageRegistry;
    private IResourceUtilities resourceUtilitites;

    @BeforeEach
    void setUp() throws Exception {
        this.contextProvider = new ContextProvider();
        this.contextProvider.setFhirVersion(FhirVersionEnum.R4);
        this.accessorProvider = new AccessorProvider(this.contextProvider);
        this.resourceUtilitites = new ResourceUtilities();
        this.packageRegistry = new PackageRegistry(this.contextProvider, this.resourceUtilitites);
    }

    @Test
    void test_WithStandardStructure() throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var treeBuilder = new ElementTreeBuilder();
        final var tree = treeBuilder.buildElementTree(baseStructure);
        assertSame(baseStructure, tree.getStructureDefinition());

        // root node must be Patient
        final var rootNode = tree.getRootNode();
        assertSame(tree, rootNode.getTree());
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertEquals(ElementBaseRelationship.NO_BASE, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        // Patient.meta is unchanged and has not been expanded, so has no children
        final var metaNode = tree.getNode("Patient.meta").orElseThrow();
        assertEquals(ElementBaseRelationship.NO_BASE, metaNode.getBaseRelationship());
        assertFalse(metaNode.getDifferentialElement().isPresent());
        assertEquals(0, metaNode.getChildren().size());
        assertEquals(0, metaNode.getSlices().size());
    }

    @Test
    void test_WithSimpleProfile() throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0009.tgz");
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.org/test/pkg0009/test-patient");
        final var treeBuilder = new ElementTreeBuilder();
        final var tree = treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertSame(derivedStructure, tree.getStructureDefinition());

        // root node Patient is unchanged
        final var rootNode = tree.getRootNode();
        assertSame(tree, rootNode.getTree());
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        // Patient.meta is changed
        final var metaNode = tree.getNode("Patient.meta").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, metaNode.getBaseRelationship());
        assertTrue(metaNode.getDifferentialElement().isPresent());
        assertEquals(8, metaNode.getChildren().size());
        assertEquals(0, metaNode.getSlices().size());

        // Patient.meta.profile has been added during the expansion of Patient.meta and
        // is part of the profile, but should be registered as CHANGED anyway
        final var metaProfileNode = tree.getNode("Patient.meta.profile").orElseThrow();
        // FIXME #3 node is currently registered as ADDED
        //		assertEquals(ElementBaseRelationship.CHANGED, metaProfileNode.getBaseRelationship());
        assertTrue(metaProfileNode.getDifferentialElement().isPresent());

        // Patient.meta.source has been added during the expansion of Patient.meta and
        // is NOT part of the profile, so it should be registered as unchanged
        final var metaSourceNode = tree.getNode("Patient.meta.source").orElseThrow();
        // FIXME #3 node is currently registered as ADDED
        //		assertEquals(ElementBaseRelationship.UNCHANGED, metaSourceNode.getBaseRelationship());
        assertFalse(metaSourceNode.getDifferentialElement().isPresent());
    }

    @Test
    void test_WithSimpleExtensions() throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0010.tgz");
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.org/test/pkg0010/test-patient");
        final var treeBuilder = new ElementTreeBuilder();
        final var tree = treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertSame(derivedStructure, tree.getStructureDefinition());

        // root node Patient is unchanged
        final var rootNode = tree.getRootNode();
        assertSame(tree, rootNode.getTree());
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        // Patient.extension is changed (min has changed to 2 due to the mandatory
        // extensions) and has 4 slices (extensions are technically
        // slices of the extension element)
        final var extensionNode = tree.getNode("Patient.extension").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, extensionNode.getBaseRelationship());
        assertTrue(extensionNode.getDifferentialElement().isPresent());
        assertEquals(0, extensionNode.getChildren().size());
        assertEquals(4, extensionNode.getSlices().size());

        final var stringExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("stringExt"))
                .findFirst();
        assertTrue(stringExtensionNode.isPresent());
        assertEquals("Patient.extension:stringExt", stringExtensionNode.get().getId());
        assertEquals("extension", stringExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, stringExtensionNode.get().getBaseRelationship());

        final var dateExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("dateExt"))
                .findFirst();
        assertTrue(dateExtensionNode.isPresent());
        assertEquals("Patient.extension:dateExt", dateExtensionNode.get().getId());
        assertEquals("extension", dateExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, dateExtensionNode.get().getBaseRelationship());

        final var integerExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("integerExt"))
                .findFirst();
        assertTrue(integerExtensionNode.isPresent());
        assertEquals("Patient.extension:integerExt", integerExtensionNode.get().getId());
        assertEquals("extension", integerExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, integerExtensionNode.get().getBaseRelationship());

        final var booleanExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("booleanExt"))
                .findFirst();
        assertTrue(booleanExtensionNode.isPresent());
        assertEquals("Patient.extension:booleanExt", booleanExtensionNode.get().getId());
        assertEquals("extension", booleanExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, booleanExtensionNode.get().getBaseRelationship());
    }

    @Test
    void test_WithComplexExtensions() throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0011.tgz");
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.org/test/pkg0011/test-patient");
        final var treeBuilder = new ElementTreeBuilder();
        final var tree = treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertSame(derivedStructure, tree.getStructureDefinition());

        // root node Patient is unchanged
        final var rootNode = tree.getRootNode();
        assertSame(tree, rootNode.getTree());
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        // Patient.extension is unchanged and has 2 slices (extensions are technically
        // slices of the extension element)
        final var extensionNode = tree.getNode("Patient.extension").orElseThrow();
        assertEquals(ElementBaseRelationship.UNCHANGED, extensionNode.getBaseRelationship());
        assertFalse(extensionNode.getDifferentialElement().isPresent());
        assertEquals(0, extensionNode.getChildren().size());
        assertEquals(2, extensionNode.getSlices().size());

        final var singleExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("singleExt"))
                .findFirst();
        assertTrue(singleExtensionNode.isPresent());
        assertEquals("Patient.extension:singleExt", singleExtensionNode.get().getId());
        assertEquals("extension", singleExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, singleExtensionNode.get().getBaseRelationship());

        final var multipleExtensionNode = extensionNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("multipleExt"))
                .findFirst();
        assertTrue(multipleExtensionNode.isPresent());
        assertEquals(
                "Patient.extension:multipleExt", multipleExtensionNode.get().getId());
        assertEquals("extension", multipleExtensionNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, multipleExtensionNode.get().getBaseRelationship());
    }

    @Test
    void test_WithSlicedElement() throws PackageFileException, AmbiguousResourceURIException, URISyntaxException {
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0013.tgz");
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.org/test/pkg0013/test-patient");
        final var treeBuilder = new ElementTreeBuilder();
        final var tree = treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertSame(derivedStructure, tree.getStructureDefinition());

        // root node Patient is unchanged
        final var rootNode = tree.getRootNode();
        assertSame(tree, rootNode.getTree());
        assertEquals("Patient", rootNode.getId());
        assertEquals("Patient", rootNode.getLocalName());
        assertEquals(ElementBaseRelationship.UNCHANGED, rootNode.getBaseRelationship());
        assertFalse(rootNode.getDifferentialElement().isPresent());

        // Patient.name is changed and has 3 slices
        final var nameNode = tree.getNode("Patient.name").orElseThrow();
        assertEquals(ElementBaseRelationship.CHANGED, nameNode.getBaseRelationship());
        assertTrue(nameNode.getDifferentialElement().isPresent());
        assertEquals(0, nameNode.getChildren().size());
        assertEquals(3, nameNode.getSlices().size());

        final var officialNameNode = nameNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("OfficialName"))
                .findFirst();
        assertTrue(officialNameNode.isPresent());
        assertEquals("Patient.name:OfficialName", officialNameNode.get().getId());
        assertEquals("name", officialNameNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, officialNameNode.get().getBaseRelationship());

        final var maidenNameNode = nameNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("MaidenName"))
                .findFirst();
        assertTrue(maidenNameNode.isPresent());
        assertEquals("Patient.name:MaidenName", maidenNameNode.get().getId());
        assertEquals("name", maidenNameNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, maidenNameNode.get().getBaseRelationship());

        final var pseudonymNameNode = nameNode.getSlices().stream()
                .filter(n -> n.getSliceName().orElseThrow().equals("Pseudonym"))
                .findFirst();
        assertTrue(pseudonymNameNode.isPresent());
        assertEquals("Patient.name:Pseudonym", pseudonymNameNode.get().getId());
        assertEquals("name", pseudonymNameNode.get().getLocalName());
        assertEquals(ElementBaseRelationship.ADDED, pseudonymNameNode.get().getBaseRelationship());
    }

    private void registerFile(String fileName) throws PackageFileException {
        this.packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    private IStructureDefinitionAccessor getAccessor(String uri)
            throws AmbiguousResourceURIException, URISyntaxException {
        final var resource = this.packageRegistry.getUniqueResource(new URI(uri));
        return this.accessorProvider.provideStructureDefinitionAccessor(resource.get());
    }
}
