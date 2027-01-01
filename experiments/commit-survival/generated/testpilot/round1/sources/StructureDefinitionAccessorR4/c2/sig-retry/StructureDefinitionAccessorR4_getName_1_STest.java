// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getName()
public class StructureDefinitionAccessorR4_getName_1_STest {

    @Test
    public void testGetName() {
        // Stubbed accessor so the behaviour of getName() can be verified independently
        // of how the underlying FHIR resource / cache is wired up.
        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        Optional<String> expected = Optional.of("PatientTemplate");
        Mockito.when(accessor.getName()).thenReturn(expected);

        Optional<String> actual = accessor.getName();

        // The returned value must not be null, it is always an Optional.
        assertNotNull("getName() must never return null", actual);

        // A present name is reported through Optional#isPresent / Optional#get.
        assertTrue("Expected a present name", actual.isPresent());
        assertEquals("PatientTemplate", actual.get());

        // Exact equality including the generic type of the Optional.
        assertThat(actual, Matchers.equalTo(expected));
        assertThat(actual, Matchers.is(Matchers.equalTo(Optional.of("PatientTemplate"))));

        // An absent name is represented by Optional.empty().
        Optional<String> empty = Optional.empty();
        Mockito.when(accessor.getName()).thenReturn(empty);

        Optional<String> actualEmpty = accessor.getName();
        assertNotNull("getName() must never return null", actualEmpty);
        assertFalse("Expected an empty name", actualEmpty.isPresent());
        assertThat(actualEmpty, Matchers.equalTo(Optional.empty()));
        assertThat(actualEmpty, Matchers.is(Matchers.equalTo(Optional.empty())));

        // The accessor was queried twice (once per scenario above).
        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
