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
package de.fhlintstone.process;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.FhirException;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.PackageSourceConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.io.File;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class ProcessorTest {

    @Mock
    IContextProvider contextProvider;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IStructureDefinitionIntrospector structureDefinitionIntrospector;

    @Mock
    IValueSetGenerator valueSetGenerator;

    @Mock
    IDependencyGraphBuilder dependencyGraphBuilder;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    @Mock
    IDependencyGraph dependencyGraph;

    @Mock
    IDependencyNode dependencyNode;

    @Mock
    IStructureDefinitionGenerator structureDefinitionGenerator;

    MockitoSession mockito;

    IProcessor processor;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.processor = new Processor(
                this.contextProvider,
                this.accessorProvider,
                this.packageRegistry,
                this.structureDefinitionIntrospector,
                this.dependencyGraphBuilder,
                this.generatedTypeNameRegistry,
                this.valueSetGenerator,
                this.structureDefinitionGenerator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @ParameterizedTest
    @EnumSource(
            value = FhirVersionEnum.class,
            names = {"R4", "R4B", "R5"})
    void test_Execute_MustClearPackageRegistry(FhirVersionEnum theVersion)
            throws ProcessException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(theVersion);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        this.processor.execute(configuration);
        verify(this.packageRegistry).clear();
    }

    @ParameterizedTest
    @EnumSource(
            value = FhirVersionEnum.class,
            names = {"R4", "R4B", "R5"})
    void test_Execute_MustTransferFhirVersion(FhirVersionEnum theVersion) throws ProcessException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(theVersion);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        this.processor.execute(configuration);
        verify(this.contextProvider).setFhirVersion(theVersion);
    }

    @ParameterizedTest
    @EnumSource(
            value = FhirVersionEnum.class,
            names = {"DSTU2", "DSTU2_HL7ORG", "DSTU2_1", "DSTU3"})
    void test_Execute_MustThrowException_ForUnsupportedVersion(FhirVersionEnum theVersion) {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(theVersion);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThatExceptionOfType(UnsupportedFHIRVersionException.class)
                .isThrownBy(() -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustThrowException_ForMissingFhirVersion() {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        // FHIR version is NOT set
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustThrowException_WithoutSourcePackages() {
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of()); // empty list
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustRegisterSourcePackages() throws ProcessException, PackageFileException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        this.processor.execute(configuration);
        verify(this.packageRegistry).register(sourceFile);
    }

    @Test
    void test_Execute_MustThrowException_ForMissingFile() {
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.empty());
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustThrowException_OnPackageRegistrationError() throws PackageFileException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;
        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.register(sourceFile)).thenThrow(PackageFileException.class);

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    // @Test
    // @Disabled("Exceptions changed to warnings for the time being")
    // // TODO #8 re-work this test to check for warnings or find a way to configure
    // ignored dependencies
    // void test_Execute_WithMissingDependencies_MustThrowException() {
    // when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of("foo.bar"));
    //
    // final var packageFile = new
    // File("target/maven-shared-archive-resources/test-data-pkg0001.tgz");
    // final var packageSource =
    // PackageSourceConfiguration.builder().withSourceFile(packageFile).build();
    //
    // final var configuration = ProcessConfiguration.builder()
    // .withFhirVersion(FhirVersionEnum.R4)
    // .withPackageSources(List.of(packageSource))
    // .build();
    //
    // assertThrows(ProcessException.class, () -> {
    // this.processor.execute(configuration);
    // });
    // }

    @Test
    void test_Execute_MustCreateDependencyGraph_WithValueSets() throws ProcessException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        this.processor.execute(configuration);
        verify(this.dependencyGraphBuilder).addResource(valueSet);
        verify(this.dependencyGraphBuilder).build();
    }

    @Test
    void test_Execute_MustCreateDependencyGraph_WithStructureDefinition()
            throws ProcessException, DependencyException, FhirException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var structureDefinitionURI = mock(URI.class);
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        final var structureDefinition = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(structureDefinitionURI))
                .thenReturn(Optional.of(structureDefinition));

        final String elementID = "Element.ID";
        final var nestedConfig = mock(NestedClassConfiguration.class);
        when(nestedConfig.getElementId()).thenReturn(elementID);
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of(nestedConfig));

        final var structureAccessor = mock(IStructureDefinitionAccessor.class);
        when(this.accessorProvider.provideStructureDefinitionAccessor(structureDefinition))
                .thenReturn(structureAccessor);

        final var typeSpecification = mock(ITypeSpecification.class);
        final var typeCodeURI = mock(URI.class);
        final var typeCodeReference = mock(ITypeSpecification.TypeReference.class);
        when(typeCodeReference.canonical()).thenReturn(typeCodeURI);
        final var profileURI = mock(URI.class);
        final var profileReference = mock(ITypeSpecification.TypeReference.class);
        when(profileReference.canonical()).thenReturn(profileURI);
        when(typeSpecification.getTypeCode()).thenReturn(typeCodeReference);
        when(typeSpecification.getProfiles()).thenReturn(ImmutableList.of(profileReference));
        when(this.structureDefinitionIntrospector.getElementTypeSpecifications(structureAccessor, elementID))
                .thenReturn(ImmutableList.of(typeSpecification));

        final var typeCodeResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(typeCodeURI)).thenReturn(Optional.of(typeCodeResource));
        final var profileResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(profileURI)).thenReturn(Optional.of(profileResource));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of());
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        this.processor.execute(configuration);
        verify(this.dependencyGraphBuilder).addResource(structureDefinition);
        verify(this.dependencyGraphBuilder).addResource(typeCodeResource);
        verify(this.dependencyGraphBuilder).addResource(profileResource);
        verify(this.dependencyGraphBuilder).build();
    }

    @Test
    void test_Execute_MustThrowException_ForUnavailableResource() {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.empty());

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustThrowException_WhenAddingToDependencyBuilderFails() throws DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        doThrow(DependencyException.class).when(this.dependencyGraphBuilder).addResource(valueSet);

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustThrowException_WhenDependencyGraphBuildFails() throws DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());

        doThrow(DependencyException.class).when(this.dependencyGraphBuilder).build();

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustCallValueSetGenerator() throws ProcessException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        this.processor.execute(configuration);

        verify(this.valueSetGenerator).generate(configuration, this.dependencyGraph);
    }

    @Test
    void test_Execute_MustThrowException_OnValueSetGeneratorError() throws DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var valueSetURI = mock(URI.class);
        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
        final var valueSet = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSet));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of());
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(false);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }

    @Test
    void test_Execute_MustCallStructureDefinitionGenerator() throws ProcessException, DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var structureDefinitionURI = mock(URI.class);
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());
        final var structureDefinition = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(structureDefinitionURI))
                .thenReturn(Optional.of(structureDefinition));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getOrderedNodeList()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        this.processor.execute(configuration);

        verify(this.structureDefinitionGenerator).generate(configuration, this.dependencyGraph);
    }

    @Test
    void test_Execute_MustThrowException_OnStructureDefinitionGeneratorError() throws DependencyException {
        final var sourceFile = mock(File.class);
        final var sourcePkg1 = mock(PackageSourceConfiguration.class);
        when(sourcePkg1.getSourceFile()).thenReturn(Optional.of(sourceFile));
        final var sourcePkg = sourcePkg1;

        final var structureDefinitionURI = mock(URI.class);
        final var structureDefinitionConfig = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionConfig.getStructureDefinition()).thenReturn(structureDefinitionURI);
        when(structureDefinitionConfig.getNestedClasses()).thenReturn(ImmutableList.of());
        final var structureDefinition = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(structureDefinitionURI))
                .thenReturn(Optional.of(structureDefinition));

        final var configuration = mock(ProcessConfiguration.class);
        when(configuration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(configuration.getPackageSources()).thenReturn(ImmutableList.of(sourcePkg));
        when(configuration.getValueSetEnums()).thenReturn(ImmutableList.of());
        when(configuration.getStructureDefinitionClasses()).thenReturn(ImmutableList.of(structureDefinitionConfig));
        when(this.packageRegistry.getUnmetPackageDependencies()).thenReturn(ImmutableList.of());
        when(this.dependencyGraphBuilder.build()).thenReturn(this.dependencyGraph);
        when(this.dependencyGraph.getNodes()).thenReturn(ImmutableList.of(this.dependencyNode));
        when(this.dependencyGraph.getDependentOrigins(any())).thenReturn(ImmutableSet.of());

        when(this.valueSetGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(true);
        when(this.structureDefinitionGenerator.generate(configuration, this.dependencyGraph))
                .thenReturn(false);

        assertThrows(ProcessException.class, () -> this.processor.execute(configuration));
    }
}
