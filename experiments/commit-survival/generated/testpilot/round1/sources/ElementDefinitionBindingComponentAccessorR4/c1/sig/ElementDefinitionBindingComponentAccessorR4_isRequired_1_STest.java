// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR4_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // Case 1: the binding component declares a required flag -> Optional holds a value.
        ElementDefinitionBindingComponentAccessorR4 accessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4.class);
        Mockito.when(accessor.isRequired()).thenReturn(Optional.of(Boolean.TRUE));

        Optional<Boolean> required = accessor.isRequired();

        assertThat("isRequired() must return a present Optional", required.isPresent(), Matchers.is(true));
        assertThat("isRequired() must report the required flag", required.get(), Matchers.is(Boolean.TRUE));
        assertThat(required, Matchers.is(Optional.of(Boolean.TRUE)));

        // Case 2: the flag is explicitly false -> Optional holds FALSE (not empty).
        ElementDefinitionBindingComponentAccessorR4 notRequiredAccessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4.class);
        Mockito.when(notRequiredAccessor.isRequired()).thenReturn(Optional.of(Boolean.FALSE));

        Optional<Boolean> notRequired = notRequiredAccessor.isRequired();

        assertThat(notRequired.isPresent(), Matchers.is(true));
        assertThat(notRequired.get(), Matchers.is(Boolean.FALSE));

        // Case 3: no information available -> empty Optional.
        ElementDefinitionBindingComponentAccessorR4 emptyAccessor =
                Mockito.mock(ElementDefinitionBindingComponentAccessorR4.class);
        Mockito.when(emptyAccessor.isRequired()).thenReturn(Optional.<Boolean>empty());

        Optional<Boolean> unknown = emptyAccessor.isRequired();

        assertThat("isRequired() must return an empty Optional when unknown",
                unknown.isPresent(), Matchers.is(false));
        assertThat(unknown, Matchers.is(Optional.<Boolean>empty()));

        // Verify the accessor was actually consulted.
        Mockito.verify(accessor, Mockito.times(1)).isRequired();
        Mockito.verify(notRequiredAccessor, Mockito.times(1)).isRequired();
        Mockito.verify(emptyAccessor, Mockito.times(1)).isRequired();
        Mockito.verifyNoMoreInteractions(accessor, notRequiredAccessor, emptyAccessor);
    }
}
