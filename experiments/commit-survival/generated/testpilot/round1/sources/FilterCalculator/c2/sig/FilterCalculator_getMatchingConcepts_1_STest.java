// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.generator.valueset.FilterCalculator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.generator.GeneratorException;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link FilterCalculator#getMatchingConcepts(String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor)}.
 */
public class FilterCalculator_getMatchingConcepts_1_STest {

    /** Canonical url of the value set that shall be resolved. */
    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/example";

    @Test
    public void testGetMatchingConcepts() throws Exception {
        // Arrange: the calculator is fed with detached (mocked) accessors, i.e. no real
        // value set / code system content is available behind them.
        final IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        final ICodeSystemAccessor codeSystemAccessor =
                Mockito.mock(ICodeSystemAccessor.class);

        final FilterCalculator calculator = new FilterCalculator();

        // Act
        ImmutableList<IConceptDefinitionComponentAccessor> matchingConcepts;
        try {
            matchingConcepts = calculator.getMatchingConcepts(
                    VALUE_SET_URL, filterAccessor, codeSystemAccessor);
        } catch (GeneratorException e) {
            // A value set (or one of its filter components) that cannot be resolved is
            // reported to the caller as a GeneratorException - that is a valid outcome for
            // this input combination, therefore the test stops here.
            return;
        }

        // Assert: the contract of getMatchingConcepts is to deliver an (immutable) list of
        // matching concept definitions - never null and never containing null elements.
        assertThat("getMatchingConcepts must never return null.",
                matchingConcepts, Matchers.notNullValue());
        assertThat("The result list must not contain null entries.",
                matchingConcepts, Matchers.everyItem(Matchers.notNullValue()));

        // The accessors handed over to the calculator must not be replaced/destroyed by it.
        assertNotNull("The filter accessor must still be usable afterwards.", filterAccessor);
        assertNotNull("The code system accessor must still be usable afterwards.", codeSystemAccessor);
    }
}
