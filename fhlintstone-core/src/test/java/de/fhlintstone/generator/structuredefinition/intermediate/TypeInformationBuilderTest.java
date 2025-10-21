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
import com.palantir.javapoet.ClassName;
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
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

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
                this.elementTreeBuilder);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_BuildTypeInformation_MustResolveMissingResource() throws GeneratorException, FhirException {
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri);
        final var node = mockDependencyNode(uri); // resource is mocked, but NOT referred to by node
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        // mock a complex extension because we don't need a BaseDefinition for that
        when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        this.builder.buildTypeInformation(this.configuration, (canonical -> null), node);
        verify(this.packageRegistry).getUniqueResource(uri);
    }

    @Test
    void test_BuildTypeInformation_MustNotResolveProvidedResource() throws GeneratorException, FhirException {
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri);
        final var node = mockDependencyNode(uri, resource);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        // mock a complex extension because we don't need a BaseDefinition for that
        when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        this.builder.buildTypeInformation(this.configuration, (canonical -> null), node);
        verify(this.packageRegistry, never()).getUniqueResource(uri);
    }

    @ParameterizedTest
    @EnumSource(
            value = FhirResourceType.class,
            mode = Mode.EXCLUDE,
            names = {"STRUCTURE_DEFINITION"})
    void test_BuildTypeInformation_MustFailOnOtherResourceTypes(final FhirResourceType resourceType)
            throws FhirException {
        final var uri = mock(URI.class);
        final var resource = mockBaseResource(uri, resourceType.toString());
        final var node = mockDependencyNode(uri, resource, resourceType);
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        when(this.structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());

        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, (canonical -> null), node));
    }

    @Test
    void test_BuildTypeInformation_MustIFailOnUnresolvableResource() {
        final var uri = mock(URI.class);
        final var node = mockDependencyNode(uri);
        when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.empty());
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, (canonical -> null), node));
    }

    @Test
    void test_BuildTypeInformation_MustWrapFrameworkType()
            throws GeneratorException, URISyntaxException, FhirException {
        final var uri = mock(URI.class, "URI of StructureDefinition");
        final var resource = mockBaseResource(uri);
        final var node = mockDependencyNode(uri, resource);
        final var frameworkType = mock(TypeName.class, "framework type of StructureDefinition");
        when(node.getFrameworkType()).thenReturn(Optional.of(frameworkType));
        final var typeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "type specification"));
        mockAccessorWithSnapshot(resource, "DefinitionName", "http://foo.bar|1.0.0", uri, typeSpecifications);
        final var result = this.builder.buildTypeInformation(this.configuration, (canonical -> null), node);
        assertThat(result).isPresent();
        final var typeInformation = result.get();
        assertThat(typeInformation.getCanonicalURI()).isEqualTo(uri);
        assertThat(typeInformation.isGenerated()).isFalse();
        assertThat(typeInformation.getFrameworkType()).contains(frameworkType);
        assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
    }

    @Test
    void test_BuildTypeInformation_MustThrowException_ForFrameworkTypeWithoutSnapshot() {
        final var uri = mock(URI.class, "URI of StructureDefinition");
        final var resource = mockBaseResource(uri);
        final var node = mockDependencyNode(uri, resource);
        final var frameworkType = mock(TypeName.class, "framework type of StructureDefinition");
        when(node.getFrameworkType()).thenReturn(Optional.of(frameworkType));
        final var accessor = mock(IStructureDefinitionAccessor.class);
        when(accessor.getSnapshot()).thenReturn(Optional.empty());
        when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        assertThatExceptionOfType(GeneratorException.class)
                .isThrownBy(() -> this.builder.buildTypeInformation(this.configuration, (canonical -> null), node));
    }

    @Test
    void test_BuildTypeInformation_ForSimpleExtension_IssueNotGeneratedType() throws GeneratorException, FhirException {
        final var extensionUri = mock(URI.class);
        final var extensionResource = mockBaseResource(extensionUri);
        final var extensionNode = mockDependencyNode(extensionUri, extensionResource);
        when(extensionNode.getFrameworkType()).thenReturn(Optional.empty());
        final var extensionType = mock(TypeName.class);
        when(this.frameworkTypeLocator.getExtensionType()).thenReturn(extensionType);
        final var typeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "type specification"));

        final var extensionAccessor = mockAccessorWithSnapshot(extensionResource, "DefinitionName", typeSpecifications);
        when(this.structureDefinitionIntrospector.getExtensionType(extensionAccessor))
                .thenReturn(ExtensionType.SIMPLE);

        final var result = this.builder.buildTypeInformation(this.configuration, (canonical -> null), extensionNode);
        assertThat(result).isPresent();
        final var typeInformation = result.get();
        assertThat(typeInformation.getCanonicalURI()).isEqualTo(extensionUri);
        assertThat(typeInformation.isGenerated()).isFalse();
        assertThat(typeInformation.getFrameworkType()).isEmpty();
        assertThat(typeInformation.getBaseTypeInformation()).isEmpty();
        assertThat(typeInformation.getClassAnnotation()).isNotPresent();
    }

    @Test
    void test_BuildTypeInformation_ForComplexExtension_IssueGeneratedType()
            throws GeneratorException, AmbiguousResourceURIException, MalformedURLException, URISyntaxException,
                    FhirException {

        final var baseUri = URI.create("Element");
        final var baseResource = mockBaseResource(baseUri);
        final var baseNode = mockDependencyNode(baseUri, baseResource);
        mockFrameworkType(baseNode);
        final var baseTypeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "base type specification"));
        final var baseAccessor = mockAccessorWithSnapshot(
                baseResource, "BaseDefinitionName", "https://foo.bar|1.0.0", baseUri, baseTypeSpecifications);

        final var extensionUri = mock(URI.class);
        final var extensionResource = mockBaseResource(extensionUri);
        final var extensionNode = mockDependencyNode(extensionUri, extensionResource);
        final var extensionTypeSpecifications =
                ImmutableList.of(mock(ITypeSpecification.class, "extension type specification"));
        final var extensionAccessor = mockAccessorWithSnapshot(
                extensionResource, "DefinitionName", "https://foo.bar|1.0.0", baseUri, extensionTypeSpecifications);
        mockClassConfiguration(extensionUri);

        mockElementTree(baseAccessor, extensionAccessor);

        when(this.structureDefinitionIntrospector.getExtensionType(extensionAccessor))
                .thenReturn(ExtensionType.COMPLEX);
        when(this.structureDefinitionIntrospector.getClassAnnotation(extensionAccessor))
                .thenReturn(Optional.of(ClassAnnotation.BLOCK));

        mockPackage(extensionUri, "http://some.canonical.url");

        final var baseTypeInformation = mock(ITypeInformation.class, "base TypeInformation");

        final var result = this.builder.buildTypeInformation(
                this.configuration, (canonical -> baseTypeInformation), extensionNode);
        assertThat(result).isPresent();
        final var typeInformation = result.get();
        assertThat(typeInformation.getCanonicalURI()).isEqualTo(extensionUri);
        assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo("https://foo.bar|1.0.0");
        assertThat(typeInformation.isGenerated()).isTrue();
        assertThat(typeInformation.getFrameworkType()).isEmpty();
        assertThat(typeInformation.getBaseTypeInformation()).contains(baseTypeInformation);
        assertThat(typeInformation.getClassAnnotation()).contains(ClassAnnotation.BLOCK);
    }

    @Test
    void test_BuildTypeInformation_ForStructure_IssueGeneratedType()
            throws GeneratorException, AmbiguousResourceURIException, MalformedURLException, URISyntaxException,
                    FhirException {
        final var baseUri = URI.create("Element");
        final var baseResource = mockBaseResource(baseUri);
        final var baseNode = mockDependencyNode(baseUri, baseResource);
        mockFrameworkType(baseNode);
        final var baseTypeSpecifications = ImmutableList.of(mock(ITypeSpecification.class, "base type specification"));
        final var baseAccessor = mockAccessorWithSnapshot(
                baseResource, "BaseDefinitionName", "https://foo.bar|1.0.0", baseUri, baseTypeSpecifications);

        final var structureUri = mock(URI.class);
        final var structureResource = mockBaseResource(structureUri);
        final var structureNode = mockDependencyNode(structureUri, structureResource);
        final var extensionTypeSpecifications =
                ImmutableList.of(mock(ITypeSpecification.class, "extension type specification"));
        final var structureAccessor = mockAccessorWithSnapshot(
                structureResource, "DefinitionName", "https://foo.bar|1.0.0", baseUri, extensionTypeSpecifications);
        mockClassConfiguration(structureUri);

        mockElementTree(baseAccessor, structureAccessor);

        when(this.structureDefinitionIntrospector.getExtensionType(structureAccessor))
                .thenReturn(ExtensionType.NONE);
        when(this.structureDefinitionIntrospector.getClassAnnotation(structureAccessor))
                .thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        mockPackage(structureUri, "http://some.canonical.url");

        final var baseTypeInformation = mock(ITypeInformation.class, "base TypeInformation");

        final var result = this.builder.buildTypeInformation(
                this.configuration, (canonical -> baseTypeInformation), structureNode);
        assertThat(result).isPresent();
        final var typeInformation = result.get();
        assertThat(typeInformation.getCanonicalURI()).isEqualTo(structureUri);
        assertThat(typeInformation.getVersionedCanonicalURI()).isEqualTo("https://foo.bar|1.0.0");
        assertThat(typeInformation.isGenerated()).isTrue();
        assertThat(typeInformation.getFrameworkType()).isEmpty();
        assertThat(typeInformation.getBaseTypeInformation()).contains(baseTypeInformation);
        assertThat(typeInformation.getClassAnnotation().orElseThrow()).isEqualTo(ClassAnnotation.RESOURCE);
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

    private void mockPackage(final URI resourceURI, final String packageURL)
            throws MalformedURLException, URISyntaxException, AmbiguousResourceURIException {
        final var package2 = mock(IFhirPackage.class);
        when(package2.getCanonicalURL()).thenReturn(Optional.of(new URI(packageURL).toURL()));
        when(this.packageRegistry.getPackageOfResource(resourceURI)).thenReturn(Optional.of(package2));
    }

    private ClassName mockClassConfiguration(final URI structureDefinitionURI) {
        final var className = mock(ClassName.class, "class of " + structureDefinitionURI);
        final var classConfiguration =
                mock(StructureDefinitionClassConfiguration.class, "config of " + structureDefinitionURI);
        when(classConfiguration.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(classConfiguration.getNestedClasses()).thenReturn(ImmutableList.of());
        when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));
        when(this.configuration.getStructureDefinition(structureDefinitionURI))
                .thenReturn(Optional.of(classConfiguration));
        return className;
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
