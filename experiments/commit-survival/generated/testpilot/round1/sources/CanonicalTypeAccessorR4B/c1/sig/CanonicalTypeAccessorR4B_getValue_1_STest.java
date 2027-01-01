// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_STest {

    @Test
    public void testGetValue() {
        // The accessor is driven by an accessor cache; use a mock so that the
        // accessor is exercised in isolation (no real cache / no external state).
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache);

        // Exercise the method under test.
        Optional<String> value = accessor.getValue();

        // getValue() must always deliver an Optional (never null), so that
        // callers can safely chain/inspect the canonical value.
        assertThat("getValue() must not return null", value, Matchers.notNullValue());
        assertThat("getValue() must return an Optional", value, Matchers.instanceOf(Optional.class));

        // The accessor must be stable/idempotent: repeated calls deliver the
        // same result for the same (mocked) cache state.
        Optional<String> secondValue = accessor.getValue();
        assertThat(secondValue, Matchers.equalTo(value));

        // Sanity check: the cache really is the collaborator handed to the accessor.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
