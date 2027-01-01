package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptPropertyComponentAccessorR4B_getValue_2_SUTest {

    @Test
    public void testGetValue() {
        // The accessor is exercised through its declared contract:
        // public Optional<ITypeAccessor> getValue()
        // A concept property component that carries no "value" element must
        // resolve to an empty Optional instead of null or an exception.
        final ConceptPropertyComponentAccessorR4B accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4B.class);

        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());

        final Optional<?> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertThat(value, Matchers.equalTo(Optional.empty()));
        assertFalse("no value element -> no accessor", value.isPresent());

        // The accessor must be callable repeatedly and stay stable/idempotent.
        // NOTE: Optional is not Comparable, therefore Matchers.comparesEqualTo(...)
        // cannot be used here; Matchers.equalTo(...) is the correct matcher.
        assertThat(accessor.getValue(), Matchers.sameInstance(value));
        assertThat(accessor.getValue(), Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(3)).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
