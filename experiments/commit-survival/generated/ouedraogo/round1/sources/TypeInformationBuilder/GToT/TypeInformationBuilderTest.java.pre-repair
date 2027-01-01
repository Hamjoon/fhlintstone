package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link TypeInformationBuilder}.
 *
 * <p>The class under test exposes exactly one public behaviour:
 * {@link TypeInformationBuilder#buildTypeInformation(ProcessConfiguration, IDependencyNode)}.
 * All other methods are private and are exercised indirectly through that entry point by
 * steering the return values of the injected collaborators.</p>
 */
public class TypeInformationBuilderTest {

    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI MY_EXTENSION_URI =
            URI.create("http://example.com/fhir/StructureDefinition/my-extension");
    private static final TypeName FRAMEWORK_TYPE =
            ClassName.bestGuess("org.hl7.fhir.instance.model.api.IBaseResource");
    private static final TypeName EXTENSION_TYPE = ClassName.bestGuess("ca.uhn.fhir.model.api.IExtension");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private IElementTreeBuilder elementTreeBuilder;

    private TypeInformationBuilder typeInformationBuilder;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.structureDefinitionIntrospector = Mockito.mock(IStructureDefinitionIntrospector.class);
        this.elementTreeBuilder = Mockito.mock(IElementTreeBuilder.class);

        this.typeInformationBuilder = new TypeInformationBuilder(
                this.packageRegistry,
                this.accessorProvider,
                this.frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.structureDefinitionIntrospector,
                this.elementTreeBuilder);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private IDependencyNode dependencyNode(
            final URI uri,
            final Optional<IBaseResource> resource,
            final Optional<FhirResourceType> resourceType,
            final Optional<TypeName> frameworkType) {
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);
        Mockito.when(node.getResourceURI()).thenReturn(uri);
        Mockito.when(node.getResource()).thenReturn(resource);
        Mockito.when(node.getResourceType()).thenReturn(resourceType);
        Mockito.when(node.getFrameworkType()).thenReturn(frameworkType);
        return node;
    }

    private IDependencyNode structureDefinitionNode(
            final URI uri, final IBaseResource resource, final Optional<TypeName> frameworkType) {
        return dependencyNode(
                uri,
                Optional.of(resource),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION),
                frameworkType);
    }

    private ProcessConfiguration configurationWithoutClassConfiguration(final URI uri) {
        final ProcessConfiguration configuration = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(configuration.getStructureDefinition(uri))
                .thenReturn(Optional.<StructureDefinitionClassConfiguration>empty());
        return configuration;
    }

    private IStructureDefinitionAccessor wellFormedAccessor(final URI uri, final String name) {
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of(name));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of(uri.toString()));
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of("Description of " + name));
        return accessor;
    }

    // ------------------------------------------------------------------
    // basic / typical use cases
    // ------------------------------------------------------------------

    /**
     * Framework types are not generated: the returned {@link ITypeInformation} must carry the
     * framework {@code TypeName}, {@code isGenerated() == false} and the metadata of the
     * StructureDefinition.
     */
    @Test
    public void buildTypeInformationReturnsFrameworkTypeInformationWhenFrameworkTypeIsPresent()
            throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        final IStructureDefinitionSnapshotComponentAccessor snapshot =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(snapshot));
        Mockito.when(structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.of(ClassAnnotation.RESOURCE));

        final IDependencyNode node = structureDefinitionNode(PATIENT_URI, resource, Optional.of(FRAMEWORK_TYPE));
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);

        assertTrue("A framework type must still produce type information", result.isPresent());
        final ITypeInformation information = result.get();
        assertNotNull(information);
        assertFalse("Framework types are not generated", information.isGenerated());
        assertEquals(FRAMEWORK_TYPE, information.getTypeName());
        assertEquals("Patient", information.getDefinitionName());
        assertEquals(PATIENT_URI, information.getResourceURI());
        assertSame(resource, information.getResource());
        assertEquals(Optional.of("Description of Patient"), information.getDescription());
        assertEquals(Optional.of(ClassAnnotation.RESOURCE), information.getClassAnnotation());
        assertTrue(information.getAttributes().isEmpty());
        assertTrue(information.getFixedValues().isEmpty());
        assertTrue(information.getNestedTypes().isEmpty());
        assertFalse(information.getElementId().isPresent());

        // the extension type is irrelevant for framework types
        Mockito.verify(structureDefinitionIntrospector, Mockito.never()).getExtensionType(Mockito.any());
    }

    /**
     * If the dependency node does not carry the resource, it must be looked up in the package
     * registry.
     */
    @Test
    public void buildTypeInformationResolvesResourceFromPackageRegistryWhenNotProvided() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        Mockito.when(structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.<ClassAnnotation>empty());
        Mockito.when(packageRegistry.getUniqueResource(PATIENT_URI)).thenReturn(Optional.of(resource));
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        final IDependencyNode node = dependencyNode(
                PATIENT_URI, Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.of(FRAMEWORK_TYPE));

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);

        assertTrue(result.isPresent());
        assertSame(resource, result.get().getResource());
        Mockito.verify(packageRegistry).getUniqueResource(PATIENT_URI);
    }

    /**
     * If the dependency node already carries the resource, the package registry must not be
     * consulted at all.
     */
    @Test
    public void buildTypeInformationDoesNotConsultPackageRegistryWhenResourceIsProvided() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        Mockito.when(accessor.getSnapshot())
                .thenReturn(Optional.of(Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class)));
        Mockito.when(structureDefinitionIntrospector.getClassAnnotationForFrameworkType(FRAMEWORK_TYPE))
                .thenReturn(Optional.<ClassAnnotation>empty());
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        final IDependencyNode node = structureDefinitionNode(PATIENT_URI, resource, Optional.of(FRAMEWORK_TYPE));

        assertTrue(typeInformationBuilder
                .buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node)
                .isPresent());
        Mockito.verify(packageRegistry, Mockito.never()).getUniqueResource(Mockito.any(URI.class));
    }

    /**
     * Simple extensions do not require a generated class; the type information must therefore
     * point at the framework's extension type.
     */
    @Test
    public void buildTypeInformationReturnsSimpleExtensionTypeInformation() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(MY_EXTENSION_URI, "MyExtension");
        final IDependencyNode node = structureDefinitionNode(MY_EXTENSION_URI, resource, Optional.<TypeName>empty());

        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.SIMPLE);
        Mockito.when(frameworkTypeLocator.getExtensionType()).thenReturn(EXTENSION_TYPE);

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(MY_EXTENSION_URI), node);

        assertTrue(result.isPresent());
        final ITypeInformation information = result.get();
        assertFalse("Simple extensions are not generated", information.isGenerated());
        assertEquals(EXTENSION_TYPE, information.getTypeName());
        assertEquals("MyExtension", information.getDefinitionName());
        assertEquals(MY_EXTENSION_URI, information.getResourceURI());
        assertSame(resource, information.getResource());
        assertFalse(information.getAttributes().isEmpty() == false ? false : true);
    }

    // ------------------------------------------------------------------
    // edge cases
    // ------------------------------------------------------------------

    /**
     * No {@code StructureDefinitionClassConfiguration} means that no class is generated - the
     * method must report this with an empty {@code Optional} instead of failing.
     */
    @Test
    public void buildTypeInformationReturnsEmptyWhenNoClassConfigurationExists() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        final IDependencyNode node = structureDefinitionNode(PATIENT_URI, resource, Optional.<TypeName>empty());

        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.NONE);

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);

        assertFalse("Without a class configuration no type information can be produced", result.isPresent());
        Mockito.verify(accessorProvider).provideStructureDefinitionAccessor(resource);
    }

    /**
     * Complex extensions also require a class configuration; without one the result is empty.
     */
    @Test
    public void buildTypeInformationReturnsEmptyForComplexExtensionWithoutConfiguration() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(MY_EXTENSION_URI, "MyComplexExtension");
        final IDependencyNode node = structureDefinitionNode(MY_EXTENSION_URI, resource, Optional.<TypeName>empty());

        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(structureDefinitionIntrospector.getExtensionType(accessor)).thenReturn(ExtensionType.COMPLEX);

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(MY_EXTENSION_URI), node);

        assertFalse(result.isPresent());
    }

    /**
     * A failing extension-type determination must be swallowed - the StructureDefinition is then
     * treated as a non-extension (which, without a class configuration, yields an empty result).
     */
    @Test
    public void buildTypeInformationTreatsUndeterminableExtensionTypeAsNone() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        final IDependencyNode node = structureDefinitionNode(PATIENT_URI, resource, Optional.<TypeName>empty());

        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);
        Mockito.when(structureDefinitionIntrospector.getExtensionType(accessor))
                .thenThrow(new GeneratorException("Cannot determine the extension type"));

        final Optional<ITypeInformation> result =
                typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);

        assertFalse(result.isPresent());
        Mockito.verify(structureDefinitionIntrospector).getExtensionType(accessor);
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    /**
     * A resource that can neither be found on the dependency node nor in the package registry
     * aborts the build with a {@link GeneratorException}.
     */
    @Test
    public void buildTypeInformationThrowsWhenResourceCannotBeResolved() throws Exception {
        final IDependencyNode node = dependencyNode(
                MY_EXTENSION_URI, Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<TypeName>empty());
        Mockito.when(packageRegistry.getUniqueResource(MY_EXTENSION_URI)).thenReturn(Optional.<IBaseResource>empty());

        try {
            typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(MY_EXTENSION_URI), node);
            fail("Expected a GeneratorException for an unresolvable resource");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("can not be resolved"));
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString(MY_EXTENSION_URI.toString()));
        }
    }

    /**
     * An ambiguous resource URI is logged and converted into the same "cannot be resolved"
     * {@link GeneratorException}.
     */
    @Test
    public void buildTypeInformationThrowsWhenResourceUriIsAmbiguous() throws Exception {
        final IDependencyNode node = dependencyNode(
                MY_EXTENSION_URI, Optional.<IBaseResource>empty(),
                Optional.of(FhirResourceType.STRUCTURE_DEFINITION), Optional.<TypeName>empty());
        Mockito.when(packageRegistry.getUniqueResource(MY_EXTENSION_URI))
                .thenThrow(new AmbiguousResourceURIException(MY_EXTENSION_URI));

        try {
            typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(MY_EXTENSION_URI), node);
            fail("Expected a GeneratorException for an ambiguous resource URI");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("can not be resolved"));
        }
    }

    /**
     * Only StructureDefinitions may be processed - every other resource type is rejected.
     */
    @Test
    public void buildTypeInformationThrowsForUnsupportedResourceType() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IDependencyNode node = dependencyNode(
                PATIENT_URI, Optional.of(resource),
                Optional.of(FhirResourceType.VALUE_SET), Optional.<TypeName>empty());

        try {
            typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);
            fail("Expected a GeneratorException for an unsupported resource type");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("unsupported resource type"));
        }
        Mockito.verify(accessorProvider, Mockito.never()).provideStructureDefinitionAccessor(Mockito.any(IBaseResource.class));
    }

    /**
     * Framework types must have a complete snapshot in the FHIR package.
     */
    @Test
    public void buildTypeInformationThrowsWhenFrameworkTypeHasNoSnapshot() throws Exception {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        final IStructureDefinitionAccessor accessor = wellFormedAccessor(PATIENT_URI, "Patient");
        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty());

        final IDependencyNode node = structureDefinitionNode(PATIENT_URI, resource, Optional.of(FRAMEWORK_TYPE));
        Mockito.when(accessorProvider.provideStructureDefinitionAccessor(resource)).thenReturn(accessor);

        try {
            typeInformationBuilder.buildTypeInformation(configurationWithoutClassConfiguration(PATIENT_URI), node);
            fail("Expected a GeneratorException for a framework type without snapshot");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("snapshot"));
        }
    }
}
