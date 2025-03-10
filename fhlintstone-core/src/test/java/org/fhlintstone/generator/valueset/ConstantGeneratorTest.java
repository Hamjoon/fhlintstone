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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.Optional;

import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import org.fhlintstone.accessors.codesystem.IConceptDefinitionComponentAccessor;
import org.fhlintstone.accessors.valueset.ICanonicalTypeAccessor;
import org.fhlintstone.accessors.valueset.IConceptReferenceComponentAccessor;
import org.fhlintstone.accessors.valueset.IConceptSetComponentAccessor;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.accessors.valueset.IValueSetComposeComponentAccessor;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.FhirResourceType;
import org.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;

class ConstantGeneratorTest {

	@Mock
	IPackageRegistry packageRegistry;

	@Mock
	IAccessorProvider accessorProvider;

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
	void test_GenerateEnumConstants_IncludeOnly_WithSelectedCodes()
			throws GeneratorException, AmbiguousResourceURIException {

		final var codeSystemURI = URI.create("http://the.code.system");
		final var codeSystemResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
			.thenReturn(Optional.of(codeSystemResource));

		final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
		final var conceptDefinitionComponent2 = mockConceptDefinitionComponentAccessor("two", "The Number Two");
		final var conceptDefinitionComponent3 = mockConceptDefinitionComponentAccessor("three", "The Number Three");
		final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
		final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

		final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
		when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
		when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
		when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
		when(codeSystemAccessor.getConcept())
			.thenReturn(ImmutableList
				.of(conceptDefinitionComponent1, conceptDefinitionComponent2, conceptDefinitionComponent3,
						conceptDefinitionComponent4, conceptDefinitionComponent5));
		when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource)).thenReturn(codeSystemAccessor);

		final var conceptReferenceComponent1 = mockConceptReferenceComponent("one", "The Number One");
		final var conceptReferenceComponent2 = mockConceptReferenceComponent("two", "The Number Two");
		final var conceptReferenceComponent3 = mockConceptReferenceComponent("three", "The Number Three");

		final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
		when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
		when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getConcept())
			.thenReturn(ImmutableList
				.of(conceptReferenceComponent1, conceptReferenceComponent2, conceptReferenceComponent3));

		final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
		when(composeComponent.hasInclude()).thenReturn(true);
		when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
		when(composeComponent.hasExclude()).thenReturn(false);
		when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

		final var valueSetAccessor = mock(IValueSetAccessor.class);
		when(valueSetAccessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(valueSetAccessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
		when(valueSetAccessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(valueSetAccessor.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(valueSetAccessor.getCompose()).thenReturn(Optional.of(composeComponent));

		final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider);
		final var constants = generator.generateEnumConstants(valueSetAccessor);

		assertEquals(3, constants.size());

		final var constant1 = constants.stream().filter(c -> c.getCode().equals("one")).findAny();
		assertTrue(constant1.isPresent());
		assertEquals("ONE", constant1.get().getConstantName());
		assertEquals("http://the.code.system", constant1.get().getSystem());
		assertTrue(constant1.get().getDisplay().isPresent());
		assertEquals("The Number One", constant1.get().getDisplay().get());

		final var constant2 = constants.stream().filter(c -> c.getCode().equals("two")).findAny();
		assertTrue(constant2.isPresent());
		assertEquals("TWO", constant2.get().getConstantName());
		assertEquals("http://the.code.system", constant2.get().getSystem());
		assertTrue(constant2.get().getDisplay().isPresent());
		assertEquals("The Number Two", constant2.get().getDisplay().get());

		final var constant3 = constants.stream().filter(c -> c.getCode().equals("three")).findAny();
		assertTrue(constant3.isPresent());
		assertEquals("THREE", constant3.get().getConstantName());
		assertEquals("http://the.code.system", constant3.get().getSystem());
		assertTrue(constant3.get().getDisplay().isPresent());
		assertEquals("The Number Three", constant3.get().getDisplay().get());

	}

	@Test
	void test_GenerateEnumConstants_IncludeOnly_WithAllCodes()
			throws GeneratorException, AmbiguousResourceURIException {

		final var codeSystemURI = URI.create("http://the.code.system");
		final var codeSystemResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
			.thenReturn(Optional.of(codeSystemResource));

		final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
		final var conceptDefinitionComponent2 = mockConceptDefinitionComponentAccessor("two", "The Number Two");
		final var conceptDefinitionComponent3 = mockConceptDefinitionComponentAccessor("three", "The Number Three");
		final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
		final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

		final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
		when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
		when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
		when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
		when(codeSystemAccessor.getConcept())
			.thenReturn(ImmutableList
				.of(conceptDefinitionComponent1, conceptDefinitionComponent2, conceptDefinitionComponent3,
						conceptDefinitionComponent4, conceptDefinitionComponent5));
		when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource)).thenReturn(codeSystemAccessor);

		final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
		when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
		when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

		final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
		when(composeComponent.hasInclude()).thenReturn(true);
		when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
		when(composeComponent.hasExclude()).thenReturn(false);
		when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

		final var accessor = mock(IValueSetAccessor.class);
		when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
		when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		when(accessor.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(accessor.getCompose()).thenReturn(Optional.of(composeComponent));

		final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider);
		final var constants = generator.generateEnumConstants(accessor);

		assertEquals(5, constants.size());

		final var constant1 = constants.stream().filter(c -> c.getCode().equals("one")).findAny();
		assertTrue(constant1.isPresent());
		assertEquals("ONE", constant1.get().getConstantName());
		assertEquals("http://the.code.system", constant1.get().getSystem());
		assertTrue(constant1.get().getDisplay().isPresent());
		assertEquals("The Number One", constant1.get().getDisplay().get());

		final var constant2 = constants.stream().filter(c -> c.getCode().equals("two")).findAny();
		assertTrue(constant2.isPresent());
		assertEquals("TWO", constant2.get().getConstantName());
		assertEquals("http://the.code.system", constant2.get().getSystem());
		assertTrue(constant2.get().getDisplay().isPresent());
		assertEquals("The Number Two", constant2.get().getDisplay().get());

		final var constant3 = constants.stream().filter(c -> c.getCode().equals("three")).findAny();
		assertTrue(constant3.isPresent());
		assertEquals("THREE", constant3.get().getConstantName());
		assertEquals("http://the.code.system", constant3.get().getSystem());
		assertTrue(constant3.get().getDisplay().isPresent());
		assertEquals("The Number Three", constant3.get().getDisplay().get());

		final var constant4 = constants.stream().filter(c -> c.getCode().equals("four")).findAny();
		assertTrue(constant4.isPresent());
		assertEquals("FOUR", constant4.get().getConstantName());
		assertEquals("http://the.code.system", constant4.get().getSystem());
		assertTrue(constant4.get().getDisplay().isPresent());
		assertEquals("The Number Four", constant4.get().getDisplay().get());

		final var constant5 = constants.stream().filter(c -> c.getCode().equals("five")).findAny();
		assertTrue(constant5.isPresent());
		assertEquals("FIVE", constant5.get().getConstantName());
		assertEquals("http://the.code.system", constant5.get().getSystem());
		assertTrue(constant5.get().getDisplay().isPresent());
		assertEquals("The Number Five", constant5.get().getDisplay().get());

	}


	/*
	 * Testcase for when a ValueSet's include section only contains a reference to another ValueSet
	 */
	@Test
	void test_GenerateEnumConstants_IncludeOnly_WithOneValueSetReference()
			throws GeneratorException, AmbiguousResourceURIException {
		//SETUP
		//Set up the CodeSystem that is returned by the referenced ValueSet
		final var codeSystemURI = URI.create("http://the.code.system");
		final var codeSystemResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(codeSystemURI)).thenReturn(Optional.of(codeSystemResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, codeSystemURI))
				.thenReturn(Optional.of(codeSystemResource));

		final var conceptDefinitionComponent1 = mockConceptDefinitionComponentAccessor("one", "The Number One");
		final var conceptDefinitionComponent2 = mockConceptDefinitionComponentAccessor("two", "The Number Two");
		final var conceptDefinitionComponent3 = mockConceptDefinitionComponentAccessor("three", "The Number Three");
		final var conceptDefinitionComponent4 = mockConceptDefinitionComponentAccessor("four", "The Number Four");
		final var conceptDefinitionComponent5 = mockConceptDefinitionComponentAccessor("five", "The Number Five");

		final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
		when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
		when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
		when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
		when(codeSystemAccessor.getConcept())
				.thenReturn(ImmutableList
						.of(conceptDefinitionComponent1, conceptDefinitionComponent2, conceptDefinitionComponent3,
								conceptDefinitionComponent4, conceptDefinitionComponent5));
		when(this.accessorProvider.provideCodeSystemAccessor(codeSystemResource)).thenReturn(codeSystemAccessor);

		//Set up the Include and compose section of the referenced ValueSet
		final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
		when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
		when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of());

		final var composeComponent = mock(IValueSetComposeComponentAccessor.class);
		when(composeComponent.hasInclude()).thenReturn(true);
		when(composeComponent.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent1));
		when(composeComponent.hasExclude()).thenReturn(false);
		when(composeComponent.getExclude()).thenReturn(ImmutableList.of());

		//Set up the referenced ValueSet
		final var referencedValueSetUri = URI.create("http://the.referenced.value.set");
		final var referencedValueSetResource = mock(IBaseResource.class);
		when(this.packageRegistry.getUniqueResource(referencedValueSetUri)).thenReturn(Optional.of(referencedValueSetResource));
		when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, referencedValueSetUri))
				.thenReturn(Optional.of(referencedValueSetResource));
		final var referencedValueSetTypeAccessor = mock(ICanonicalTypeAccessor.class);
		when(referencedValueSetTypeAccessor.getValue()).thenReturn(Optional.of(referencedValueSetUri.toString()));

		final var referencedValueSetAccessor = mock(IValueSetAccessor.class);
		when(referencedValueSetAccessor.getName()).thenReturn(Optional.of("ReferencedValueSet"));
		when(referencedValueSetAccessor.getUrl()).thenReturn(Optional.of(referencedValueSetUri.toString()));
		when(referencedValueSetAccessor.getDescription()).thenReturn(Optional.of("The ReferencedValueSet Description"));
		//when(referencedValueSetAccessor.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(referencedValueSetAccessor.getCompose()).thenReturn(Optional.of(composeComponent));
		when(this.accessorProvider.provideValueSetAccessor(referencedValueSetResource)).thenReturn(referencedValueSetAccessor);

		//Set up the Include and compose section of the base ValueSet
		final var includeConceptSetComponent2 = mock(IConceptSetComponentAccessor.class);
		when(includeConceptSetComponent2.getSystem()).thenReturn(Optional.empty());
		when(includeConceptSetComponent2.getValueSet()).thenReturn(ImmutableList.of(referencedValueSetTypeAccessor));
		when(includeConceptSetComponent2.getFilter()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent2.getConcept()).thenReturn(ImmutableList.of());

		final var composeComponent2 = mock(IValueSetComposeComponentAccessor.class);
		when(composeComponent2.hasInclude()).thenReturn(true);
		when(composeComponent2.getInclude()).thenReturn(ImmutableList.of(includeConceptSetComponent2));
		when(composeComponent2.hasExclude()).thenReturn(false);
		when(composeComponent2.getExclude()).thenReturn(ImmutableList.of());

		//Set up the base ValueSet
		final var accessor = mock(IValueSetAccessor.class);
		when(accessor.getName()).thenReturn(Optional.of("TheValueSet"));
		when(accessor.getUrl()).thenReturn(Optional.of("http://the.value.set"));
		when(accessor.getDescription()).thenReturn(Optional.of("The ValueSet Description"));
		//when(accessor.getCodingType()).thenReturn(ClassName.get(Coding.class));
		when(accessor.getCompose()).thenReturn(Optional.of(composeComponent2));

		//TEST
		final var generator = new ConstantGenerator(this.packageRegistry, this.accessorProvider);
		final var constants = generator.generateEnumConstants(accessor);

		//VERIFY
		assertEquals(5, constants.size());

		final var constant1 = constants.stream().filter(c -> c.getCode().equals("one")).findAny();
		assertTrue(constant1.isPresent());
		assertEquals("ONE", constant1.get().getConstantName());
		assertEquals("http://the.code.system", constant1.get().getSystem());
		assertTrue(constant1.get().getDisplay().isPresent());
		assertEquals("The Number One", constant1.get().getDisplay().get());

		final var constant2 = constants.stream().filter(c -> c.getCode().equals("two")).findAny();
		assertTrue(constant2.isPresent());
		assertEquals("TWO", constant2.get().getConstantName());
		assertEquals("http://the.code.system", constant2.get().getSystem());
		assertTrue(constant2.get().getDisplay().isPresent());
		assertEquals("The Number Two", constant2.get().getDisplay().get());

		final var constant3 = constants.stream().filter(c -> c.getCode().equals("three")).findAny();
		assertTrue(constant3.isPresent());
		assertEquals("THREE", constant3.get().getConstantName());
		assertEquals("http://the.code.system", constant3.get().getSystem());
		assertTrue(constant3.get().getDisplay().isPresent());
		assertEquals("The Number Three", constant3.get().getDisplay().get());

		final var constant4 = constants.stream().filter(c -> c.getCode().equals("four")).findAny();
		assertTrue(constant4.isPresent());
		assertEquals("FOUR", constant4.get().getConstantName());
		assertEquals("http://the.code.system", constant4.get().getSystem());
		assertTrue(constant4.get().getDisplay().isPresent());
		assertEquals("The Number Four", constant4.get().getDisplay().get());

		final var constant5 = constants.stream().filter(c -> c.getCode().equals("five")).findAny();
		assertTrue(constant5.isPresent());
		assertEquals("FIVE", constant5.get().getConstantName());
		assertEquals("http://the.code.system", constant5.get().getSystem());
		assertTrue(constant5.get().getDisplay().isPresent());
		assertEquals("The Number Five", constant5.get().getDisplay().get());
	}

	@Test
	void test_GenerateEnumConstants_IncludeOnly_WithMultipleValueSetReferences()
			throws GeneratorException, AmbiguousResourceURIException {

	}

	@Test
	void test_GenerateEnumConstants_IncludeOnly_WithCodeSystemAndValueSetReference()
			throws GeneratorException, AmbiguousResourceURIException {

	}

	//TODO: More Tests: Multiple Includes, Include + Exclude

	private IConceptDefinitionComponentAccessor mockConceptDefinitionComponentAccessor(String code, String display) {
		final var conceptDefinitionComponent1 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent1.getCode()).thenReturn(Optional.of(code));
		when(conceptDefinitionComponent1.getDisplay()).thenReturn(Optional.of(display));
		return conceptDefinitionComponent1;
	}

	private IConceptReferenceComponentAccessor mockConceptReferenceComponent(String code, String display) {
		final var conceptReferenceComponent1 = mock(IConceptReferenceComponentAccessor.class);
		when(conceptReferenceComponent1.getCode()).thenReturn(Optional.of(code));
		when(conceptReferenceComponent1.getDisplay()).thenReturn(Optional.of(display));
		return conceptReferenceComponent1;
	}
}
