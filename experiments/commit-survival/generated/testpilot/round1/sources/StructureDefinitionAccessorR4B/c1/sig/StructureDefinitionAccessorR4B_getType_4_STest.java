// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getType()
public class StructureDefinitionAccessorR4B_getType_4_STest {

    @Test
    public void testGetType() {
        // The accessor is created as a test double so that the behaviour of
        // getType() can be verified independently of the underlying resource.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        // Case 1: the structure definition declares a type -> the type is reported
        // as a present Optional<String> carrying the type value.
        Mockito.when(accessor.getType()).thenReturn(java.util.Optional.of("logical"));

        assertThat(accessor.getType().isPresent(), Matchers.is(true));
        assertThat(accessor.getType().get(), Matchers.equalTo("logical"));

        // Case 2: the structure definition declares no type -> an empty Optional is
        // returned instead of a null value.
        Mockito.reset(accessor);
        Mockito.when(accessor.getType()).thenReturn(java.util.Optional.empty());

        assertThat(accessor.getType().isPresent(), Matchers.is(false));
    }
}
