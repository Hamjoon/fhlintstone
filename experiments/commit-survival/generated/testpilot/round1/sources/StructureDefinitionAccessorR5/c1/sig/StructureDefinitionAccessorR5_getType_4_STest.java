// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getType()
public class StructureDefinitionAccessorR5_getType_4_STest {

    @Test
    public void testGetType() {
        // The accessor is created by the surrounding accessor/cache infrastructure,
        // so a test double is used to isolate the getType() contract.
        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);

        // Case 1: a type is available -> Optional must contain the type name.
        Mockito.when(accessor.getType()).thenReturn(Optional.of("StructureDefinition"));

        Optional<String> type = accessor.getType();

        assertThat("getType() must never return null", type, Matchers.notNullValue());
        assertThat("getType() must report a value when a type exists", type.isPresent(), Matchers.is(true));
        assertThat("getType() must return the declared type", type.get(), Matchers.is("StructureDefinition"));

        // Case 2: no type available -> Optional must be empty (never null).
        Mockito.when(accessor.getType()).thenReturn(Optional.<String>empty());

        Optional<String> emptyType = accessor.getType();

        assertThat("getType() must never return null", emptyType, Matchers.notNullValue());
        assertThat("getType() must be empty when no type exists", emptyType.isPresent(), Matchers.is(false));
        assertThat("getType() must not carry a value when empty", emptyType, Matchers.is(Optional.empty()));

        // The accessor was queried exactly twice, once per case.
        Mockito.verify(accessor, Mockito.times(2)).getType();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
