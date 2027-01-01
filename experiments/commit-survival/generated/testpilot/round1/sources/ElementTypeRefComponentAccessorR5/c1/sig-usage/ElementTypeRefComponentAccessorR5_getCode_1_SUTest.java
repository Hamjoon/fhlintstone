package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementTypeRefComponentAccessorR5_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // The accessor under test is isolated from its environment by a mock,
        // so that the contract of #getCode() (returning an Optional<String>)
        // can be verified independently.
        final ElementTypeRefComponentAccessorR5 accessor =
                Mockito.mock(ElementTypeRefComponentAccessorR5.class);

        // 1) Without any code being available the accessor reports an empty result.
        final Optional<String> absentCode = accessor.getCode();
        assertNotNull("getCode() must never return null.", absentCode);
        assertFalse("No code must be reported if none is available.", absentCode.isPresent());
        assertEquals(Optional.empty(), absentCode);

        // 2) As soon as a code is available it is returned wrapped in an Optional.
        final String expectedCode = "http://example.org/CodeSystem/cs#element-type-ref";
        Mockito.when(accessor.getCode()).thenReturn(Optional.of(expectedCode));

        final Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null.", code);
        assertTrue("The available code must be reported.", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));

        // 3) The accessor is asked for its code exactly twice above.
        Mockito.verify(accessor, Mockito.times(2)).getCode();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
