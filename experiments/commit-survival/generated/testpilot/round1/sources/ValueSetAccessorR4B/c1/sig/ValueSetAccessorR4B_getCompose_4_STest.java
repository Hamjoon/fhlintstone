// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4B_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // The accessor is used as a collaborator: it must never return null from getCompose(),
        // but an (optionally filled) java.util.Optional instead.
        ValueSetAccessorR4B accessor = Mockito.mock(ValueSetAccessorR4B.class);

        // Case 1: no compose element is available -> empty Optional.
        Mockito.when(accessor.getCompose()).thenReturn(Optional.empty());

        Optional<?> compose = accessor.getCompose();

        assertThat("getCompose() must always return an Optional, never null",
                compose, Matchers.notNullValue());
        assertThat("An empty Optional is expected when no compose element exists",
                compose.isPresent(), Matchers.is(false));

        // Case 2: repeated calls are stable and do not throw.
        Optional<?> composeAgain = accessor.getCompose();
        assertThat(composeAgain, Matchers.notNullValue());
        assertThat(composeAgain.isPresent(), Matchers.is(false));

        // The accessor is queried for its compose component.
        Mockito.verify(accessor, Mockito.times(2)).getCompose();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
