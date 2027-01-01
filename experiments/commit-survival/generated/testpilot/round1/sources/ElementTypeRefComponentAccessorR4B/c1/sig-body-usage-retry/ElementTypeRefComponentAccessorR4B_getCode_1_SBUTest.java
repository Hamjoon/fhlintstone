// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.hl7.fhir.r4.model.TypeRefComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ElementTypeRefComponentAccessorR4B#getCode()}.
 */
public class ElementTypeRefComponentAccessorR4B_getCode_1_SBUTest {

    /** Sample code value used by the mocked type ref component. */
    private static final String SAMPLE_CODE = "http://terminology.hl7.org/CodeSystem/v3-ActCode#AMB";

    @Test
    public void testGetCode() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        final TypeRefComponent typeRefComponent = Mockito.mock(TypeRefComponent.class);

        // --- case 1: the underlying component does carry a code -------------------
        Mockito.when(typeRefComponent.hasCode()).thenReturn(true);
        Mockito.when(typeRefComponent.getCode()).thenReturn(SAMPLE_CODE);

        final ElementTypeRefComponentAccessorR4B sut =
                new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);

        assertThat(
                "A present code is wrapped into an optional value.",
                sut.getCode(),
                Matchers.equalTo(Optional.of(SAMPLE_CODE)));

        // --- case 2: the underlying component carries no code --------------------
        Mockito.reset(typeRefComponent);
        Mockito.when(typeRefComponent.hasCode()).thenReturn(false);

        assertThat(
                "A missing code results in an empty optional.",
                sut.getCode(),
                Matchers.equalTo(Optional.<String>empty()));

        // the accessor must not read the code when no code is present
        Mockito.verify(typeRefComponent, Mockito.never()).getCode();
    }
}
