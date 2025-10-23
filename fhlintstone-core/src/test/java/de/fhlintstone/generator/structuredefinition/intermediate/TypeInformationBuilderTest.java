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
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.FhirException;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class TypeInformationBuilderTest {

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    ProcessConfiguration configuration;

    @Mock
    IStructureDefinitionIntrospector structureDefinitionIntrospector;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    ITypeInformationStore typeInformationStore;

    @Mock
    IElementTreeBuilder elementTreeBuilder;

    MockitoSession mockito;

    TypeInformationBuilder builder;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.builder = new TypeInformationBuilder(
                this.packageRegistry,
                this.accessorProvider,
                this.frameworkTypeLocator,
                this.structureDefinitionIntrospector,
                this.typeInformationStore,
                this.elementTreeBuilder);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_BuildTypeInformation_MustResolveMissingResource() throws GeneratorException, FhirException {
        // GIVEN a resource with a known canonical URI
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri);

        // GIVEN a dependency node that uses the canonical, but does NOT refer to the resource directly
        final var node = mockDependencyNode(uri);

        // GIVEN an accessor that is available for the ressource
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        // GIVEN that the resource represents a complex extension because we don't need a BaseDefinition for that
        when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);

        // GIVEN no configured StructureDefinition class entries
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        // WHEN the type information is built
        this.builder.buildTypeInformation(this.configuration, node);

        // THEN the package registry must have been called to resolve the resource
        verify(this.packageRegistry).getUniqueResource(uri);
    }

    @Test
    void test_BuildTypeInformation_MustNotResolveProvidedResource() throws GeneratorException, FhirException {
        // GIVEN a resource with a known canonical URI
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri);

        // GIVEN a dependency node that uses the canonical and refers to the resource directly
        final var node = mockDependencyNode(uri, resource);

        // GIVEN an accessor that is available for the ressource
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        // GIVEN that the resource represents a complex extension because we don't need a BaseDefinition for that
        when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);

        // GIVEN no configured StructureDefinition class entries
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        // WHEN the type information is built
        this.builder.buildTypeInformation(this.configuration, node);

        // THEN the package registry may not have been called to resolve the resource
        verify(this.packageRegistry, never()).getUniqueResource(uri);
    }

    @ParameterizedTest
    @EnumSource(
            value = FhirResourceType.class,
            mode = Mode.EXCLUDE,
            names = {"STRUCTURE_DEFINITION"})
    void test_BuildTypeInformation_MustFailOnOtherResourceTypes(final FhirResourceType resourceType) {
        // GIVEN a resource with a known canonical URI and the resource type to check
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri, resourceType.toString());

        // GIVEN a dependency node that uses the canonical and refers to the resource directly
        final var node = mockDependencyNode(uri, resource, resourceType);

        // WHEN the type information is built
        // THEN an exception must be thrown
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, node));
    }

    @Test
    void test_BuildTypeInformation_MustIFailOnUnresolvableResource() {
        // GIVEN a dependency node with a known canonical URI
        final var uri = mock(URI.class);
        final var node = mockDependencyNode(uri);

        // GIVEN that the resource can not be resolved by the package registry
        when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.empty());

        // WHEN the type information is built
        // THEN an exception must be thrown
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, node));
    }

    @Test
    void test_BuildTypeInformation_MustWrapFrameworkType()
            throws GeneratorException, URISyntaxException, FhirException {
        // GIVEN a resource with a known canonical URI
        final var uri = mock(URI.class, "URI of StructureDefinition");
        final var resource = mockBaseResource(uri);

        // GIVEN a dependency node that uses the canonical and refers to the resource directly
        final var node = mockDependencyNode(uri, resource);

        // GIVEN a framework type that is referred to by the dependency node
        final var frameworkType = mock(TypeName.class, "framework type of StructureDefinition");
        when(node.getFrameworkType()).thenReturn(Optional.of(frameworkType));

        // GIVEN a type specification list for the type
        final var typeSpecification = mock(ITypeSpecification.class, "type specification");
        final var typeSpecifications = ImmutableList.of(typeSpecification);

        // GIVEN an accessor that is available for the ressource
        final var versionedUrl = "http://foo.bar|1.0.0";
        final var structureName = "DefinitionName";
        mockAccessorWithSnapshot(resource, structureName, versionedUrl, uri, typeSpecifications);

        // WHEN the type information is built
        final var result = this.builder.buildTypeInformation(this.configuration, node);

        // THEN the correct contents must be set
        assertThat(result).hasValueSatisfying(typeInformation -> {
            assertThat(typeInformation.getTypeSpecifications()).containsOnly(typeSpecification);
            assertThat(typeInformation.getCanonicalURI()).isEqualTo(uri);
            assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo(versionedUrl);
            assertThat(typeInformation.getParentCanonicalURI()).isEmpty();
            assertThat(typeInformation.getParentVersionedCanonicalURI()).isEmpty();
            // assertThat(typeInformation.getBaseDefinition()) - not used for framework types
            assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
            assertThat(typeInformation.getElementId()).isEmpty();
            assertThat(typeInformation.isGenerated()).isFalse();
            assertThat(typeInformation.getFrameworkType()).contains(frameworkType);
            assertThat(typeInformation.getDefinitionName()).isEqualTo(structureName);
            // assertThat(typeInformation.getDescription()) - text only, no checks
            assertThat(typeInformation.getClassAnnotation()).isEmpty();
            assertThat(typeInformation.getTopLevelConfiguration()).isEmpty();
            assertThat(typeInformation.getNestedConfiguration()).isEmpty();
            assertThat(typeInformation.getAttributes()).isEmpty();
            assertThat(typeInformation.getFixedValues()).isEmpty();
            assertThat(typeInformation.getNestedTypes()).isEmpty();
        });
    }

    @Test
    void test_BuildTypeInformation_MustThrowException_ForFrameworkTypeWithoutSnapshot() {
        // GIVEN a resource with a known canonical URI
        final var uri = mock(URI.class, "URI of StructureDefinition");
        final var resource = mockBaseResource(uri);

        // GIVEN a dependency node that uses the canonical and refers to the resource directly
        final var node = mockDependencyNode(uri, resource);

        // GIVEN a framework type that is referred to by the dependency node
        final var frameworkType = mock(TypeName.class, "framework type of StructureDefinition");
        when(node.getFrameworkType()).thenReturn(Optional.of(frameworkType));

        // GIVEN an accessor that is available for the ressource but does NOT contain a snapshot
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        // WHEN the type information is built
        // THEN an exception must be thrown
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, node));
    }

    @Test
    void test_BuildTypeInformation_ForSimpleExtension_IssueNotGeneratedType()
            throws GeneratorException, FhirException, URISyntaxException {
        // GIVEN a resource with a known canonical URI
        final var extensionUri = mock(URI.class);
        final var extensionResource = mockBaseResource(extensionUri);

        // GIVEN a dependency node that uses the canonical and refers to the resource directly
        final var extensionNode = mockDependencyNode(extensionUri, extensionResource);

        // GIVEN a type specification list for the type
        final var typeSpecification = mock(ITypeSpecification.class, "type specification");
        final var typeSpecifications = ImmutableList.of(typeSpecification);

        // GIVEN an accessor that is available for the ressource
        final var versionedUrl = "http://foo.bar|1.0.0";
        final var structureName = "DefinitionName";
        final var extensionAccessor = mockAccessorWithSnapshot(
                extensionResource, structureName, versionedUrl, extensionUri, typeSpecifications);

        // GIVEN a base definition that can be converted by the framework type locator
        final var extensionBaseDefinitionText = "Element";
        final var extensionBaseDefinitionURI = mock(URI.class, "extension base definition");
        when(extensionAccessor.getBaseDefinition()).thenReturn(Optional.of(extensionBaseDefinitionText));
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(extensionBaseDefinitionText))
                .thenReturn(extensionBaseDefinitionURI);

        // GIVEN that the introspector determines this to be a simple extension
        when(this.structureDefinitionIntrospector.getExtensionType(extensionAccessor))
                .thenReturn(ExtensionType.SIMPLE);

        // WHEN the type information is built
        final var result = this.builder.buildTypeInformation(this.configuration, extensionNode);

        // THEN the correct contents must be set
        assertThat(result).hasValueSatisfying(typeInformation -> {
            assertThat(typeInformation.getTypeSpecifications()).containsOnly(typeSpecification);
            assertThat(typeInformation.getCanonicalURI()).isEqualTo(extensionUri);
            assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo(versionedUrl);
            assertThat(typeInformation.getParentCanonicalURI()).isEmpty();
            assertThat(typeInformation.getParentVersionedCanonicalURI()).isEmpty();
            assertThat(typeInformation.getBaseDefinition()).isEqualTo(extensionBaseDefinitionURI);
            assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
            assertThat(typeInformation.getElementId()).isEmpty();
            assertThat(typeInformation.isGenerated()).isFalse();
            assertThat(typeInformation.getFrameworkType()).isEmpty();
            assertThat(typeInformation.getDefinitionName()).isEqualTo(structureName);
            // assertThat(typeInformation.getDescription()) - text only, no check
            assertThat(typeInformation.getClassAnnotation()).isNotPresent();
            assertThat(typeInformation.getTopLevelConfiguration()).isEmpty();
            assertThat(typeInformation.getNestedConfiguration()).isEmpty();
            assertThat(typeInformation.getAttributes()).isEmpty();
            assertThat(typeInformation.getFixedValues()).isEmpty();
            assertThat(typeInformation.getNestedTypes()).isEmpty();
        });
    }

    @Test
    void test_BuildTypeInformation_ForComplexExtension_IssueGeneratedType()
            throws GeneratorException, URISyntaxException, FhirException {
        // GIVEN a base resource with a known URI
        final var baseUri = URI.create("Element");
        final var baseResource = mockBaseResource(baseUri);

        // GIVEN a dependency tree node for the base resource
        final var baseNode = mockDependencyNode(baseUri, baseResource);

        // GIVEN a framework type for the base node exists
        mockFrameworkType(baseNode);

        // GIVEN a type specification for the base resource is available
        final var baseTypeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "base type specification"));

        // GIVEN an accessor for the base resource is available
        final var baseVersionedUrl = "https://element|1.0.0";
        final var baseAccessor = mockAccessorWithSnapshot(
                baseResource, "BaseDefinitionName", baseVersionedUrl, baseUri, baseTypeSpecifications);

        // GIVEN an extension with a known URI
        final var extensionUri = mock(URI.class, "URI of extension");
        final var extensionResource = mockBaseResource(extensionUri);

        // GIVEN a dependency tree node for the extension resource
        final var extensionNode = mockDependencyNode(extensionUri, extensionResource);

        // GIVEN a type specification for the extension resource is available
        final var extensionTypeSpecification = mock(ITypeSpecification.class, "extension type specification");
        final var extensionTypeSpecifications = ImmutableList.of(extensionTypeSpecification);

        // GIVEN an accessor for the extension resource is available
        final var extensionVersionedUrl = "https://extension|1.0.0";
        final var extensionStructureName = "DefinitionName";
        final var extensionAccessor = mockAccessorWithSnapshot(
                extensionResource, extensionStructureName, extensionVersionedUrl, baseUri, extensionTypeSpecifications);

        // GIVEN a base definition that can be converted by the framework type locator
        final var extensionBaseDefinitionText = "Element";
        final var extensionBaseDefinitionURI = mock(URI.class, "extension base definition");
        when(extensionAccessor.getBaseDefinition()).thenReturn(Optional.of(extensionBaseDefinitionText));
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(extensionBaseDefinitionText))
                .thenReturn(extensionBaseDefinitionURI);

        // GIVEN a class configuration for the extension exists
        final var extensionConfiguration = mockClassConfiguration(extensionUri);

        // GIVEN an element tree for the base and extension accessors can be built
        mockElementTree(baseAccessor, extensionAccessor);

        // GIVEN that the introspector determines the extension type to be a complex extension and require a @Block
        // annotation
        when(this.structureDefinitionIntrospector.getExtensionType(extensionAccessor))
                .thenReturn(ExtensionType.COMPLEX);
        when(this.structureDefinitionIntrospector.getClassAnnotation(extensionAccessor))
                .thenReturn(Optional.of(ClassAnnotation.BLOCK));

        // WHEN the type information is built
        final var result = this.builder.buildTypeInformation(this.configuration, extensionNode);

        // THEN the correct contents must be set
        assertThat(result).hasValueSatisfying(typeInformation -> {
            assertThat(typeInformation.getTypeSpecifications()).containsOnly(extensionTypeSpecification);
            assertThat(typeInformation.getCanonicalURI()).isEqualTo(extensionUri);
            assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo(extensionVersionedUrl);
            assertThat(typeInformation.getParentCanonicalURI()).isEmpty();
            assertThat(typeInformation.getParentVersionedCanonicalURI()).isEmpty();
            assertThat(typeInformation.getBaseDefinition()).isEqualTo(extensionBaseDefinitionURI);
            assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
            assertThat(typeInformation.getElementId()).isEmpty();
            assertThat(typeInformation.isGenerated()).isTrue();
            assertThat(typeInformation.getFrameworkType()).isEmpty();
            assertThat(typeInformation.getDefinitionName()).isEqualTo(extensionStructureName);
            // assertThat(typeInformation.getDescription()) - text only, no check
            assertThat(typeInformation.getClassAnnotation()).contains(ClassAnnotation.BLOCK);
            assertThat(typeInformation.getTopLevelConfiguration()).contains(extensionConfiguration);
            assertThat(typeInformation.getNestedConfiguration()).isEmpty();
            assertThat(typeInformation.getAttributes()).isEmpty();
            assertThat(typeInformation.getFixedValues()).isEmpty();
            assertThat(typeInformation.getNestedTypes()).isEmpty();
        });
    }

    @Test
    void test_BuildTypeInformation_ForStructure_IssueGeneratedType()
            throws GeneratorException, URISyntaxException, FhirException {
        // GIVEN a base resource with a known URI
        final var baseUri = URI.create("Element");
        final var baseResource = mockBaseResource(baseUri);

        // GIVEN a dependency tree node for the base resource
        final var baseNode = mockDependencyNode(baseUri, baseResource);

        // GIVEN a framework type for the base node exists
        mockFrameworkType(baseNode);

        // GIVEN a type specification for the base resource is available
        final var baseTypeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "base type specification"));

        // GIVEN an accessor for the base resource is available
        final var baseVersionedUrl = "https://element|1.0.0";
        final var baseAccessor = mockAccessorWithSnapshot(
                baseResource, "BaseDefinitionName", baseVersionedUrl, baseUri, baseTypeSpecifications);

        // GIVEN a structure with a known URI
        final var structureUri = mock(URI.class);
        final var structureResource = mockBaseResource(structureUri);

        // GIVEN a dependency tree node for the structure resource
        final var structureNode = mockDependencyNode(structureUri, structureResource);

        // GIVEN a type specification for the extension resource is available
        final var structureTypeSpecification = mock(ITypeSpecification.class, "structure type specification");
        final var structureTypeSpecifications = ImmutableList.of(structureTypeSpecification);

        // GIVEN an accessor for the extension resource is available
        final var structureVersionedUrl = "https://extension|1.0.0";
        final var structureName = "DefinitionName";
        final var structureAccessor = mockAccessorWithSnapshot(
                structureResource, structureName, structureVersionedUrl, baseUri, structureTypeSpecifications);

        // GIVEN a base definition that can be converted by the framework type locator
        final var structureBaseDefinitionText = "Element";
        final var structureBaseDefinitionURI = mock(URI.class, "structure base definition");
        when(structureAccessor.getBaseDefinition()).thenReturn(Optional.of(structureBaseDefinitionText));
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(structureBaseDefinitionText))
                .thenReturn(structureBaseDefinitionURI);

        // GIVEN a class configuration for the extension exists
        final var structureConfiguration = mockClassConfiguration(structureUri);

        // GIVEN an element tree for the base and structure accessors can be built
        mockElementTree(baseAccessor, structureAccessor);

        // GIVEN that the introspector determines the structure not to be an extension and require a @Resource
        // annotation
        when(this.structureDefinitionIntrospector.getExtensionType(structureAccessor))
                .thenReturn(ExtensionType.NONE);
        when(this.structureDefinitionIntrospector.getClassAnnotation(structureAccessor))
                .thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        // WHEN the type information is built
        final var result = this.builder.buildTypeInformation(this.configuration, structureNode);

        // THEN the correct contents must be set
        assertThat(result).hasValueSatisfying(typeInformation -> {
            assertThat(typeInformation.getTypeSpecifications()).containsOnly(structureTypeSpecification);
            assertThat(typeInformation.getCanonicalURI()).isEqualTo(structureUri);
            assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo(structureVersionedUrl);
            assertThat(typeInformation.getParentCanonicalURI()).isEmpty();
            assertThat(typeInformation.getParentVersionedCanonicalURI()).isEmpty();
            assertThat(typeInformation.getBaseDefinition()).isEqualTo(structureBaseDefinitionURI);
            assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
            assertThat(typeInformation.getElementId()).isEmpty();
            assertThat(typeInformation.isGenerated()).isTrue();
            assertThat(typeInformation.getFrameworkType()).isEmpty();
            assertThat(typeInformation.getDefinitionName()).isEqualTo(structureName);
            // assertThat(typeInformation.getDescription()) - text only, no check
            assertThat(typeInformation.getClassAnnotation()).contains(ClassAnnotation.RESOURCE);
            assertThat(typeInformation.getTopLevelConfiguration()).contains(structureConfiguration);
            assertThat(typeInformation.getNestedConfiguration()).isEmpty();
            assertThat(typeInformation.getAttributes()).isEmpty();
            assertThat(typeInformation.getFixedValues()).isEmpty();
            assertThat(typeInformation.getNestedTypes()).isEmpty();
        });
    }

    private IBaseResource mockBaseResource(URI uri) {
        return mockBaseResource(uri, "StructureDefinition");
    }

    private IBaseResource mockBaseResource(URI uri, String fhirType) {
        final var resource = mock(IBaseResource.class, String.format("Mocked IBaseResource for %s", fhirType));
        when(resource.fhirType()).thenReturn(fhirType);
        when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(resource));
        return resource;
    }

    private IDependencyNode mockDependencyNode(URI uri, IBaseResource resource, FhirResourceType resourceType) {
        final var node = mock(IDependencyNode.class, String.format("Mocked IDependencyNode for %s", uri.toString()));
        when(node.getResourceURI()).thenReturn(uri);
        when(node.getResource()).thenReturn(Optional.of(resource));
        when(node.getResourceType()).thenReturn(Optional.of(resourceType));
        return node;
    }

    private IDependencyNode mockDependencyNode(URI uri, IBaseResource resource) {
        return mockDependencyNode(uri, resource, FhirResourceType.STRUCTURE_DEFINITION);
    }

    private IDependencyNode mockDependencyNode(URI uri) {
        final var node = mock(IDependencyNode.class, String.format("Mocked IDependencyNode for %s", uri.toString()));
        when(node.getResourceURI()).thenReturn(uri);
        when(node.getResource()).thenReturn(Optional.empty());
        return node;
    }

    private void mockFrameworkType(final IDependencyNode dependencyNode) {
        final var frameworkType = mock(TypeName.class);
        when(dependencyNode.getFrameworkType()).thenReturn(Optional.of(frameworkType));
        when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType))
                .thenReturn(Optional.of(ClassAnnotation.RESOURCE));
    }

    private IStructureDefinitionAccessor mockAccessorWithSnapshot(
            final IBaseResource resource,
            String structureName,
            ImmutableCollection<ITypeSpecification> typeSpecifications)
            throws FhirException {
        final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));
        when(accessor.getName()).thenReturn(Optional.of(structureName));
        when(accessor.getUrl()).thenReturn(Optional.of("http://some.url"));
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        when(this.structureDefinitionIntrospector.getTypeSpecifications(accessor))
                .thenReturn(typeSpecifications);
        return accessor;
    }

    private IStructureDefinitionAccessor mockAccessorWithSnapshot(
            final IBaseResource resource,
            String structureName,
            String versionedUrl,
            URI baseResourceURI,
            ImmutableCollection<ITypeSpecification> typeSpecifications)
            throws URISyntaxException, FhirException {
        final var accessor = mockAccessorWithSnapshot(resource, structureName, typeSpecifications);
        final var baseDefinition = baseResourceURI.toString();
        when(accessor.getBaseDefinition()).thenReturn(Optional.of(baseDefinition));
        when(accessor.getVersionedUrl()).thenReturn(Optional.of(versionedUrl));
        when(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(baseDefinition))
                .thenReturn(baseResourceURI);
        return accessor;
    }

    private StructureDefinitionClassConfiguration mockClassConfiguration(final URI structureDefinitionURI) {
        final var classConfiguration =
                mock(StructureDefinitionClassConfiguration.class, "config of " + structureDefinitionURI);
        when(classConfiguration.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));
        when(this.configuration.getStructureDefinition(structureDefinitionURI))
                .thenReturn(Optional.of(classConfiguration));
        return classConfiguration;
    }

    private void mockElementTree(
            final IStructureDefinitionAccessor baseAccessor, final IStructureDefinitionAccessor extensionAccessor) {

        final var extensionSnapshotElement = mock(IElementDefinitionAccessor.class);

        final var extensionNode = mock(IElementTreeNode.class, "extension");
        when(extensionNode.getId()).thenReturn("extension");
        when(extensionNode.getLocalName()).thenReturn("extension");
        when(extensionNode.getSnapshotElement()).thenReturn(extensionSnapshotElement);
        when(extensionNode.getChildren()).thenReturn(ImmutableList.of());
        when(extensionNode.getSlices()).thenReturn(ImmutableList.of());

        final var treeRootSnapshotElement = mock(IElementDefinitionAccessor.class);

        final var treeRootNode = mock(IElementTreeNode.class, "root");
        when(treeRootNode.getId()).thenReturn("root");
        when(treeRootNode.getChildren()).thenReturn(ImmutableList.of());
        when(treeRootNode.getSnapshotElement()).thenReturn(treeRootSnapshotElement);
        when(treeRootNode.getChild("extension")).thenReturn(Optional.of(extensionNode));
        when(treeRootNode.getChildren()).thenReturn(ImmutableList.of(extensionNode));

        final var elementTree = mock(IElementTree.class);
        when(elementTree.getStructureDefinition()).thenReturn(extensionAccessor);
        when(elementTree.getRootNode()).thenReturn(treeRootNode);
        when(treeRootNode.getTree()).thenReturn(elementTree);
        when(extensionNode.getTree()).thenReturn(elementTree);

        when(this.elementTreeBuilder.buildElementTree(extensionAccessor, baseAccessor))
                .thenReturn(elementTree);
    }
}
