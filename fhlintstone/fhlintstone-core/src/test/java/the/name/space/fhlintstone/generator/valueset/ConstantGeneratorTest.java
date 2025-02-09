package the.name.space.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.Optional;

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

import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.codesystem.IConceptDefinitionComponentAccessor;
import the.name.space.fhlintstone.accessors.valueset.IConceptReferenceComponentAccessor;
import the.name.space.fhlintstone.accessors.valueset.IConceptSetComponentAccessor;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.accessors.valueset.IValueSetComposeComponentAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;

class ConstantGeneratorTest {

	@Mock
	private IPackageRegistry packageRegistry;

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

		final var conceptDefinitionComponent1 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent1.getCode()).thenReturn(Optional.of("one"));
		when(conceptDefinitionComponent1.getDisplay()).thenReturn(Optional.of("The Number One"));

		final var conceptDefinitionComponent2 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent2.getCode()).thenReturn(Optional.of("two"));
		when(conceptDefinitionComponent2.getDisplay()).thenReturn(Optional.of("The Number Two"));

		final var conceptDefinitionComponent3 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent3.getCode()).thenReturn(Optional.of("three"));
		when(conceptDefinitionComponent3.getDisplay()).thenReturn(Optional.of("The Number Three"));

		final var conceptDefinitionComponent4 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent4.getCode()).thenReturn(Optional.of("four"));
		when(conceptDefinitionComponent4.getDisplay()).thenReturn(Optional.of("The Number Four"));

		final var conceptDefinitionComponent5 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent5.getCode()).thenReturn(Optional.of("five"));
		when(conceptDefinitionComponent5.getDisplay()).thenReturn(Optional.of("The Number Five"));

		final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
		when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
		when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
		when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
		when(codeSystemAccessor.getConcept())
			.thenReturn(ImmutableList
				.of(conceptDefinitionComponent1, conceptDefinitionComponent2, conceptDefinitionComponent3,
						conceptDefinitionComponent4, conceptDefinitionComponent5));

		final var concept1 = mock(IConceptReferenceComponentAccessor.class);
		when(concept1.getCode()).thenReturn(Optional.of("one"));
		when(concept1.getDisplay()).thenReturn(Optional.of("The Number One"));

		final var concept2 = mock(IConceptReferenceComponentAccessor.class);
		when(concept2.getCode()).thenReturn(Optional.of("two"));
		when(concept2.getDisplay()).thenReturn(Optional.of("The Number Two"));

		final var concept3 = mock(IConceptReferenceComponentAccessor.class);
		when(concept3.getCode()).thenReturn(Optional.of("three"));
		when(concept3.getDisplay()).thenReturn(Optional.of("The Number Three"));

		final var includeConceptSetComponent1 = mock(IConceptSetComponentAccessor.class);
		when(includeConceptSetComponent1.getSystem()).thenReturn(Optional.of("http://the.code.system"));
		when(includeConceptSetComponent1.getValueSet()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getFilter()).thenReturn(ImmutableList.of());
		when(includeConceptSetComponent1.getConcept()).thenReturn(ImmutableList.of(concept1, concept2, concept3));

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
		when(accessor.loadCodeSystem(codeSystemResource)).thenReturn(codeSystemAccessor);

		final var generator = new ConstantGenerator(this.packageRegistry);
		final var constants = generator.generateEnumConstants(accessor);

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

		final var conceptDefinitionComponent1 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent1.getCode()).thenReturn(Optional.of("one"));
		when(conceptDefinitionComponent1.getDisplay()).thenReturn(Optional.of("The Number One"));

		final var conceptDefinitionComponent2 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent2.getCode()).thenReturn(Optional.of("two"));
		when(conceptDefinitionComponent2.getDisplay()).thenReturn(Optional.of("The Number Two"));

		final var conceptDefinitionComponent3 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent3.getCode()).thenReturn(Optional.of("three"));
		when(conceptDefinitionComponent3.getDisplay()).thenReturn(Optional.of("The Number Three"));

		final var conceptDefinitionComponent4 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent4.getCode()).thenReturn(Optional.of("four"));
		when(conceptDefinitionComponent4.getDisplay()).thenReturn(Optional.of("The Number Four"));

		final var conceptDefinitionComponent5 = mock(IConceptDefinitionComponentAccessor.class);
		when(conceptDefinitionComponent5.getCode()).thenReturn(Optional.of("five"));
		when(conceptDefinitionComponent5.getDisplay()).thenReturn(Optional.of("The Number Five"));

		final var codeSystemAccessor = mock(ICodeSystemAccessor.class);
		when(codeSystemAccessor.getName()).thenReturn(Optional.of("TheCodeSystem"));
		when(codeSystemAccessor.getUrl()).thenReturn(Optional.of(codeSystemURI.toString()));
		when(codeSystemAccessor.getDescription()).thenReturn(Optional.of("The CodeSystem Description"));
		when(codeSystemAccessor.getConcept())
			.thenReturn(ImmutableList
				.of(conceptDefinitionComponent1, conceptDefinitionComponent2, conceptDefinitionComponent3,
						conceptDefinitionComponent4, conceptDefinitionComponent5));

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
		when(accessor.loadCodeSystem(codeSystemResource)).thenReturn(codeSystemAccessor);

		final var generator = new ConstantGenerator(this.packageRegistry);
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

}
