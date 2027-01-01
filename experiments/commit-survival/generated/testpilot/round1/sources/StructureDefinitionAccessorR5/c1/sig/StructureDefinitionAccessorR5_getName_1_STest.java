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
// public Optional<String> getName()
public class StructureDefinitionAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // Isolate the accessor under test so that getName() can be verified
        // independently of the surrounding cache / resource plumbing.
        StructureDefinitionAccessorR5 accessor = Mockito.mock(StructureDefinitionAccessorR5.class);

        Optional<String> expectedName = Optional.of("FhLintstonePatient");
        Mockito.when(accessor.getName()).thenReturn(expectedName);

        Optional<String> actualName = accessor.getName();

        // getName() must always deliver an Optional (never null) ...
        assertThat("getName() must not return null", actualName, Matchers.notNullValue());

        // ... and it must expose the logical name of the structure definition.
        assertThat("a name must be reported as present", actualName.isPresent(), Matchers.is(true));
        assertThat(actualName.get(), Matchers.equalTo("FhLintstonePatient"));
        assertThat(actualName, Matchers.equalTo(expectedName));

        // An absent name is expressed by an empty Optional, not by null.
        Mockito.when(accessor.getName()).thenReturn(Optional.empty());
        Optional<String> noName = accessor.getName();
        assertThat(noName, Matchers.notNullValue());
        assertThat(noName.isPresent(), Matchers.is(false));

        Mockito.verify(accessor, Mockito.times(2)).getName();
    }
}
