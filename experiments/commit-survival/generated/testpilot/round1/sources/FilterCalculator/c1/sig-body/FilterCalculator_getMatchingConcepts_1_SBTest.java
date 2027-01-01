// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.valueset.FilterCalculator;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class FilterCalculator_getMatchingConcepts_1_SBTest {

    /**
     * Tests {@link FilterCalculator#getMatchingConcepts(String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor)}.
     *
     * <p>A filter component is only usable if all of its parts (operator, property and value) are present.
     * Here the operator is set to {@link FilterOperator#EQUAL}, while property and value stay unset, so the
     * calculator has to reject the incomplete filter with a {@link GeneratorException} that names the offending
     * value set. Because the validation happens before the code system concepts are flattened, the code system
     * accessor must not be touched at all.</p>
     */
    @Test
    public void testGetMatchingConcepts() throws GeneratorException {
        final var filterCalculator = new FilterCalculator();

        // given an incomplete filter: only the operator is provided, property and value are missing
        final var filterAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(filterAccessor.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));

        final var codeSystemAccessor = Mockito.mock(ICodeSystemAccessor.class);

        final var valueSetUrl = "http://example.org/fhir/ValueSet/test-value-set";

        // when the matching concepts are calculated
        final var thrown = assertThrows(GeneratorException.class,
                () -> filterCalculator.getMatchingConcepts(valueSetUrl, filterAccessor, codeSystemAccessor));

        // then the incomplete filter is reported as invalid, mentioning the value set it belongs to
        assertNotNull(thrown.getMessage());
        assertThat(thrown.getMessage(), Matchers.containsString("is invalid"));
        assertThat(thrown.getMessage(), Matchers.containsString(valueSetUrl));

        // and the code system was never evaluated, since the filter was rejected upfront
        Mockito.verifyNoInteractions(codeSystemAccessor);
    }
}
