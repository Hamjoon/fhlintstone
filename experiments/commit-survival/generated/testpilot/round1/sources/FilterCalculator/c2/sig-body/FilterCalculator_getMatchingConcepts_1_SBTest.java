// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import java.util.Optional;

import de.fhlintstone.generator.valueset.FilterCalculator;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FilterCalculator_getMatchingConcepts_1_SBTest {

    private static final String VALUE_SET_URL = "http://example.org/ValueSet/TestValueSet";

    @Test
    public void testGetMatchingConcepts() throws GeneratorException {
        final var filterCalculator = new FilterCalculator();
        final var filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final var codeSystemAccessor = Mockito.mock(ICodeSystemAccessor.class);

        // Case 1: a completely empty filter component (no operator, no property, no value)
        // must be rejected with a GeneratorException instead of being evaluated.
        Mockito.when(filterAccessor.getOp()).thenReturn(Optional.empty());
        Mockito.when(filterAccessor.getProperty()).thenReturn(Optional.empty());
        Mockito.when(filterAccessor.getValue()).thenReturn(Optional.empty());

        final var exception = assertThrows(GeneratorException.class,
                () -> filterCalculator.getMatchingConcepts(VALUE_SET_URL, filterAccessor, codeSystemAccessor));
        assertThat(exception.getMessage(), Matchers.containsString("is invalid"));

        // Case 2: a known operator alone is not sufficient - the property is still missing.
        Mockito.when(filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        Mockito.when(filterAccessor.getProperty()).thenReturn(Optional.empty());
        Mockito.when(filterAccessor.getValue()).thenReturn(Optional.empty());

        final var exceptionWithoutProperty = assertThrows(GeneratorException.class,
                () -> filterCalculator.getMatchingConcepts(VALUE_SET_URL, filterAccessor, codeSystemAccessor));
        assertThat(exceptionWithoutProperty.getMessage(), Matchers.containsString("is invalid"));

        // Case 3: operator and property are present, but the value is missing.
        Mockito.when(filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.ISA));
        Mockito.when(filterAccessor.getProperty()).thenReturn(Mockito.mock(
                de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor.class));
        Mockito.when(filterAccessor.getValue()).thenReturn(Optional.empty());

        final var exceptionWithoutValue = assertThrows(GeneratorException.class,
                () -> filterCalculator.getMatchingConcepts(VALUE_SET_URL, filterAccessor, codeSystemAccessor));
        assertThat(exceptionWithoutValue.getMessage(), Matchers.containsString("is invalid"));

        // The code system is never touched while validating the filter component.
        Mockito.verifyNoInteractions(codeSystemAccessor);
    }
}
