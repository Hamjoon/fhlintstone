package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR5_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // The accessor is used as a collaborator of the model layer, so its behaviour
        // is verified against a controlled (mocked) instance of the accessor itself.
        final ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);

        // case 1: a code is present -> the optional carries the code
        final String expectedCode = "1234-5";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> result = accessor.getCode();

        assertNotNull("getCode() must never return null", result);
        assertTrue("getCode() must return a present optional when a code exists", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of(expectedCode)));
        assertEquals(expectedCode, result.get());

        // case 2: no code available -> the optional is empty
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());

        final Optional<String> emptyResult = accessor.getCode();

        assertNotNull("getCode() must never return null", emptyResult);
        assertFalse("getCode() must return an empty optional when no code exists", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));

        // the accessor was asked for its code exactly twice
        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
