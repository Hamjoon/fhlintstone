package the.name.space.fhlintstone.generator.valueset;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class ValueSetGeneratorTest {

	@Test
	@Disabled("Test needs to be written")
	void test() {
		fail("Not yet implemented");

		// TODO incorporate some of the following tests


		//		// TODO Test include from valueset only (1..n)
		//		// valueSet(s) only: Codes are 'selected' for inclusion if they are in all the referenced value sets
		//
		//		@Test
		//		void test_GetEnumConstants_FromCodeSystem_WithoutSelection() throws URISyntaxException, AmbiguousResourceURIException {
		//			final var concept1 = mock(ConceptDefinitionComponent.class);
		//			when(concept1.hasCode()).thenReturn(true);
		//			when(concept1.getCode()).thenReturn("c1");
		//			when(concept1.hasDisplay()).thenReturn(true);
		//			when(concept1.getDisplay()).thenReturn("Disp 1");
		//
		//			final var concept2 = mock(ConceptDefinitionComponent.class);
		//			when(concept2.hasCode()).thenReturn(true);
		//			when(concept2.getCode()).thenReturn("c2");
		//			when(concept2.hasDisplay()).thenReturn(false);
		//
		//			final String codeSystemURL = "http://the.code.system";
		//			final var codeSystem = mock(CodeSystem.class);
		//			when(codeSystem.getConcept()).thenReturn(List.of(concept1, concept2));
		//			when(codeSystem.getUrl()).thenReturn(codeSystemURL);
		//
		//			when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(codeSystemURL))).thenReturn(Optional.of(codeSystem));
		//
		//			final var include = mock(ConceptSetComponent.class);
		//			when(include.hasSystem()).thenReturn(true);
		//			when(include.getSystem()).thenReturn(codeSystemURL);
		//
		//			final var compose = mock(ValueSetComposeComponent.class);
		//			when(compose.hasInclude()).thenReturn(true);
		//			when(compose.getInclude()).thenReturn(List.of(include));
		//
		//			when(this.valueSet.hasCompose()).thenReturn(true);
		//			when(this.valueSet.getCompose()).thenReturn(compose);
		//
		//			final var accessor = new ValueSetAccessorR4B(this.packageRegistry, this.valueSet);
		//			final var constants = accessor.getEnumConstants();
		//			assertEquals(2, constants.size());
		//			for (final var constant: constants) {
		//				if (constant.getCode().equals("c1")) {
		//					assertEquals("C1", constant.getConstantName());
		//					assertEquals(codeSystemURL, constant.getSystem());
		//					final var display = constant.getDisplay();
		//					assertTrue(display.isPresent());
		//					assertEquals("Disp 1", display.get());
		//				} else if (constant.getCode().equals("c2")) {
		//					assertEquals("C2", constant.getConstantName());
		//					assertEquals(codeSystemURL, constant.getSystem());
		//					final var display = constant.getDisplay();
		//					assertFalse(display.isPresent());
		//				} else {
		//					fail(String.format("Unexpected constant code %s", constant.getCode()));
		//				}
		//			}
		//		}
		//
		//		@Test
		//		void test_GetEnumConstants_FromCodeSystem_WithConceptSelection() throws URISyntaxException, AmbiguousResourceURIException {
		//			final var concept1 = mock(ConceptDefinitionComponent.class);
		//			when(concept1.hasCode()).thenReturn(true);
		//			when(concept1.getCode()).thenReturn("c1");
		//			when(concept1.hasDisplay()).thenReturn(true);
		//			when(concept1.getDisplay()).thenReturn("Disp 1");
		//
		//			final var concept2 = mock(ConceptDefinitionComponent.class);
		//			when(concept2.hasCode()).thenReturn(true);
		//			when(concept2.getCode()).thenReturn("c2");
		//			when(concept2.hasDisplay()).thenReturn(false);
		//
		//			final var concept3 = mock(ConceptDefinitionComponent.class);
		//			when(concept3.hasCode()).thenReturn(true);
		//			when(concept3.getCode()).thenReturn("c3");
		//			when(concept3.hasDisplay()).thenReturn(true);
		//			when(concept3.getDisplay()).thenReturn("Disp 3");
		//
		//			final String codeSystemURL = "http://the.code.system";
		//			final var codeSystem = mock(CodeSystem.class);
		//			when(codeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
		//			when(codeSystem.getUrl()).thenReturn(codeSystemURL);
		//
		//			when(this.packageRegistry.getUniqueResource(FhirResourceType.CODE_SYSTEM, new URI(codeSystemURL))).thenReturn(Optional.of(codeSystem));
		//
		//			final var conceptRef1 = mock(ConceptReferenceComponent.class);
		//			when(conceptRef1.hasCode()).thenReturn(true);
		//			when(conceptRef1.getCode()).thenReturn("c1");
		//			when(conceptRef1.hasDisplay()).thenReturn(true);
		//			when(conceptRef1.getDisplay()).thenReturn("Disp 1");
		//
		//			final var conceptRef2 = mock(ConceptReferenceComponent.class);
		//			when(conceptRef2.hasCode()).thenReturn(true);
		//			when(conceptRef2.getCode()).thenReturn("c2");
		//			when(conceptRef2.hasDisplay()).thenReturn(false);
		//
		//			final var include = mock(ConceptSetComponent.class);
		//			when(include.hasSystem()).thenReturn(true);
		//			when(include.getSystem()).thenReturn(codeSystemURL);
		//			when(include.hasConcept()).thenReturn(true);
		//			when(include.getConcept()).thenReturn(List.of(conceptRef1, conceptRef2));
		//
		//			final var compose = mock(ValueSetComposeComponent.class);
		//			when(compose.hasInclude()).thenReturn(true);
		//			when(compose.getInclude()).thenReturn(List.of(include));
		//
		//			when(this.valueSet.hasCompose()).thenReturn(true);
		//			when(this.valueSet.getCompose()).thenReturn(compose);
		//
		//			final var accessor = new ValueSetAccessorR4B(this.packageRegistry, this.valueSet);
		//			final var constants = accessor.getEnumConstants();
		//			assertEquals(2, constants.size());
		//			for (final var constant: constants) {
		//				if (constant.getCode().equals("c1")) {
		//					assertEquals("C1", constant.getConstantName());
		//					assertEquals(codeSystemURL, constant.getSystem());
		//					final var display = constant.getDisplay();
		//					assertTrue(display.isPresent());
		//					assertEquals("Disp 1", display.get());
		//				} else if (constant.getCode().equals("c2")) {
		//					assertEquals("C2", constant.getConstantName());
		//					assertEquals(codeSystemURL, constant.getSystem());
		//					final var display = constant.getDisplay();
		//					assertFalse(display.isPresent());
		//				} else {
		//					fail(String.format("Unexpected constant code %s", constant.getCode()));
		//				}
		//			}
		//		}
		//
		//		// include from single code system only
		//		// - filter: Any codes meeting the filter criteria are selected
		//
		//		// include from both (single or multiple) valueset and (single) system
		//		// Codes are 'selected' for inclusion if they are selected by the code system selection
		//		// (after checking for concept and filter) and if they are in all the referenced value sets
		//		// - no concept or filter: All codes as above
		//		// - concept: Only the enumerated codes are selected
		//		// - filter: Any codes meeting the filter criteria are selected
		//
		//		// multiple includes - cumulative
		//
		//		// In addition to include rules, codes may be excluded. Rules for interpretation of exclude statements match
		//		// those for includes, but codes in the exclude statements are never in the value set
		//
		//		// Any compose.exclude SHALL be processed such that excluded codes are not found in the expansion
		//
		//		// Value sets may include abstract codes - that is, codes designated by the underlying code system as not for use
		//		// as a selectable concept in a particular context. These abstract codes are typically used as a grouping/searching
		//		// mechanism, and can be included either by enumerating them, or by using a filter.

	}

}
