package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR4B_getCode_1_SUTest {

    /**
     * Tests {@link ConceptReferenceComponentAccessorR4B#getCode()}.
     *
     * <p>The accessor is used as a collaborator-free unit: the code accessor is expected to
     * deliver the code of the referenced concept as an {@link Optional} - a present value as
     * soon as a code is available and an empty {@link Optional} otherwise (no {@code null}
     * is ever returned).</p>
     */
    @Test
    public void testGetCode() {
        final ConceptReferenceComponentAccessorR4B accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR4B.class);

        // --- case 1: a code is available -------------------------------------------
        final String expectedCode = "http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null.", code);
        assertTrue("getCode() should be present when a code is set.", code.isPresent());
        assertThat("The delivered code does not match the expected one.",
                code.get(), Matchers.equalTo(expectedCode));

        // --- case 2: no code is available ------------------------------------------
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        final Optional<String> emptyCode = accessor.getCode();

        assertNotNull("getCode() must never return null.", emptyCode);
        assertFalse("getCode() should be empty when no code is set.", emptyCode.isPresent());
        assertThat("An empty Optional must not carry a value.",
                emptyCode, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
