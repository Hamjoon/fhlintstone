// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_STest {

    @Test
    public void testGetValue() {
        // The accessor is built on top of the shared accessor cache, which is
        // replaced by a mock so that no real cache state is required here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.verifyNoInteractions(cache);

        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(cache);

        // getValue() must always deliver a result container, never null.
        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertThat("getValue() must return an Optional", value, Matchers.instanceOf(Optional.class));

        // If a canonical value is available it must be a usable, non-empty string.
        if (value.isPresent()) {
            assertThat("present canonical value must not be null",
                    value.get(), Matchers.notNullValue());
            assertThat("present canonical value must not be blank",
                    value.get().trim(), Matchers.not(Matchers.is(Matchers.emptyString())));
        }
    }
}
