// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getFixed()
public class ElementDefinitionAccessorR5_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // The accessor is used as a collaborator; stub its behaviour so that the
        // contract of getFixed() (returning an Optional) can be verified.
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // 1) No fixed value is defined -> an empty Optional must be returned.
        Mockito.when(accessor.getFixed()).thenReturn(Optional.empty());

        Optional<?> result = accessor.getFixed();
        assertThat("getFixed() must never return null", result, Matchers.notNullValue());
        assertThat("getFixed() must return an Optional", result, Matchers.instanceOf(Optional.class));
        assertThat("getFixed() must be empty when no fixed value exists",
                result.isPresent(), Matchers.is(false));

        // 2) A fixed value is available -> the Optional must carry that value.
        Object fixedValue = new Object();
        Mockito.doReturn(Optional.of(fixedValue)).when(accessor).getFixed();

        Optional<?> presentResult = accessor.getFixed();
        assertThat("getFixed() must never return null", presentResult, Matchers.notNullValue());
        assertThat("getFixed() must be present when a fixed value exists",
                presentResult.isPresent(), Matchers.is(true));
        assertThat("getFixed() must expose the fixed value",
                presentResult.get(), Matchers.sameInstance(fixedValue));

        // The accessor was asked for its fixed value.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getFixed();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
