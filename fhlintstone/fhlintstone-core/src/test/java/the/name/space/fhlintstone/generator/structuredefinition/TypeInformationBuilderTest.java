package the.name.space.fhlintstone.generator.structuredefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.INode;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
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
		final var node1 = mockNode(uri1); // resource is mocked, but NOT referred to by node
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
		final var node1 = mockNode(uri1, resource1);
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
		final var node1 = mockNode(uri1, resource1);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(0, result.size());
	}

	@Test
	void test_BuildTypeInformation_MustIgnoreUnresolvableResource()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var node1 = mockNode(uri1);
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
		final var node1 = mockNode(uri1);
		when(this.packageRegistry.getUniqueResource(uri1)).thenThrow(AmbiguousResourceURIException.class);
		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(0, result.size());
	}

	@Test
	void test_BuildTypeInformation_MustWrapFrameworkType() throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class);
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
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
	void test_BuildTypeInformation_MustPreserveNodeOrder() throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var node1 = mockNode(uri1, mockBaseResource(uri1, "StructureDefinition"));
		when(node1.getFrameworkType()).thenReturn(Optional.of(mock(TypeName.class)));

		final var uri2 = mock(URI.class);
		final var node2 = mockNode(uri2, mockBaseResource(uri2, "StructureDefinition"));
		when(node2.getFrameworkType()).thenReturn(Optional.of(mock(TypeName.class)));

		final var uri3 = mock(URI.class);
		final var node3 = mockNode(uri3, mockBaseResource(uri3, "StructureDefinition"));
		when(node3.getFrameworkType()).thenReturn(Optional.of(mock(TypeName.class)));

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2, node3));
		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(3, result.size());
		assertEquals(uri1, result.get(0).getResourceURI());
		assertEquals(uri2, result.get(1).getResourceURI());
		assertEquals(uri3, result.get(2).getResourceURI());
	}

	@Test
	void test_BuildTypeInformation_ForSimpleExtension_IssueNotGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = mock(URI.class);
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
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

	@Test
	void test_BuildTypeInformation_ForComplexExtension_WithGlobalNamespaceConfiguration_IssueGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class);
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType1))
			.thenReturn(Optional.of(ClassAnnotation.RESOURCE));

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockNode(uri2, resource2);

		final var accessor2 = mock(IStructureDefinitionAccessor.class);
		when(accessor2.getBaseDefinition()).thenReturn(Optional.of(uri1.toString()));
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource2)).thenReturn(accessor2);
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.COMPLEX);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		final var classConfiguration = mock(StructureDefinitionClassConfiguration.class);
		when(classConfiguration.getStructureDefinition()).thenReturn(uri2);
		when(classConfiguration.getClassName()).thenReturn("ClassName");
		when(this.configuration.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get("default.package", "ClassName"), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.BLOCK, typeInformation2.getClassAnnotation().orElseThrow());
	}

	@Test
	void test_BuildTypeInformation_ForComplexExtension_WithLocalNamespaceConfiguration_IssueGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class);
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType1))
			.thenReturn(Optional.of(ClassAnnotation.RESOURCE));

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockNode(uri2, resource2);

		final var accessor2 = mock(IStructureDefinitionAccessor.class);
		when(accessor2.getBaseDefinition()).thenReturn(Optional.of(uri1.toString()));
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource2)).thenReturn(accessor2);
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.COMPLEX);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		final var classConfiguration = mock(StructureDefinitionClassConfiguration.class);
		when(classConfiguration.getStructureDefinition()).thenReturn(uri2);
		when(classConfiguration.getTargetNamespace()).thenReturn(Optional.of("other.package"));
		when(classConfiguration.getClassName()).thenReturn("ClassName");
		when(this.configuration.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get("other.package", "ClassName"), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.BLOCK, typeInformation2.getClassAnnotation().orElseThrow());
	}

	@Test
	void test_BuildTypeInformation_ForStructure_WithGlobalNamespaceConfiguration_IssueGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class);
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType1))
			.thenReturn(Optional.of(ClassAnnotation.RESOURCE));

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockNode(uri2, resource2);

		final var accessor2 = mock(IStructureDefinitionAccessor.class);
		when(accessor2.getBaseDefinition()).thenReturn(Optional.of(uri1.toString()));
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource2)).thenReturn(accessor2);
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.NONE);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		final var classConfiguration = mock(StructureDefinitionClassConfiguration.class);
		when(classConfiguration.getStructureDefinition()).thenReturn(uri2);
		when(classConfiguration.getClassName()).thenReturn("ClassName");
		when(this.configuration.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get("default.package", "ClassName"), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.RESOURCE, typeInformation2.getClassAnnotation().orElseThrow());
	}

	@Test
	void test_BuildTypeInformation_ForStructure_WithLocalNamespaceConfiguration_IssueGeneratedType()
			throws GeneratorException, AmbiguousResourceURIException {
		final var uri1 = URI.create("Element");
		final var resource1 = mockBaseResource(uri1, "StructureDefinition");
		final var node1 = mockNode(uri1, resource1);
		final var frameworkType1 = mock(TypeName.class);
		when(node1.getFrameworkType()).thenReturn(Optional.of(frameworkType1));
		when(this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType1))
			.thenReturn(Optional.of(ClassAnnotation.RESOURCE));

		final var uri2 = mock(URI.class);
		final var resource2 = mockBaseResource(uri2, "StructureDefinition");
		final var node2 = mockNode(uri2, resource2);

		final var accessor2 = mock(IStructureDefinitionAccessor.class);
		when(accessor2.getBaseDefinition()).thenReturn(Optional.of(uri1.toString()));
		when(this.accessorProvider.provideStructureDefinitionAccessor(resource2)).thenReturn(accessor2);
		when(this.structureDefinitionIntrospector.getExtensionType(accessor2)).thenReturn(ExtensionType.NONE);

		when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(node1, node2));

		final var classConfiguration = mock(StructureDefinitionClassConfiguration.class);
		when(classConfiguration.getStructureDefinition()).thenReturn(uri2);
		when(classConfiguration.getTargetNamespace()).thenReturn(Optional.of("other.package"));
		when(classConfiguration.getClassName()).thenReturn("ClassName");
		when(this.configuration.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(this.configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(classConfiguration));

		final var result = this.builder
			.buildTypeInformation(this.configuration, this.dependencyGraph, ImmutableMap.copyOf(this.enumNames));
		assertEquals(2, result.size());
		final var typeInformation2 = result.get(1);
		assertEquals(uri2, typeInformation2.getResourceURI());
		assertEquals(resource2, typeInformation2.getResource());
		assertEquals(true, typeInformation2.isGenerated());
		assertEquals(ClassName.get("other.package", "ClassName"), typeInformation2.getTypeName());
		assertEquals(ClassAnnotation.RESOURCE, typeInformation2.getClassAnnotation().orElseThrow());
	}

	private IBaseResource mockBaseResource(URI uri, String fhirType) throws AmbiguousResourceURIException {
		final var resource = mock(IBaseResource.class);
		when(resource.fhirType()).thenReturn(fhirType);
		when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(resource));
		return resource;
	}

	private INode mockNode(URI uri, IBaseResource resource) {
		final var node = mock(INode.class);
		when(node.getResourceURI()).thenReturn(uri);
		when(node.getResource()).thenReturn(Optional.of(resource));
		return node;
	}

	private INode mockNode(URI uri) {
		final var node = mock(INode.class);
		when(node.getResourceURI()).thenReturn(uri);
		when(node.getResource()).thenReturn(Optional.empty());
		return node;
	}

}
