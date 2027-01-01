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
package de.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ValueSetGenerator_generate_Test {

    /**
     * Mocked dependency: keeps track of the FHIR packages and their contents.
     */
    @Mock
    IPackageRegistry packageRegistry;

    /**
     * Mocked dependency: factory to provide accessor implementations.
     */
    @Mock
    IAccessorProvider accessorProvider;

    /**
     * Mocked dependency: utility to determine the HAPI framework class of a resource.
     */
    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    /**
     * Mocked coding type returned by the {@link IFrameworkTypeLocator}.
     */
    @Mock
    ClassName codingType;

    /**
     * Mocked dependency: central access to generated fully qualified type names.
     */
    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    /**
     * Mocked dependency: determines which constants to generate.
     */
    @Mock
    IConstantGenerator constantGenerator;

    /**
     * Mocked dependency: produces the actual Java code.
     */
    @Mock
    ICodeEmitter codeEmitter;

    /**
     * Shared fixtures that are independent from a single test case.
     */
    private static FhirVersionEnum fhirVersion;

    private static URI valueSetUri;

    /**
     * The object under test together with its per-test collaborators.
     */
    private ValueSetGenerator generator;

    private ProcessConfiguration globalConfiguration;

    private ValueSetEnumConfiguration valueSetConfiguration;

    @BeforeAll
    static void setupBeforeAll() {
        // Static, immutable fixtures shared by all test cases of this class.
        fhirVersion = FhirVersionEnum.R5;
        try {
            valueSetUri = new URI("http://the.value.set");
        } catch (final URISyntaxException e) {
            throw new IllegalStateException("Could not create the ValueSet URI for the test.", e);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // All collaborators are provided by Mockito (see the @Mock fields above).
        when(this.frameworkTypeLocator.getCodingType()).thenReturn(this.codingType);
        this.globalConfiguration = mock(ProcessConfiguration.class);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(fhirVersion);
        this.valueSetConfiguration = mock(ValueSetEnumConfiguration.class);
        when(this.valueSetConfiguration.getValueSet()).thenReturn(valueSetUri);
        when(this.globalConfiguration.getValueSetEnums()).thenReturn(ImmutableList.of(this.valueSetConfiguration));
        this.generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.constantGenerator, this.codeEmitter);
        assertNotNull(this.generator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references of the current test case.
        this.generator = null;
        this.globalConfiguration = null;
        this.valueSetConfiguration = null;
    }

    private static Stream<Arguments> registeredEnumArguments() {
        return // Happy path with an R4 ValueSet and a description.
        // A different FHIR version and a different output path must be propagated unchanged.
        // Boundary case: the description is optional and must not abort the generation.
        Stream.of(Arguments.of(FhirVersionEnum.R4_0_1, URI.create("http://example.org/fhir/ValueSet/administrative-gender"), Paths.get("target/generated-sources"), Optional.of("Administrative gender codes")), Arguments.of(FhirVersionEnum.R5_0_0, URI.create("http://example.org/fhir/ValueSet/publication-status"), Paths.get("build/generated"), Optional.of("Publication status codes")), Arguments.of(FhirVersionEnum.R4_0_1, URI.create("http://example.org/fhir/ValueSet/code-system-without-description"), Paths.get("target/generated-sources"), Optional.empty()));
    }

    private static Stream<Arguments> unmappedValueSetArguments() {
        return // A regular ValueSet without a registered enum name.
        // Defensive case: a configuration without any URI must not blow up.
        Stream.of(Arguments.of((URI) URI.create("http://example.org/fhir/ValueSet/unmapped-value-set")), Arguments.of((URI) null));
    }

    private static Stream<Arguments> missingMetadataArguments() {
        return // Only the name is missing -> failure while unwrapping the name.
        // Only the URL is missing -> failure while unwrapping the URL.
        // Both are missing -> the name guard is evaluated first.
        Stream.of(Arguments.of(Optional.<String>empty(), Optional.of("http://example.org/fhir/ValueSet/name-less")), Arguments.of(Optional.of("NamelessValueSet"), Optional.<String>empty()), Arguments.of(Optional.<String>empty(), Optional.<String>empty()));
    }

    private static Stream<Arguments> accessorResolutionFailureArguments() {
        return Stream.of(Arguments.of(true, FhirVersionEnum.R4_0_1, URI.create("http://example.org/fhir/ValueSet/ambiguous")), Arguments.of(false, FhirVersionEnum.DSTU3_2017Oct, URI.create("http://unknown-host/fhir/ValueSet/missing")));
    }

    /**
     * Stubs the package registry and the accessor provider so that the given ValueSet URI resolves to a
     * resource of the given FHIR version and to the returned (mocked) accessor.
     *
     * @param uri the ValueSet URI that must be resolvable
     * @param resourceFhirVersion the FHIR version reported by the resolved resource
     * @param name the value returned by {@link IValueSetAccessor#getName()}
     * @param url the value returned by {@link IValueSetAccessor#getUrl()}
     * @param description the value returned by {@link IValueSetAccessor#getDescription()}
     * @return the mocked accessor that will be handed to the constant generator
     */
    private IValueSetAccessor stubResolvableValueSet(final URI uri, final FhirVersionEnum resourceFhirVersion, final Optional<String> name, final Optional<String> url, final Optional<String> description) throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(resourceFhirVersion);
        when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(resource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, uri)).thenReturn(Optional.of(resource));
        final IValueSetAccessor accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(name);
        when(accessor.getUrl()).thenReturn(url);
        when(accessor.getDescription()).thenReturn(description);
        when(this.accessorProvider.getValueSetAccessor(resource)).thenReturn(accessor);
        return accessor;
    }

    /**
     * Creates a {@link GeneratorException} without depending on a concrete constructor signature, so that
     * the test stays independent from the exception's API surface.
     *
     * @param description a human readable hint about the failure (only used for documentation purposes)
     * @return a throwable instance of type {@link GeneratorException}
     */
    private static GeneratorException generatorException(final String description) {
        assertNotNull(description);
        return mock(GeneratorException.class);
    }

    @Test
    void test_Generate_DoesNotEmitCode_WhenNoEnumNameIsRegistered() throws GeneratorException {
        // GIVEN no generated enum name is registered for the ValueSet
        when(this.generatedTypeNameRegistry.getEnumName(valueSetUri)).thenReturn(Optional.empty());
        // WHEN generating
        assertDoesNotThrow(() -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        // THEN no code must be emitted
        verify(this.generatedTypeNameRegistry).getEnumName(valueSetUri);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    void test_Generate_MustThrowException_ForAmbiguousResource() throws URISyntaxException, AmbiguousResourceURIException {
        // GIVEN an ambiguous resource for the requested ValueSet
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetUri)).thenReturn(Optional.of(enumName));
        when(this.packageRegistry.getUniqueResource(valueSetUri)).thenThrow(AmbiguousResourceURIException.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetUri)).thenThrow(AmbiguousResourceURIException.class);
        // WHEN / THEN generation fails with a GeneratorException
        assertThrows(GeneratorException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    void test_Generate_MustThrowException_ForFhirVersionMismatch() throws URISyntaxException, AmbiguousResourceURIException {
        // GIVEN a ValueSet resource that belongs to another FHIR version
        final var valueSetResource = mock(IBaseResource.class);
        when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetUri)).thenReturn(Optional.of(enumName));
        when(this.packageRegistry.getUniqueResource(valueSetUri)).thenReturn(Optional.of(valueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetUri)).thenReturn(Optional.of(valueSetResource));
        // WHEN / THEN generation fails with a GeneratorException
        assertThrows(GeneratorException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    void test_Generate_EmitsEnumCode_ForMatchingValueSet() throws GeneratorException {
        // GIVEN a resolvable ValueSet with a registered enum name
        final var valueSetResource = mock(IBaseResource.class);
        when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(fhirVersion);
        final var accessor = mock(IValueSetAccessor.class);
        when(accessor.getName()).thenReturn(Optional.of("TheValueSetName"));
        when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
        when(accessor.getDescription()).thenReturn(Optional.of("The description"));
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetUri)).thenReturn(Optional.of(enumName));
        when(this.packageRegistry.getUniqueResource(valueSetUri)).thenReturn(Optional.of(valueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetUri)).thenReturn(Optional.of(valueSetResource));
        when(this.accessorProvider.getValueSetAccessor(valueSetResource)).thenReturn(accessor);
        when(this.constantGenerator.generateEnumConstants(accessor)).thenReturn(ImmutableList.of());
        // WHEN generating
        assertDoesNotThrow(() -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        // THEN the code emitter is handed the enum data
        verify(this.codeEmitter).generate(any(EnumData.class));
    }

    /**
     * Happy path (and its two variants): the generated type name registry reports a qualified name for the
     * ValueSet, therefore the enum must be built completely and handed to the code emitter exactly once.
     *
     * <p>Covers: R4_0_1 + description, R5_0_0 + different output path (version/output path propagation) and
     * a ValueSet without description (optional description is forwarded without unwrapping).
     */
    @ParameterizedTest(name = "[{index}] fhirVersion={0}, valueSet={1}, description={3}")
    @MethodSource("registeredEnumArguments")
    void test_Generate_EmitsEnumCode_WhenQualifiedNameIsRegistered(final FhirVersionEnum version, final URI uri, final Path outputPath, final Optional<String> description) throws Exception {
        // GIVEN the global configuration and the ValueSet configuration of the current case
        when(this.globalConfiguration.getFhirVersion()).thenReturn(version);
        when(this.globalConfiguration.getOutputPath()).thenReturn(outputPath);
        when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
        final var accessor = this.stubResolvableValueSet(uri, version, Optional.of("TheGeneratedEnum"), Optional.of(uri.toString()), description);
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
        when(this.constantGenerator.generateEnumConstants(accessor)).thenReturn(ImmutableList.of());
        // WHEN generating
        assertDoesNotThrow(() -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        // THEN the enum name was looked up, the constants were generated and the code was emitted once
        verify(this.generatedTypeNameRegistry).getEnumName(uri);
        verify(this.constantGenerator).generateEnumConstants(accessor);
        final var captor = ArgumentCaptor.forClass(EnumData.class);
        verify(this.codeEmitter).generate(captor.capture());
        assertNotNull(captor.getValue(), "The emitted EnumData must not be null.");
    }

    /**
     * Covers the "else" branch of the presence check: if the generated type name registry has no entry for
     * the ValueSet (including the defensive case of a {@code null} URI), generation is silently skipped and
     * no collaborator other than the name registry is touched.
     */
    @ParameterizedTest(name = "[{index}] valueSet={0}")
    @MethodSource("unmappedValueSetArguments")
    void test_Generate_SkipsCodeGeneration_WhenNoEnumNameIsRegistered(final URI uri) throws Exception {
        // GIVEN the ValueSet is not mapped to a generated enum name
        when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
        when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.empty());
        // WHEN generating
        assertDoesNotThrow(() -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        // THEN only the name registry is queried and nothing else happens
        verify(this.generatedTypeNameRegistry).getEnumName(uri);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.frameworkTypeLocator, never()).getCodingType();
        verifyNoInteractions(this.accessorProvider, this.packageRegistry);
    }

    /**
     * Covers the two {@code orElseThrow()} guards on the accessor name and URL. The name is evaluated
     * before the URL, therefore a missing name always wins.
     */
    @ParameterizedTest(name = "[{index}] name={0}, url={1}")
    @MethodSource("missingMetadataArguments")
    void test_Generate_Throws_WhenAccessorLacksMandatoryMetadata(final Optional<String> name, final Optional<String> url) throws Exception {
        // GIVEN a resolvable ValueSet with a registered enum name but incomplete accessor metadata
        final URI uri = URI.create("http://example.org/fhir/ValueSet/name-less");
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0_1);
        when(this.globalConfiguration.getOutputPath()).thenReturn(Paths.get("target/generated-sources"));
        when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
        final var accessor = this.stubResolvableValueSet(uri, FhirVersionEnum.R4_0_1, name, url, Optional.of("Some description"));
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
        // WHEN / THEN generation aborts with a NoSuchElementException and no code is emitted
        assertThrows(NoSuchElementException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
        verify(this.constantGenerator, never()).generateEnumConstants(accessor);
    }

    /**
     * The accessor creation step may fail (ambiguous URI or unknown resource). In both cases the declared
     * {@link GeneratorException} contract must be honoured and no partial code may be generated.
     */
    @ParameterizedTest(name = "[{index}] ambiguous={0}, fhirVersion={1}")
    @MethodSource("accessorResolutionFailureArguments")
    void test_Generate_PropagatesException_WhenValueSetAccessorCannotBeResolved(final boolean ambiguous, final FhirVersionEnum version, final URI uri) throws Exception {
        // GIVEN the global configuration of the current case
        when(this.globalConfiguration.getFhirVersion()).thenReturn(version);
        when(this.globalConfiguration.getOutputPath()).thenReturn(Paths.get("target/generated-sources"));
        when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
        if (ambiguous) {
            // The URI matches several resources in the package registry.
            when(this.packageRegistry.getUniqueResource(uri)).thenThrow(AmbiguousResourceURIException.class);
            when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, uri)).thenThrow(AmbiguousResourceURIException.class);
        } else {
            // The requested ValueSet cannot be located at all.
            when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.empty());
            when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, uri)).thenReturn(Optional.empty());
        }
        // WHEN / THEN the failure bubbles up as GeneratorException and nothing is emitted
        assertThrows(GeneratorException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
    }

    /**
     * Every collaborator may fail. Whatever the failing stage is, the exception must reach the caller
     * unchanged and the code emitter must never receive an incomplete enum.
     */
//     @ParameterizedTest(name = "[{index}] failing stage = {0}")
//     @EnumSource(FailureStage.class)
//     void test_Generate_PropagatesException_WhenCollaboratorFails(final FailureStage stage) throws Exception {
//         // GIVEN a fully configured happy path ...
//         final URI uri = URI.create("http://example.org/fhir/ValueSet/administrative-gender");
//         when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0_1);
//         when(this.globalConfiguration.getOutputPath()).thenReturn(Paths.get("target/generated-sources"));
//         when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
//         final var enumName = mock(ClassName.class);
//         IValueSetAccessor accessor = null;
//         switch(stage) {
//             case TYPE_NAME_REGISTRY ->
//                 // ... where the very first lookup already fails with an unchecked exception.
//                 when(this.generatedTypeNameRegistry.getEnumName(uri)).thenThrow(new IllegalArgumentException("unsupported ValueSet"));
//             case CONSTANT_GENERATOR ->
//                 {
//                     when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
//                     accessor = this.stubResolvableValueSet(uri, FhirVersionEnum.R4_0_1, Optional.of("TheEnum"), Optional.of(uri.toString()), Optional.of("Description"));
//                     doThrow(generatorException("no constants could be determined")).when(this.constantGenerator).generateEnumConstants(accessor);
//                 }
//             case CODE_EMITTER ->
//                 {
//                     when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
//                     accessor = this.stubResolvableValueSet(uri, FhirVersionEnum.R4_0_1, Optional.of("TheEnum"), Optional.of(uri.toString()), Optional.of("Description"));
//                     when(this.constantGenerator.generateEnumConstants(accessor)).thenReturn(ImmutableList.of());
//                     doThrow(generatorException("could not write the enum source")).when(this.codeEmitter).generate(any(EnumData.class));
//                 }
//             default ->
//                 throw new IllegalStateException("Unsupported failure stage: " + stage);
//         }
//         final var expectedException = stage == FailureStage.TYPE_NAME_REGISTRY ? IllegalArgumentException.class : GeneratorException.class;
//         // WHEN / THEN the failure is propagated untouched
//         assertThrows(expectedException, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
//         // THEN no incomplete enum source is ever emitted
//         verify(this.codeEmitter, never()).generate(any(EnumData.class));
//         if (stage == FailureStage.TYPE_NAME_REGISTRY) {
//             // The lookup failed first, therefore nothing else may have been touched.
//             verifyNoInteractions(this.constantGenerator, this.accessorProvider, this.packageRegistry);
//         } else {
//             verify(this.generatedTypeNameRegistry).getEnumName(uri);
//             if (stage == FailureStage.CODE_EMITTER) {
//                 // All preceding steps ran exactly once before the emitter failed.
//                 verify(this.constantGenerator).generateEnumConstants(accessor);
//             }
//         }
//     }

    /**
     * Defensive check for missing method arguments: the method must fail fast with a
     * {@link NullPointerException} and must not touch any injected collaborator.
     */
//     @ParameterizedTest(name = "[{index}] missing argument = {0}")
//     @EnumSource(MissingArgument.class)
//     void test_Generate_ThrowsNullPointerException_ForMissingArguments(final MissingArgument missing) throws Exception {
//         // GIVEN a ValueSet that is registered for enum generation
//         final URI uri = URI.create("http://example.org/fhir/ValueSet/administrative-gender");
//         final var enumName = mock(ClassName.class);
//         when(this.generatedTypeNameRegistry.getEnumName(any())).thenReturn(Optional.of(enumName));
//         final ProcessConfiguration configuration = missing == MissingArgument.VALUE_SET_CONFIGURATION ? this.globalConfiguration : null;
//         final ValueSetEnumConfiguration vsConfiguration = missing == MissingArgument.GLOBAL_CONFIGURATION ? this.valueSetConfiguration : null;
//         // WHEN / THEN a NullPointerException is raised ...
//         assertThrows(NullPointerException.class, () -> this.generator.generate(configuration, vsConfiguration));
//         // ... and no code generation side effect happened at all.
//         verifyNoInteractions(this.codeEmitter, this.constantGenerator, this.accessorProvider, this.packageRegistry);
//     }

    /**
     * Boundary cases for the values that are forwarded into the {@link EnumData} without validation:
     * a failing/{@code null} coding type and a {@code null} output path.
     */
//     @ParameterizedTest(name = "[{index}] degenerate value = {0}")
//     @EnumSource(DegenerateValue.class)
//     void test_Generate_HandlesDegenerateCollaboratorValues(final DegenerateValue degenerate) throws Exception {
//         // GIVEN a fully configured happy path ...
//         final URI uri = degenerate == DegenerateValue.NULL_OUTPUT_PATH ? URI.create("http://example.org/fhir/ValueSet/code-system") : URI.create("http://example.org/fhir/ValueSet/administrative-gender");
//         when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
//         when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0_1);
//         final var enumName = mock(ClassName.class);
//         when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
//         final var accessor = this.stubResolvableValueSet(uri, FhirVersionEnum.R4_0_1, Optional.of("TheEnum"), Optional.of(uri.toString()), Optional.of("Description"));
//         when(this.constantGenerator.generateEnumConstants(accessor)).thenReturn(ImmutableList.of());
//         switch(degenerate) {
//             case CODING_TYPE_FAILURE ->
//                 when(this.frameworkTypeLocator.getCodingType()).thenThrow(generatorException("no coding system configured"));
//             case NULL_CODING_TYPE ->
//                 when(this.frameworkTypeLocator.getCodingType()).thenReturn(null);
//             case NULL_OUTPUT_PATH ->
//                 when(this.globalConfiguration.getOutputPath()).thenReturn(null);
//             default ->
//                 throw new IllegalStateException("Unsupported degenerate value: " + degenerate);
//         }
//         if (degenerate == DegenerateValue.CODING_TYPE_FAILURE) {
//             // WHEN / THEN the declared generator exception contract is honoured ...
//             assertThrows(GeneratorException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
//             // ... and no incomplete enum source is written.
//             verify(this.codeEmitter, never()).generate(any(EnumData.class));
//         } else {
//             // WHEN the degenerate value is simply forwarded
//             assertDoesNotThrow(() -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
//             // THEN the code emitter is still reached exactly once
//             final var captor = ArgumentCaptor.forClass(EnumData.class);
//             verify(this.codeEmitter).generate(captor.capture());
//             assertNotNull(captor.getValue(), "The emitted EnumData must not be null.");
//         }
//     }

    /**
     * An unusable FHIR version from the global configuration must be reported through the declared
     * {@link GeneratorException} contract instead of being silently ignored.
     */
    @Test
    void test_Generate_Throws_ForUnsupportedFhirVersion() throws Exception {
        // GIVEN a global configuration without a usable FHIR version
        final URI uri = URI.create("http://example.org/fhir/ValueSet/administrative-gender");
        when(this.globalConfiguration.getFhirVersion()).thenReturn(null);
        when(this.globalConfiguration.getOutputPath()).thenReturn(Paths.get("target/generated-sources"));
        when(this.valueSetConfiguration.getValueSet()).thenReturn(uri);
        final var valueSetResource = mock(IBaseResource.class);
        when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4_0_1);
        when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(valueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, uri)).thenReturn(Optional.of(valueSetResource));
        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(uri)).thenReturn(Optional.of(enumName));
        // WHEN / THEN generation fails with a GeneratorException ...
        assertThrows(GeneratorException.class, () -> this.generator.generate(this.globalConfiguration, this.valueSetConfiguration));
        // ... and no broken enum is emitted.
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
    }
}