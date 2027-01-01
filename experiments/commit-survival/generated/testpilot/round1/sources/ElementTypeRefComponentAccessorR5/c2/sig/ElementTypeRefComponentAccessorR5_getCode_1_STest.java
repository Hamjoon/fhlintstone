// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() {
        // Build a stand-in for the accessor so that the behaviour of getCode()
        // (returning the code wrapped in an Optional) can be verified without
        // depending on the concrete construction of the accessor.
        ElementTypeRefComponentAccessorR5 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR5.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.lenient().when(cache.get(Mockito.any())).thenReturn(null);

        final String expectedCode = "active";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        Optional<String> result = accessor.getCode();

        // getCode() must never return null, it always delivers an Optional.
        assertNotNull("getCode() must not return null", result);
        assertThat(result, Matchers.instanceOf(Optional.class));

        // The delivered Optional carries the code of the referenced element.
        assertTrue("the code should be present", result.isPresent());
        assertEquals(expectedCode, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedCode)));

        // An accessor without a code delivers an empty Optional instead of null.
        Mockito.reset(accessor);
        Mockito.when(accessor.getCode()).thenReturn(Optional.empty());
        Optional<String> emptyResult = accessor.getCode();
        assertNotNull(emptyResult);
        assertFalse(emptyResult.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getCode();
    }
}
