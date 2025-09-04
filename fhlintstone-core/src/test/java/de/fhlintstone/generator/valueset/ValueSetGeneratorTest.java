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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class ValueSetGeneratorTest {

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    ClassName codingType;

    @Mock
    IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    @Mock
    IConstantGenerator constantGenerator;

    @Mock
    ICodeEmitter codeEmitter;

    @Mock
    IDependencyGraph dependencyGraph;

    MockitoSession mockito;

    ValueSetGenerator generator;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        when(this.frameworkTypeLocator.getCodingType()).thenReturn(this.codingType);
        this.generator = new ValueSetGenerator(
                this.packageRegistry,
                this.accessorProvider,
                this.frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.constantGenerator,
                this.codeEmitter);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_Generate() throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

        final var valueSetURI = new URI("http://the.value.set");
        final var enumName = ClassName.get("package", "TheEnum");

        when(this.generatedTypeNameRegistry.getEnumName(valueSetURI)).thenReturn(Optional.of(enumName));

        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

        final var globalConfig = mock(ProcessConfiguration.class);
        when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        when(globalConfig.getOutputPath()).thenReturn("the/output/path");
        when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

        final var valueSetResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
                .thenReturn(Optional.of(valueSetResource));
        when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

        final var valueSetAccessor = mock(IValueSetAccessor.class);
        when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
        when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
        when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
        when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));

        final var enumConstant = mock(EnumConstant.class);
        final var enumConstants = ImmutableList.of(enumConstant);
        when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

        final var result = this.generator.generate(globalConfig, this.dependencyGraph);
        assertThat(result).as("fail/pass result of generator call").isTrue();

        final ArgumentCaptor<EnumData> enumDataCaptor = ArgumentCaptor.forClass(EnumData.class);
        verify(this.codeEmitter).generate(enumDataCaptor.capture());

        final EnumData enumData = enumDataCaptor.getValue();

        assertEquals(enumName, enumData.getClassName());
        assertEquals("TheValueSet", enumData.getValueSetName());
        assertEquals(valueSetURI.toString(), enumData.getValueSetURL());
        assertTrue(enumData.getDescription().isPresent());
        assertEquals("The ValueSet Description", enumData.getDescription().get());
        assertEquals(this.codingType, enumData.getCodingType());
        assertEquals("the/output/path", enumData.getOutputPath());
        assertThat(enumData.getEnumConstants()).containsOnly(enumConstant);
    }

    @Test
    void test_Generate_MustReportError_ForUnavailableResource()
            throws URISyntaxException, AmbiguousResourceURIException {

        final var valueSetURI = new URI("http://the.value.set");

        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

        final var globalConfig = mock(ProcessConfiguration.class);
        when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.empty());
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
                .thenReturn(Optional.empty());

        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetURI)).thenReturn(Optional.of(enumName));

        final var result = this.generator.generate(globalConfig, this.dependencyGraph);
        assertThat(result).as("fail/pass result of generator call").isFalse();
    }

    @Test
    void test_Generate_MustReportError_ForFhirVersionMismatch()
            throws URISyntaxException, AmbiguousResourceURIException {

        final var valueSetURI = new URI("http://the.value.set");

        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

        final var globalConfig = mock(ProcessConfiguration.class);
        when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R5);
        when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

        final var valueSetResource = mock(IBaseResource.class);
        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
                .thenReturn(Optional.of(valueSetResource));
        when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetURI)).thenReturn(Optional.of(enumName));

        final var result = this.generator.generate(globalConfig, this.dependencyGraph);
        assertThat(result).as("fail/pass result of generator call").isFalse();
    }

    @Test
    void test_Generate_MustReportError_ForAmbiguousResource() throws URISyntaxException, AmbiguousResourceURIException {

        final var valueSetURI = new URI("http://the.value.set");

        final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
        when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

        final var globalConfig = mock(ProcessConfiguration.class);
        when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R5);
        when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

        when(this.packageRegistry.getUniqueResource(valueSetURI)).thenThrow(AmbiguousResourceURIException.class);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
                .thenThrow(AmbiguousResourceURIException.class);

        final var enumName = mock(ClassName.class);
        when(this.generatedTypeNameRegistry.getEnumName(valueSetURI)).thenReturn(Optional.of(enumName));

        final var result = this.generator.generate(globalConfig, this.dependencyGraph);
        assertThat(result).as("fail/pass result of generator call").isFalse();
    }
}
