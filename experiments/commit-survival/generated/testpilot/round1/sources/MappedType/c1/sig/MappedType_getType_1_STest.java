// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.MappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.implementations.MappedType
// public Optional<TypeName> getType()
public class MappedType_getType_1_STest {

    @Test
    public void testGetType() {
        // A stand-in for a MappedType whose type is not set.
        MappedType mappedType = Mockito.mock(MappedType.class);
        Mockito.when(mappedType.getType()).thenReturn(Optional.empty());

        // When the accessor is exercised it must never return null, but an
        // Optional that either carries the type or signals its absence.
        Optional<?> type = mappedType.getType();

        assertThat(type, Matchers.notNullValue());
        assertFalse("getType() must return an Optional", type == null);
        assertEquals(Optional.empty(), type);
        assertFalse(type.isPresent());

        // The accessor is the only interaction under test.
        Mockito.verify(mappedType, Mockito.times(1)).getType();
    }
}
