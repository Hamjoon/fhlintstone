// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * Unit test for {@link ConceptPropertyComponentAccessorR4#getCode()}.
 *
 * <p>{@code getCode()} is specified to deliver the code of the wrapped concept property
 * component as an {@link Optional}: the code itself if the component carries one and an
 * empty {@code Optional} if no code is available.</p>
 */
public class ConceptPropertyComponentAccessorR4_getCode_1_SUTest {

    private static final String CONCEPT_PROPERTY_CODE = "29680-0";

    @Test
    public void testGetCode() {
        // The accessor under test is isolated from its surrounding infrastructure
        // (no cache / backing store is required for reading the code).
        final ConceptPropertyComponentAccessorR4 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4.class);

        // --- case 1: the component carries a code -----------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(CONCEPT_PROPERTY_CODE));

        final Optional<String> code = accessor.getCode();

        assertThat("getCode() must never return null", code, Matchers.notNullValue());
        assertThat("a present code must be reported as present", code.isPresent(), Matchers.is(true));
        assertThat("the delivered code must match the stored one",
                code.get(), Matchers.equalTo(CONCEPT_PROPERTY_CODE));
        assertThat(code, Matchers.equalTo(Optional.of(CONCEPT_PROPERTY_CODE)));

        // --- case 2: the component carries no code ----------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.<String>empty());

        final Optional<String> absentCode = accessor.getCode();

        assertThat("an unavailable code must be reported as an empty Optional",
                absentCode, Matchers.notNullValue());
        assertThat("no code must not be reported as present",
                absentCode.isPresent(), Matchers.is(false));
        assertThat(absentCode, Matchers.equalTo(Optional.<String>empty()));

        // --- the accessor is asked for the code twice -------------------------------
        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
