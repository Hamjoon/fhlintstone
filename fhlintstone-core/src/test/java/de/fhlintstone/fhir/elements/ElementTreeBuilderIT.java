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
package de.fhlintstone.fhir.elements;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.AccessorProvider;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.process.ContextProvider;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ElementTreeBuilderIT {

    static IContextProvider contextProvider;
    static IResourceUtilities resourceUtilities;
    static IAccessorProvider accessorProvider;
    static IFrameworkTypeLocator frameworkTypeLocator;
    static IStructureDefinitionIntrospector structureDefinitionIntrospector;
    static IPackageRegistry packageRegistry;

    ElementTreeBuilder treeBuilder;

    @BeforeAll
    static void loadPackages() throws PackageFileException {
        // loading the packages takes a really long time, so this is only done once for the entire test class
        contextProvider = new ContextProvider();
        contextProvider.setFhirVersion(FhirVersionEnum.R4);
        resourceUtilities = new ResourceUtilities();
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        accessorProvider = new AccessorProvider(contextProvider, packageRegistry);
        frameworkTypeLocator = new LocatorSelector(contextProvider);
        structureDefinitionIntrospector =
                new StructureDefinitionIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);
        registerFile("hl7.fhir.r4.core-4.0.1.tgz");
        registerFile("test-data-pkg0008.tgz");
        registerFile("test-data-pkg0009.tgz");
        registerFile("test-data-pkg0010.tgz");
        registerFile("test-data-pkg0011.tgz");
        registerFile("test-data-pkg0013.tgz");
        registerFile("test-data-pkg0020.tgz");
        registerFile("test-data-pkg0026.tgz");
    }

    private static void registerFile(String fileName) throws PackageFileException {
        packageRegistry.register(new File(String.format("target/maven-shared-archive-resources/%s", fileName)));
    }

    @BeforeEach
    void setup() {
        this.treeBuilder =
                new ElementTreeBuilder(accessorProvider, structureDefinitionIntrospector, frameworkTypeLocator);
    }

    @Test
    void test_WithStandardStructure() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var tree = this.treeBuilder.buildElementTree(baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(baseStructure);

        // root node must be Patient
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Patient");
            assertThat(rootNode.getLocalName()).isEqualTo("Patient");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.NO_BASE);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Patient.meta is unchanged and has not been expanded, so has no children
        assertThat(tree.getNode("Patient.meta")).isPresent().hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.NO_BASE);
            assertThat(metaNode.getDifferentialElement()).isEmpty();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });
    }

    @Test
    void test_WithProfile_OfPrimitiveTypeWithExtensions() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Address");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0020/test-address");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node Address is unchanged
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Address");
            assertThat(rootNode.getLocalName()).isEqualTo("Address");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Address.line itself has remained unchanged, but it has been expanded
        // because a sub-element has been changed.
        assertThat(tree.getNode("Address.line")).hasValueSatisfying(lineNode -> {
            assertThat(lineNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(lineNode.getDifferentialElement()).isEmpty();
            assertThat(lineNode.getChildren()).hasSize(3);
            assertThat(lineNode.getSlices()).isEmpty();
        });

        // Address.line.id has been added during the expansion of Address.line and
        // is NOT part of the profile, so it should be registered as unchanged.
        assertThat(tree.getNode("Address.line.id")).hasValueSatisfying(metaSourceNode -> {
            assertThat(metaSourceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(metaSourceNode.getDifferentialElement()).isEmpty();
        });

        // Address.line.extension itself has remained unchanged, but it has been expanded
        // because some slices have been added.
        assertThat(tree.getNode("Address.line.extension")).hasValueSatisfying(extensionNode -> {
            assertThat(extensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(extensionNode.getDifferentialElement()).isEmpty();
            assertThat(extensionNode.getChildren()).isEmpty();
            assertThat(extensionNode.getSlices()).hasSize(2);

            final var streetNameSliceNode = assertThat(extensionNode.getSlices())
                    .filteredOn(s -> s.getSliceName().orElseThrow().contains("streetName"))
                    .singleElement()
                    .actual();
            assertThat(streetNameSliceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(streetNameSliceNode.getDifferentialElement()).isPresent();
            assertThat(streetNameSliceNode.getChildren()).isEmpty();
            assertThat(streetNameSliceNode.getSlices()).isEmpty();

            final var houseNumberSliceNode = assertThat(extensionNode.getSlices())
                    .filteredOn(s -> s.getSliceName().orElseThrow().contains("houseNumber"))
                    .singleElement()
                    .actual();
            assertThat(houseNumberSliceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(houseNumberSliceNode.getDifferentialElement()).isPresent();
            assertThat(houseNumberSliceNode.getChildren()).isEmpty();
            assertThat(houseNumberSliceNode.getSlices()).isEmpty();
        });

        // Address.line.value has been added during the expansion of Address.line and
        // is NOT part of the profile, so it should be registered as unchanged.
        assertThat(tree.getNode("Address.line.value")).hasValueSatisfying(metaSourceNode -> {
            assertThat(metaSourceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(metaSourceNode.getDifferentialElement()).isEmpty();
        });
    }

    @Test
    void test_WithProfile_OfComplexType() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0009/test-patient");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node Patient is unchanged
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Patient");
            assertThat(rootNode.getLocalName()).isEqualTo("Patient");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Patient.meta is changed (cardinality changed from 0..1 to 1..1). It also has been expanded
        // because a sub-element has also been changed.
        assertThat(tree.getNode("Patient.meta")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).hasSize(8);
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // Patient.meta.profile has been added during the expansion of Patient.meta and
        // is part of the profile. At the same time, the cardinality has been changed
        // from 0..* to 1..1, so it has to be be registered as CHANGED.
        assertThat(tree.getNode("Patient.meta.profile")).hasValueSatisfying(metaProfileNode -> {
            assertThat(metaProfileNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(metaProfileNode.getDifferentialElement()).isPresent();
        });

        // Patient.meta.source has been added during the expansion of Patient.meta and
        // is NOT part of the profile, so it should be registered as unchanged.
        assertThat(tree.getNode("Patient.meta.source")).hasValueSatisfying(metaSourceNode -> {
            assertThat(metaSourceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(metaSourceNode.getDifferentialElement()).isEmpty();
        });

        // Patient.identifier is changed (cardinality changed from 0..* to 1..*1). No sub-element has
        // been changed, so the element should not have been expanded.
        assertThat(tree.getNode("Patient.identifier")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // Patient.contact itself has remained unchanged, but it has been expanded
        // because a sub-element has been changed.
        assertThat(tree.getNode("Patient.contact")).hasValueSatisfying(contactNode -> {
            assertThat(contactNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(contactNode.getDifferentialElement()).isEmpty();
            assertThat(contactNode.getChildren()).hasSize(10);
            assertThat(contactNode.getSlices()).isEmpty();
        });

        // Patient.contact.relationship has its cardinality changed from 0..* to 1..*, so
        // it should be registered as changed.
        assertThat(tree.getNode("Patient.contact.relationship")).hasValueSatisfying(contactRelationshipNode -> {
            assertThat(contactRelationshipNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(contactRelationshipNode.getDifferentialElement()).isPresent();
        });

        // Patient.contact.name has been added when expanding Patient.contact, but has to
        // be flagged as unchanged.
        assertThat(tree.getNode("Patient.contact.name")).hasValueSatisfying(contactRelationshipNode -> {
            assertThat(contactRelationshipNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(contactRelationshipNode.getDifferentialElement()).isEmpty();
        });
    }

    @Test
    void test_WithLogicalModel() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Element");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0008/test-model");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node is classified as "ADDED" because the name has changed from Element to test-model
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("test-model");
            assertThat(rootNode.getLocalName()).isEqualTo("test-model");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(rootNode.getDifferentialElement()).isPresent();
        });

        // attribute id is unchanged
        assertThat(tree.getNode("test-model.id")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(metaNode.getDifferentialElement()).isEmpty();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // attribute FieldOne is added with no structure
        assertThat(tree.getNode("test-model.FieldOne")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // attribute FieldTwo is added with no structure
        assertThat(tree.getNode("test-model.FieldTwo")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // attribute FieldThree is added with no structure
        assertThat(tree.getNode("test-model.FieldThree")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // attribute FieldFour is added with no structure
        assertThat(tree.getNode("test-model.FieldFour")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });

        // attribute FieldFive added with two sub-elements
        assertThat(tree.getNode("test-model.FieldFive")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).hasSize(2);
            assertThat(metaNode.getSlices()).isEmpty();

            assertThat(metaNode.getChild("FieldSix")).hasValueSatisfying(childNode -> {
                assertThat(childNode.getId()).isEqualTo("test-model.FieldFive.FieldSix");
                assertThat(childNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                assertThat(childNode.getDifferentialElement()).isPresent();
                assertThat(childNode.getChildren()).isEmpty();
                assertThat(childNode.getSlices()).isEmpty();
                assertThat(childNode.getParent()).containsSame(metaNode);
            });

            assertThat(metaNode.getChild("FieldSeven")).hasValueSatisfying(childNode -> {
                assertThat(childNode.getId()).isEqualTo("test-model.FieldFive.FieldSeven");
                assertThat(childNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                assertThat(childNode.getDifferentialElement()).isPresent();
                assertThat(childNode.getChildren()).isEmpty();
                assertThat(childNode.getSlices()).isEmpty();
                assertThat(childNode.getParent()).containsSame(metaNode);
            });
        });

        // attribute FieldEight is added reference to another type, hence now own structure
        assertThat(tree.getNode("test-model.FieldEight")).hasValueSatisfying(metaNode -> {
            assertThat(metaNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
            assertThat(metaNode.getDifferentialElement()).isPresent();
            assertThat(metaNode.getChildren()).isEmpty();
            assertThat(metaNode.getSlices()).isEmpty();
        });
    }

    @Test
    void test_WithSimpleExtensions() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0010/test-patient");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node Patient is unchanged
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Patient");
            assertThat(rootNode.getLocalName()).isEqualTo("Patient");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Patient.extension is changed (min has changed to 2 due to the mandatory
        // extensions) and has 4 slices (extensions are technically
        // slices of the extension element)
        assertThat(tree.getNode("Patient.extension")).hasValueSatisfying(extensionNode -> {
            assertThat(extensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(extensionNode.getDifferentialElement()).isPresent();
            assertThat(extensionNode.getChildren()).isEmpty();
            assertThat(extensionNode.getSlices()).hasSize(4);

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("stringExt"))
                    .singleElement()
                    .satisfies(stringExtensionNode -> {
                        assertThat(stringExtensionNode.getId()).isEqualTo("Patient.extension:stringExt");
                        assertThat(stringExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(stringExtensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("dateExt"))
                    .singleElement()
                    .satisfies(dateExtensionNode -> {
                        assertThat(dateExtensionNode.getId()).isEqualTo("Patient.extension:dateExt");
                        assertThat(dateExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(dateExtensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("integerExt"))
                    .singleElement()
                    .satisfies(integerExtensionNode -> {
                        assertThat(integerExtensionNode.getId()).isEqualTo("Patient.extension:integerExt");
                        assertThat(integerExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(integerExtensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("booleanExt"))
                    .singleElement()
                    .satisfies(booleanExtensionNode -> {
                        assertThat(booleanExtensionNode.getId()).isEqualTo("Patient.extension:booleanExt");
                        assertThat(booleanExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(booleanExtensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });
        });
    }

    @Test
    void test_WithComplexExtensions() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0011/test-patient");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node Patient is unchanged
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Patient");
            assertThat(rootNode.getLocalName()).isEqualTo("Patient");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Patient.extension is unchanged and has 2 slices (extensions are technically
        // slices of the extension element)
        assertThat(tree.getNode("Patient.extension")).hasValueSatisfying(extensionNode -> {
            assertThat(extensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(extensionNode.getDifferentialElement()).isEmpty();
            assertThat(extensionNode.getChildren()).isEmpty();
            assertThat(extensionNode.getSlices()).hasSize(2);

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("singleExt"))
                    .singleElement()
                    .satisfies(singleExtensionNode -> {
                        assertThat(singleExtensionNode.getId()).isEqualTo("Patient.extension:singleExt");
                        assertThat(singleExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(singleExtensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(extensionNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("multipleExt"))
                    .singleElement()
                    .satisfies(multipleExtensionNode -> {
                        assertThat(multipleExtensionNode.getId()).isEqualTo("Patient.extension:multipleExt");
                        assertThat(multipleExtensionNode.getLocalName()).isEqualTo("extension");
                        assertThat(multipleExtensionNode.getBaseRelationship())
                                .isEqualTo(ElementBaseRelationship.ADDED);
                    });
        });
    }

    @Test
    void test_WithSlicedElement() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Patient");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0013/test-patient");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // root node Patient is unchanged
        assertThat(tree.getRootNode()).satisfies(rootNode -> {
            assertThat(rootNode.getTree()).isSameAs(tree);
            assertThat(rootNode.getId()).isEqualTo("Patient");
            assertThat(rootNode.getLocalName()).isEqualTo("Patient");
            assertThat(rootNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.UNCHANGED);
            assertThat(rootNode.getDifferentialElement()).isEmpty();
        });

        // Patient.name is changed and has 3 slices
        assertThat(tree.getNode("Patient.name")).hasValueSatisfying(nameNode -> {
            assertThat(nameNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(nameNode.getDifferentialElement()).isPresent();
            assertThat(nameNode.getChildren()).isEmpty();
            assertThat(nameNode.getSlices()).hasSize(3);

            assertThat(nameNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("OfficialName"))
                    .singleElement()
                    .satisfies(officialNameNode -> {
                        assertThat(officialNameNode.getId()).isEqualTo("Patient.name:OfficialName");
                        assertThat(officialNameNode.getLocalName()).isEqualTo("name");
                        assertThat(officialNameNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(nameNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("MaidenName"))
                    .singleElement()
                    .satisfies(maidenNameNode -> {
                        assertThat(maidenNameNode.getId()).isEqualTo("Patient.name:MaidenName");
                        assertThat(maidenNameNode.getLocalName()).isEqualTo("name");
                        assertThat(maidenNameNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });

            assertThat(nameNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("Pseudonym"))
                    .singleElement()
                    .satisfies(pseudonymNameNode -> {
                        assertThat(pseudonymNameNode.getId()).isEqualTo("Patient.name:Pseudonym");
                        assertThat(pseudonymNameNode.getLocalName()).isEqualTo("name");
                        assertThat(pseudonymNameNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);
                    });
        });
    }

    @Test
    void test_WithSliceOnAnonymousTypeElementsChanged() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Coverage");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0026/test-coverage");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        // Coverage.costToBeneficiary is changed and has a slice
        assertThat(tree.getNode("Coverage.costToBeneficiary")).hasValueSatisfying(costToBeneficiaryNode -> {
            assertThat(costToBeneficiaryNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
            assertThat(costToBeneficiaryNode.getDifferentialElement()).isPresent();
            assertThat(costToBeneficiaryNode.getSlices()).hasSize(1);

            assertThat(costToBeneficiaryNode.getSlices())
                    .filteredOn(slice -> slice.getSliceName().orElseThrow().equals("testSlice"))
                    .singleElement()
                    .satisfies(testSliceNode -> {
                        assertThat(testSliceNode.getId()).isEqualTo("Coverage.costToBeneficiary:testSlice");
                        assertThat(testSliceNode.getLocalName()).isEqualTo("costToBeneficiary");
                        assertThat(testSliceNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.ADDED);

                        assertThat(testSliceNode.getChildren())
                                .filteredOn(child -> child.getId().equals("Coverage.costToBeneficiary:testSlice.type"))
                                .singleElement()
                                .satisfies(child -> {
                                    assertThat(child.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
                                });
                    });
        });

        // Coverage.costToBeneficiary:testSlice.exception is changed and has a slice
        assertThat(tree.getNode("Coverage.costToBeneficiary:testSlice.exception"))
                .hasValueSatisfying(exceptionNode -> {
                    assertThat(exceptionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
                    assertThat(exceptionNode.getDifferentialElement()).isPresent();
                    assertThat(exceptionNode.getSlices()).hasSize(1);

                    assertThat(exceptionNode.getSlices())
                            .filteredOn(
                                    slice -> slice.getSliceName().orElseThrow().equals("nestedSlice"))
                            .singleElement()
                            .satisfies(nestedSliceNode -> {
                                assertThat(nestedSliceNode.getId())
                                        .isEqualTo("Coverage.costToBeneficiary:testSlice.exception:nestedSlice");
                                assertThat(nestedSliceNode.getLocalName()).isEqualTo("exception");
                                assertThat(nestedSliceNode.getBaseRelationship())
                                        .isEqualTo(ElementBaseRelationship.ADDED);

                                assertThat(nestedSliceNode.getChildren())
                                        .filteredOn(
                                                child -> child.getId()
                                                        .equals(
                                                                "Coverage.costToBeneficiary:testSlice.exception:nestedSlice.period"))
                                        .singleElement()
                                        .satisfies(child -> {
                                            assertThat(child.getBaseRelationship())
                                                    .isEqualTo(ElementBaseRelationship.CHANGED);
                                        });
                            });
                });
    }

    @Test
    void test_WithSliceOnAnonymousTypeExtensionsCorrect() throws AmbiguousResourceURIException, URISyntaxException {
        final var baseStructure = getAccessor("http://hl7.org/fhir/StructureDefinition/Coverage");
        final var derivedStructure = getAccessor("http://fhlintstone.de/test/pkg0026/test-coverage");
        final var tree = this.treeBuilder.buildElementTree(derivedStructure, baseStructure);
        assertThat(tree.getStructureDefinition()).isSameAs(derivedStructure);

        assertThat(tree.getNode("Coverage.costToBeneficiary:testSlice.extension"))
                .hasValueSatisfying(extensionNode -> {
                    assertThat(extensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
                    assertThat(extensionNode.getDifferentialElement()).isPresent();
                    assertThat(extensionNode.getChildren()).isEmpty();
                    assertThat(extensionNode.getSlices()).hasSize(1);

                    assertThat(extensionNode.getSlices())
                            .filteredOn(
                                    slice -> slice.getSliceName().orElseThrow().equals("fooExt"))
                            .singleElement()
                            .satisfies(fooExtensionNode -> {
                                assertThat(fooExtensionNode.getId())
                                        .isEqualTo("Coverage.costToBeneficiary:testSlice.extension:fooExt");
                                assertThat(fooExtensionNode.getLocalName()).isEqualTo("extension");
                                assertThat(fooExtensionNode.getBaseRelationship())
                                        .isEqualTo(ElementBaseRelationship.ADDED);
                            });
                });

        assertThat(tree.getNode("Coverage.costToBeneficiary:testSlice.exception:nestedSlice.extension"))
                .hasValueSatisfying(extensionNode -> {
                    assertThat(extensionNode.getBaseRelationship()).isEqualTo(ElementBaseRelationship.CHANGED);
                    assertThat(extensionNode.getDifferentialElement()).isPresent();
                    assertThat(extensionNode.getChildren()).isEmpty();
                    assertThat(extensionNode.getSlices()).hasSize(1);

                    assertThat(extensionNode.getSlices())
                            .filteredOn(
                                    slice -> slice.getSliceName().orElseThrow().equals("barExt"))
                            .singleElement()
                            .satisfies(fooExtensionNode -> {
                                assertThat(fooExtensionNode.getId())
                                        .isEqualTo(
                                                "Coverage.costToBeneficiary:testSlice.exception:nestedSlice.extension:barExt");
                                assertThat(fooExtensionNode.getLocalName()).isEqualTo("extension");
                                assertThat(fooExtensionNode.getBaseRelationship())
                                        .isEqualTo(ElementBaseRelationship.ADDED);
                            });
                });
    }

    private IStructureDefinitionAccessor getAccessor(String uri)
            throws AmbiguousResourceURIException, URISyntaxException {
        final var resource = packageRegistry.getUniqueResource(new URI(uri));
        return accessorProvider.provideStructureDefinitionAccessor(resource.get());
    }
}
