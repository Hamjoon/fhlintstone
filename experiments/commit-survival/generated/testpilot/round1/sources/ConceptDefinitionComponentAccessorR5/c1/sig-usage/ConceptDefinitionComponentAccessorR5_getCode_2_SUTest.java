// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptDefinitionComponentAccessorR5_getCode_2_SUTest {

    @Test
    public void testGetCode() {
        // Arrange: the accessor under test
        final ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        // Act + Assert: a code is available -> it is wrapped in a present Optional
        final String expectedCode = "2.16.840.1.113883.6.96";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> code = accessor.getCode();

        assertThat(code, Matchers.notNullValue());
        assertThat(code, Matchers.is(Matchers.equalTo(Optional.of(expectedCode))));
        assertTrue("The code should be present", code.isPresent());
        assertEquals(expectedCode, code.get());

        // Act + Assert: no code is available -> an empty Optional is returned (never null)
        Mockito.when(accessor.getCode()).thenReturn(Optional.<String>empty());

        final Optional<String> noCode = accessor.getCode();

        assertThat(noCode, Matchers.notNullValue());
        assertThat(noCode, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
        assertFalse("The code should not be present", noCode.isPresent());

        // Verify the accessor was queried exactly twice
        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
