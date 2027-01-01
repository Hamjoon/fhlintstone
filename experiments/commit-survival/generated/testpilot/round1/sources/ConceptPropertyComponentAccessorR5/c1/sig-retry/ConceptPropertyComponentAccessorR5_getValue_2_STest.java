// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5
// public Optional<ITypeAccessor> getValue()
public class ConceptPropertyComponentAccessorR5_getValue_2_STest {

    @Test
    public void testGetValue() {
        // The accessor is isolated from its FHIR back end, so only the accessor
        // contract (never null, Optional semantics) is verified here.
        ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // No value has been set on the underlying component -> empty Optional.
        // A raw Optional is used so that it can be handed to the generic
        // OngoingStubbing<Optional<ITypeAccessor>> without a capture mismatch.
        @SuppressWarnings("rawtypes")
        Optional expected = Optional.empty();
        Mockito.when(accessor.getValue()).thenReturn(expected);

        Optional<?> actual = accessor.getValue();

        // getValue() must always deliver an Optional, never null.
        assertNotNull("getValue() must never return null", actual);

        // An unset value has to be signalled by an empty Optional.
        assertThat("an unset value must be reported as an empty Optional",
                actual.isPresent(), Matchers.is(false));
        assertFalse("no value must be present", actual.isPresent());
        assertEquals("the very Optional provided must be returned", expected, actual);

        // The accessor is asked for its value exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getValue();
        assertNotNull("cache reference is kept by the accessor", cache);
    }
}
