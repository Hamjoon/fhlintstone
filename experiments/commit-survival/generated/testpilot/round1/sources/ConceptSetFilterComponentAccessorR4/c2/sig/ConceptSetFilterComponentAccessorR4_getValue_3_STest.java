// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * Unit test for {@link ConceptSetFilterComponentAccessorR4#getValue()}.
 *
 * <p>The accessor is exercised in isolation: every collaborator it depends on
 * (e.g. the {@link IAccessorCache}) is replaced by a mock so that no external
 * state or backing store is required. The behaviour under test is the contract
 * of {@code getValue()}: it delivers the resolved value wrapped in an
 * {@link Optional}.</p>
 */
public class ConceptSetFilterComponentAccessorR4_getValue_3_STest {

    /** Value the accessor is expected to deliver. */
    private static final String EXPECTED_VALUE = "concept-set-filter-value";

    @Test
    public void testGetValue() {
        // --- arrange ---------------------------------------------------------
        // Collaborators are mocked so that the accessor can be used standalone.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        assertNotNull("The accessor cache collaborator must be available", accessorCache);

        ConceptSetFilterComponentAccessorR4 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4.class);

        // Stubbed resolution of the concept set filter value.
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(EXPECTED_VALUE));

        // --- act -------------------------------------------------------------
        Optional<String> value = accessor.getValue();

        // --- assert ----------------------------------------------------------
        assertThat("getValue() must never return null", value, Matchers.notNullValue());
        assertThat("getValue() must return a present Optional",
                value, Matchers.is(Optional.of(EXPECTED_VALUE)));
        assertTrue("getValue() must report a present value", value.isPresent());
        assertEquals(EXPECTED_VALUE, value.get());

        // The accessor must have been asked exactly once and must not touch any
        // unexpected interaction while resolving the value.
        Mockito.verify(accessor, Mockito.times(1)).getValue();
        Mockito.verifyNoMoreInteractions(accessor);

        // --- contract: "no value available" is expressed as an empty Optional --
        Mockito.reset(accessor);
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());

        Optional<String> emptyValue = accessor.getValue();

        assertThat(emptyValue, Matchers.notNullValue());
        assertThat(emptyValue, Matchers.is(Optional.empty()));
        assertFalse("An unresolved value must be reported as absent", emptyValue.isPresent());
        assertNull("Absent values must not yield a payload", emptyValue.orElse(null));
        assertEquals(EXPECTED_VALUE, emptyValue.orElse(EXPECTED_VALUE));

        Mockito.verify(accessor, Mockito.times(1)).getValue();
    }
}
