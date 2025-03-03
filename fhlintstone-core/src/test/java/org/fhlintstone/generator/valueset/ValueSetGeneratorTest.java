package org.fhlintstone.generator.valueset;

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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.valueset.EnumConstant;
import org.fhlintstone.generator.valueset.EnumData;
import org.fhlintstone.generator.valueset.ICodeEmitter;
import org.fhlintstone.generator.valueset.IConstantGenerator;
import org.fhlintstone.generator.valueset.ValueSetGenerator;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.ValueSetEnumConfiguration;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

import ca.uhn.fhir.context.FhirVersionEnum;

class ValueSetGeneratorTest {

	@Mock
	IPackageRegistry packageRegistry;

	@Mock
	IAccessorProvider accessorProvider;

	@Mock
	IConstantGenerator constantGenerator;

	@Mock
	ICodeEmitter codeEmitter;

	MockitoSession mockito;

	@BeforeEach
	public void setup() {
		this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
	}

	@AfterEach
	public void tearDown() {
		this.mockito.finishMocking();
	}

	@Test
	void test_Generate_WithDefaultNamespace()
			throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
		when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.empty());
		when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
		when(globalConfig.getOutputPath()).thenReturn("the/output/path");
		when(globalConfig.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		final var valueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.of(valueSetResource));
		when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

		final var codingType = mock(ClassName.class);

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(codingType);

		final var enumConstant = mock(EnumConstant.class);
		final var enumConstants = ImmutableList.of(enumConstant);
		when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		final var generatedValueSetName = generator.generate(globalConfig, valueSetConfig);

		assertEquals("default.package.TheEnumName", generatedValueSetName.toString());

		final ArgumentCaptor<EnumData> enumDataCaptor = ArgumentCaptor.forClass(EnumData.class);
		verify(this.codeEmitter).generate(enumDataCaptor.capture());

		final EnumData enumData = enumDataCaptor.getValue();

		assertEquals(ClassName.get("default.package", "TheEnumName"), enumData.getClassName());
		assertEquals("TheValueSet", enumData.getValueSetName());
		assertEquals(valueSetURI.toString(), enumData.getValueSetURL());
		assertTrue(enumData.getDescription().isPresent());
		assertEquals("The ValueSet Description", enumData.getDescription().get());
		assertEquals(codingType, enumData.getCodingType());
		assertEquals("the/output/path", enumData.getOutputPath());
		assertSame(enumData.getEnumConstants(), enumConstants);
	}

	@Test
	void test_Generate_WithDifferentNamespace()
			throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
		when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("different.package"));
		when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
		when(globalConfig.getOutputPath()).thenReturn("the/output/path");
		when(globalConfig.getDefaultNamespace()).thenReturn(Optional.of("default.package"));
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		final var valueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.of(valueSetResource));
		when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

		final var codingType = mock(ClassName.class);

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(codingType);

		final var enumConstant = mock(EnumConstant.class);
		final var enumConstants = ImmutableList.of(enumConstant);
		when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		generator.generate(globalConfig, valueSetConfig);

		final ArgumentCaptor<EnumData> enumDataCaptor = ArgumentCaptor.forClass(EnumData.class);
		verify(this.codeEmitter).generate(enumDataCaptor.capture());

		final EnumData enumData = enumDataCaptor.getValue();

		final var generatedValueSetName = generator.generate(globalConfig, valueSetConfig);

		assertEquals("different.package.TheEnumName", generatedValueSetName.toString());

		assertEquals(ClassName.get("different.package", "TheEnumName"), enumData.getClassName());
		assertEquals("TheValueSet", enumData.getValueSetName());
		assertEquals(valueSetURI.toString(), enumData.getValueSetURL());
		assertTrue(enumData.getDescription().isPresent());
		assertEquals("The ValueSet Description", enumData.getDescription().get());
		assertEquals(codingType, enumData.getCodingType());
		assertEquals("the/output/path", enumData.getOutputPath());
		assertSame(enumData.getEnumConstants(), enumConstants);
	}

	@Test
	void test_Generate_MustThrowException_ForUnavailableResource()
			throws URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.empty());
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.empty());

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

	@Test
	void test_Generate_MustThrowException_ForFhirVersionMismatch()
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

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

	@Test
	void test_Generate_MustThrowException_ForAmbiguousResource()
			throws URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R5);
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenThrow(AmbiguousResourceURIException.class);
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenThrow(AmbiguousResourceURIException.class);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

	@Test
	void test_Generate_MustThrowException_ForMissingNamespace()
			throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
		when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.empty());
		when(valueSetConfig.getEnumName()).thenReturn("TheEnumName");

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
		when(globalConfig.getOutputPath()).thenReturn("the/output/path");
		when(globalConfig.getDefaultNamespace()).thenReturn(Optional.empty());
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		final var valueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.of(valueSetResource));
		when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

		final var codingType = mock(ClassName.class);

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(codingType);

		final var enumConstant = mock(EnumConstant.class);
		final var enumConstants = ImmutableList.of(enumConstant);
		when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

	@Test
	void test_Generate_MustThrowException_ForEmptyEnumName()
			throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
		when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("default.package"));
		when(valueSetConfig.getEnumName()).thenReturn("");

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
		when(globalConfig.getOutputPath()).thenReturn("the/output/path");
		when(globalConfig.getDefaultNamespace()).thenReturn(Optional.empty());
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		final var valueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.of(valueSetResource));
		when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

		final var codingType = mock(ClassName.class);

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(codingType);

		final var enumConstant = mock(EnumConstant.class);
		final var enumConstants = ImmutableList.of(enumConstant);
		when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

	@Test
	void test_Generate_MustThrowException_ForInvalidEnumName()
			throws GeneratorException, URISyntaxException, AmbiguousResourceURIException {

		final var valueSetURI = new URI("http://the.value.set");

		final var valueSetConfig = mock(ValueSetEnumConfiguration.class);
		when(valueSetConfig.getValueSet()).thenReturn(valueSetURI);
		when(valueSetConfig.getTargetNamespace()).thenReturn(Optional.of("default.package"));
		when(valueSetConfig.getEnumName()).thenReturn("Ju$t G%rb#ge!");

		final var globalConfig = mock(ProcessConfiguration.class);
		when(globalConfig.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
		when(globalConfig.getOutputPath()).thenReturn("the/output/path");
		when(globalConfig.getDefaultNamespace()).thenReturn(Optional.empty());
		when(globalConfig.getValueSetEnums()).thenReturn(ImmutableList.of(valueSetConfig));

		final var valueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(valueSetURI)).thenReturn(Optional.of(valueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, valueSetURI))
			.thenReturn(Optional.of(valueSetResource));
		when(valueSetResource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);

		final var codingType = mock(ClassName.class);

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(this.accessorProvider.provideValueSetAccessor(valueSetResource)).thenReturn(valueSetAccessor);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of(valueSetURI.toString()));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(codingType);

		final var enumConstant = mock(EnumConstant.class);
		final var enumConstants = ImmutableList.of(enumConstant);
		when(this.constantGenerator.generateEnumConstants(valueSetAccessor)).thenReturn(enumConstants);

		final var generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.constantGenerator,
				this.codeEmitter);
		assertThrows(GeneratorException.class, () -> generator.generate(globalConfig, valueSetConfig));
	}

}
