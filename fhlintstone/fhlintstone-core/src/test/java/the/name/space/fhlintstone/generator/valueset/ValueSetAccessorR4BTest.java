package the.name.space.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;

class ValueSetAccessorR4bTest {

	@Mock
	private IPackageRegistry packageRegistry;

	@Mock
	private ValueSet valueSet;

	MockitoSession mockito;

	@BeforeEach
	public void setup() {
		this.mockito = Mockito.mockitoSession()
				.initMocks(this)
				.strictness(Strictness.LENIENT)
				.startMocking();
	}

	@AfterEach
	public void tearDown() {
		this.mockito.finishMocking();
	}

	@Test
	void test_GetValueSetName() {
		when(this.valueSet.getName()).thenReturn("SomeValueSet");
		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		assertEquals("SomeValueSet", accessor.getValueSetName());
	}

	@Test
	void test_GetValueSetUrl() {
		when(this.valueSet.getUrl()).thenReturn("http://foo.bar/baz");
		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		assertEquals("http://foo.bar/baz", accessor.getValueSetUrl());
	}

	@Test
	void test_GetValueSetDescription_WithDescriptionPresent() {
		when(this.valueSet.hasDescription()).thenReturn(true);
		when(this.valueSet.getDescription()).thenReturn("Lorem ipsum dolor");
		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		final var desc = accessor.getValueSetDescription();
		assertTrue(desc.isPresent());
		assertEquals("Lorem ipsum dolor", desc.get());
	}

	@Test
	void test_GetValueSetDescription_WithDescriptionAbsent() {
		when(this.valueSet.hasDescription()).thenReturn(false);
		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		final var desc = accessor.getValueSetDescription();
		assertFalse(desc.isPresent());
	}

	// TODO Test include from valueset only (1..n)
	// valueSet(s) only: Codes are 'selected' for inclusion if they are in all the referenced value sets

	@Test
	void test_GetEnumConstants_FromCodeSystem_WithoutSelection() throws URISyntaxException, AmbiguousResourceURIException {
		final var concept1 = mock(ConceptDefinitionComponent.class);
		when(concept1.hasCode()).thenReturn(true);
		when(concept1.getCode()).thenReturn("c1");
		when(concept1.hasDisplay()).thenReturn(true);
		when(concept1.getDisplay()).thenReturn("Disp 1");

		final var concept2 = mock(ConceptDefinitionComponent.class);
		when(concept2.hasCode()).thenReturn(true);
		when(concept2.getCode()).thenReturn("c2");
		when(concept2.hasDisplay()).thenReturn(false);

		final String codeSystemURL = "http://the.code.system";
		final var codeSystem = mock(CodeSystem.class);
		when(codeSystem.getConcept()).thenReturn(List.of(concept1, concept2));
		when(codeSystem.getUrl()).thenReturn(codeSystemURL);

		when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(codeSystemURL))).thenReturn(Optional.of(codeSystem));

		final var include = mock(ConceptSetComponent.class);
		when(include.hasSystem()).thenReturn(true);
		when(include.getSystem()).thenReturn(codeSystemURL);

		final var compose = mock(ValueSetComposeComponent.class);
		when(compose.hasInclude()).thenReturn(true);
		when(compose.getInclude()).thenReturn(List.of(include));

		when(this.valueSet.hasCompose()).thenReturn(true);
		when(this.valueSet.getCompose()).thenReturn(compose);

		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		final var constants = accessor.getEnumConstants();
		assertEquals(2, constants.size());
		for (final var constant: constants) {
			if (constant.getCode().equals("c1")) {
				assertEquals("C1", constant.getConstantName());
				assertEquals(codeSystemURL, constant.getSystem());
				final var display = constant.getDisplay();
				assertTrue(display.isPresent());
				assertEquals("Disp 1", display.get());
			} else if (constant.getCode().equals("c2")) {
				assertEquals("C2", constant.getConstantName());
				assertEquals(codeSystemURL, constant.getSystem());
				final var display = constant.getDisplay();
				assertFalse(display.isPresent());
			} else {
				fail(String.format("Unexpected constant code %s", constant.getCode()));
			}
		}
	}

	@Test
	void test_GetEnumConstants_FromCodeSystem_WithConceptSelection() throws URISyntaxException, AmbiguousResourceURIException {
		final var concept1 = mock(ConceptDefinitionComponent.class);
		when(concept1.hasCode()).thenReturn(true);
		when(concept1.getCode()).thenReturn("c1");
		when(concept1.hasDisplay()).thenReturn(true);
		when(concept1.getDisplay()).thenReturn("Disp 1");

		final var concept2 = mock(ConceptDefinitionComponent.class);
		when(concept2.hasCode()).thenReturn(true);
		when(concept2.getCode()).thenReturn("c2");
		when(concept2.hasDisplay()).thenReturn(false);

		final var concept3 = mock(ConceptDefinitionComponent.class);
		when(concept3.hasCode()).thenReturn(true);
		when(concept3.getCode()).thenReturn("c3");
		when(concept3.hasDisplay()).thenReturn(true);
		when(concept3.getDisplay()).thenReturn("Disp 3");

		final String codeSystemURL = "http://the.code.system";
		final var codeSystem = mock(CodeSystem.class);
		when(codeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
		when(codeSystem.getUrl()).thenReturn(codeSystemURL);

		when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(codeSystemURL))).thenReturn(Optional.of(codeSystem));

		final var conceptRef1 = mock(ConceptReferenceComponent.class);
		when(conceptRef1.hasCode()).thenReturn(true);
		when(conceptRef1.getCode()).thenReturn("c1");
		when(conceptRef1.hasDisplay()).thenReturn(true);
		when(conceptRef1.getDisplay()).thenReturn("Disp 1");

		final var conceptRef2 = mock(ConceptReferenceComponent.class);
		when(conceptRef2.hasCode()).thenReturn(true);
		when(conceptRef2.getCode()).thenReturn("c2");
		when(conceptRef2.hasDisplay()).thenReturn(false);

		final var include = mock(ConceptSetComponent.class);
		when(include.hasSystem()).thenReturn(true);
		when(include.getSystem()).thenReturn(codeSystemURL);
		when(include.hasConcept()).thenReturn(true);
		when(include.getConcept()).thenReturn(List.of(conceptRef1, conceptRef2));

		final var compose = mock(ValueSetComposeComponent.class);
		when(compose.hasInclude()).thenReturn(true);
		when(compose.getInclude()).thenReturn(List.of(include));

		when(this.valueSet.hasCompose()).thenReturn(true);
		when(this.valueSet.getCompose()).thenReturn(compose);

		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		final var constants = accessor.getEnumConstants();
		assertEquals(2, constants.size());
		for (final var constant: constants) {
			if (constant.getCode().equals("c1")) {
				assertEquals("C1", constant.getConstantName());
				assertEquals(codeSystemURL, constant.getSystem());
				final var display = constant.getDisplay();
				assertTrue(display.isPresent());
				assertEquals("Disp 1", display.get());
			} else if (constant.getCode().equals("c2")) {
				assertEquals("C2", constant.getConstantName());
				assertEquals(codeSystemURL, constant.getSystem());
				final var display = constant.getDisplay();
				assertFalse(display.isPresent());
			} else {
				fail(String.format("Unexpected constant code %s", constant.getCode()));
			}
		}
	}

	// include from single code system only
	// - filter: Any codes meeting the filter criteria are selected

	// include from both (single or multiple) valueset and (single) system
	// Codes are 'selected' for inclusion if they are selected by the code system selection
	// (after checking for concept and filter) and if they are in all the referenced value sets
	// - no concept or filter: All codes as above
	// - concept: Only the enumerated codes are selected
	// - filter: Any codes meeting the filter criteria are selected

	// multiple includes - cumulative

	// In addition to include rules, codes may be excluded. Rules for interpretation of exclude statements match
	// those for includes, but codes in the exclude statements are never in the value set

	// Any compose.exclude SHALL be processed such that excluded codes are not found in the expansion

	// Value sets may include abstract codes - that is, codes designated by the underlying code system as not for use
	// as a selectable concept in a particular context. These abstract codes are typically used as a grouping/searching
	// mechanism, and can be included either by enumerating them, or by using a filter.

	@Test
	void test_GetCodingType() {
		final var accessor = new ValueSetAccessorR4b(this.packageRegistry, this.valueSet);
		assertEquals(ClassName.get(Coding.class), accessor.getCodingType());
	}

}
