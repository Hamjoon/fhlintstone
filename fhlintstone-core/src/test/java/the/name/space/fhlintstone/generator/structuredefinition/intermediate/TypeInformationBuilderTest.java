package the.name.space.fhlintstone.generator.structuredefinition.intermediate;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionSnapshotComponentAccessor;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.IDependencyNode;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import the.name.space.fhlintstone.generator.structuredefinition.fhir.ExtensionType;
import the.name.space.fhlintstone.generator.structuredefinition.fhir.IStructureDefinitionIntrospector;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IFhirPackage;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.StructureDefinitionClassConfiguration;

class TypeInformationBuilderTest {

	@Mock
	IPackageRegistry packageRegistry;

	@Mock
	IAccessorProvider accessorProvider;

	@Mock
	ProcessConfiguration configuration;

	@Mock
	IDependencyGraph dependencyGraph;

	@Mock
	IStructureDefinitionIntrospector structureDefinitionIntrospector;

	// not mocked, but using a real map of mocked objects for simplicity
	Map<URI, TypeName> enumNames;

	MockitoSession mockito;

	TypeInformationBuilder builder;

	@BeforeEach
	public void setup() {
		this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
		this.builder = new TypeInformationBuilder(this.packageRegistry, this.accessorProvider,
				this.structureDefinitionIntrospector);
		this.enumNames = new HashMap<>();
	}

	@AfterEach
	public void tearDown() {
		this.mockito.finishMocking();
	}

	@Test
	void test_BuildTypeInformation_MustResolveMissingResource()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		mockBaseResource(uri1, "ValueSet");
		final var node1 = mockDependencyNode(uri1); // resource is mocked, but NOT referred to by node
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		verify(this.packageRegistry).getUniqueResource(uri1);
	}

	@Test
	void test_BuildTypeInformation_MustNotResolveProvidedResource()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var resource1 = mockBaseResource(uri1, "ValueSet");
		final var node1 = mockDependencyNode(uri1, resource1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		verify(this.packageRegistry, never()).getUniqueResource(uri1);
	}

	@ParameterizedTest
	@EnumSource(value = FhirResourceType.class, mode = Mode.EXCLUDE, names = {
			"STRUCTURE_DEFINITION" })
	void test_BuildTypeInformation_MustIgnoreOtherResourceTypes(final FhirResourceType resourceType)
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var resource1 = mockBaseResource(uri1, resourceType.toString());
		final var node1 = mockDependencyNode(uri1, resource1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(0, result.size());
	}

	@Test
	void test_BuildTypeInformation_MustIgnoreUnresolvableResource()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var node1 = mockDependencyNode(uri1);
		when(this.packageRegistry.getUniqueResource(uri1)).thenReturn(Optional.empty());
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(0, result.size());
	}

	@Test
	void test_BuildTypeInformation_MustIgnoreAmbiguousResource()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var node1 = mockDependencyNode(uri1);
		when(this.packageRegistry.getUniqueResource(uri1)).thenThrow(AmbiguousResourceURIException.class);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(0, result.size());
	}

	@Test
	void test_BuildTypeInformation_MustWrapFrameworkType() throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class, "URI of StructureDefinition");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class, "framework type of StructureDefinition");
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		mockAccessorWithSnapshot(resource1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(1, result.size());
		final var typeInformation1 = result.get(0);
		assertEquals(uri1, typeInformation1.getResourceURI());
		assertEquals(resource1, typeInformation1.getResource());
		assertEquals(false, typeInformation1.isGenerated());
		assertEquals(frameworkType1, typeInformation1.getTypeName());
	}

	@Test
	void test_BuildTypeInformation_MustThrowException_ForFrameworkTypeWithoutSnapshot()
			throws AmbiguousResourceURIException {
		final var uri1 = mock(URI.class, "URI of StructureDefinition");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class, "framework type of StructureDefinition");
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		final var accessor1 = mock(IStructureDefinitionAccessor.class);
		when(accessor1.getSnapshot()).thenReturn(Optional.empty());
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource1)).thenReturn(accessor1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		assertThrows(GeneratorException.class, () -> this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames)));
	}

	@Test
	void test_BuildTypeInformation_MustPreserveNodeOrder() throws GeneratorException, AmbiguousResourceURIException {
		final var numNodes = 5;
		final List<IDependencyNode> inputNodes = new ArrayList<>();
		for (int i = 0; i < numNodes; i++) {
			final var uri = mock(URI.class, String.format("URI #%d", i));
			final var resource = mockBaseResource(uri, "StructureDefinition");
			final var node = mockDependencyNode(uri, resource);
			final var frameworkType = mock(TypeName.class, String.format("Framework type #%d", i));
			when(node.getFrameworkType()).thenReturn(Optional.of(frameworkType));
			final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class,
					String.format("Snapshot #%d", i));
			final var accessor = mock(IStructureDefinitionAccessor.class, String.format("Accessor #%d", i));
			when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));
			when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
			inputNodes.add(node);
		}

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.copyOf(inputNodes));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(inputNodes.size(), result.size());
		for (int i = 0; i < numNodes; i++) {
			assertEquals(inputNodes.get(i).getResourceURI(), result.get(i).getResourceURI());
		}
	}

	@Test
	void test_BuildTypeInformation_ForSimpleExtension_IssueNotGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));

		final var accessor1 = mock(IStructureDefinitionAccessor.class);
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource1)).thenReturn(accessor1);
		when(this.structureDefinitionIntrospector.getExtensionType(accessor1)).thenReturn(ExtensionType.SIMPLE);

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(1, result.size());
		final var typeInformation1 = result.get(0);
		assertEquals(uri1, typeInformation1.getResourceURI());
		assertEquals(resource1, typeInformation1.getResource());
		assertEquals(false, typeInformation1.isGenerated());
		assertFalse(typeInformation1.getClassAnnotation().isPresent());
		// TODO check type name once decided
	}

	@ParameterizedTest
	@CsvSource(value = {
			"default.package, null, TheClass, default.package, TheClass",
			"default.package, other.package, TheClass, other.package, TheClass", }, nullValues = {
					"null" })
	void test_BuildTypeInformation_ForComplexExtension_IssueGeneratedType(String defaultNamespace,
			String classNamespace, String configuredClassName, String expectedPackageName, String expectedClassName)
			throws GeneratorException, AmbiguousResourceURIException, MalformedURLException, URISyntaxException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		mockFrameworkType(node1);
		mockAccessorWithSnapshot(resource1);

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockDependencyNode(uri2, resource2);
		final var accessor2 = mockAccessorWithSnapshot(resource2, uri1.toString());
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.COMPLEX);

		mockPackage(uri2, "http://some.canonical.url");

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		mockClassConfiguration(defaultNamespace, classNamespace, configuredClassName, uri2);

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get(expectedPackageName, expectedClassName), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.BLOCK, typeInformation2.getClassAnnotation().orElseThrow());
	}

	@ParameterizedTest
	@CsvSource(value = {
			"default.package, null, TheClass, default.package, TheClass",
			"default.package, other.package, TheClass, other.package, TheClass", }, nullValues = {
					"null" })
	void test_BuildTypeInformation_ForStructure_IssueGeneratedType(String defaultNamespace, String classNamespace,
			String configuredClassName, String expectedPackageName, String expectedClassName)
			throws GeneratorException, AmbiguousResourceURIException, MalformedURLException, URISyntaxException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		mockFrameworkType(node1);
		mockAccessorWithSnapshot(resource1);

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockDependencyNode(uri2, resource2);
		final var accessor2 = mockAccessorWithSnapshot(resource2, uri1.toString());
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.NONE);

		final var packageUrl2 = "http://some.canonical.url";
		mockPackage(uri2, packageUrl2);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		mockClassConfiguration(defaultNamespace, classNamespace, configuredClassName, uri2);

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get(expectedPackageName, expectedClassName), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.RESOURCE, typeInformation2.getClassAnnotation().orElseThrow());
	}

	// TODO add tests for
	// - simple attribute transfer with element transfer, extension/modifier,
	// description
	// - differing fhir/java naming
	// - min/max transfer
	// - single / multiple attribute and model types

	@Test
	@Disabled
	void test_BuildTypeInformation_WithSimpleAttribute()
			throws AmbiguousResourceURIException, GeneratorException, MalformedURLException, URISyntaxException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockDependencyNode(uri1, resource1);
		mockFrameworkType(node1);
		mockAccessorWithSnapshot(resource1);

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockDependencyNode(uri2, resource2);
		final var accessor2 = mockAccessorWithSnapshot(resource2, uri1.toString());
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.NONE);

		final var packageUrl2 = "http://some.canonical.url";
		mockPackage(uri2, packageUrl2);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		mockClassConfiguration("foo.bar", null, "ClassName", uri2);

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);

	}

	private IBaseResource mockBaseResource(URI uri, String fhirType) throws AmbiguousResourceURIException {
		final var resource = mock(IBaseResource.class, String.format("Mocked IBaseResource for %s", fhirType));
		when(resource.fhirType()).thenReturn(fhirType);
		when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(resource));
		return resource;
	}

	private IDependencyNode mockDependencyNode(URI uri, IBaseResource resource) {
		final var node = mock(IDependencyNode.class, String.format("Mocked IDependencyNode for %s", uri.toString()));
		when(node.getResourceURI()).thenReturn(uri);
		when(node.getResource()).thenReturn(Optional.of(resource));
		return node;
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

	private IStructureDefinitionAccessor mockAccessorWithSnapshot(final IBaseResource resource) {
		final var snapshot = mock(IStructureDefinitionSnapshotComponentAccessor.class);
		final var accessor = mock(IStructureDefinitionAccessor.class);
		when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
		return accessor;
	}

	private IStructureDefinitionAccessor mockAccessorWithSnapshot(final IBaseResource resource, String baseDefinition) {
		final var accessor = mockAccessorWithSnapshot(resource);
		when(accessor.getBaseDefinition()).thenReturn(Optional.of(baseDefinition));
		return accessor;
	}

	private void mockPackage(final URI resourceURI, final String packageURL)
			throws MalformedURLException, URISyntaxException, AmbiguousResourceURIException {
		final var package2 = mock(IFhirPackage.class);
		when(package2.getCanonicalURL()).thenReturn(Optional.of(new URI(packageURL).toURL()));
		when(this.packageRegistry.getPackageOfResource(resourceURI)).thenReturn(Optional.of(package2));
	}

	private void mockClassConfiguration(String defaultNamespace, String classNamespace, String configuredClassName,
			final URI structureDefinitionURI) {
		final var classConfiguration = mock(StructureDefinitionClassConfiguration.class);
		when(classConfiguration.getStructureDefinition()).thenReturn(structureDefinitionURI);
		when(classConfiguration.getTargetNamespace()).thenReturn(Optional.ofNullable(classNamespace));
		when(classConfiguration.getClassName()).thenReturn(configuredClassName);
		when(this.configuration.getDefaultNamespace()).thenReturn(Optional.ofNullable(defaultNamespace));
		when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));
	}

}
