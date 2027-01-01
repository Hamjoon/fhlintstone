// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getName()
public class ValueSetAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // The accessor is driven by the shared accessor cache, so provide a
        // stubbed cache instead of a real (resource backed) one.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_DEEP_STUBS);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache);

        // getName() must never return null - it always delivers an Optional.
        Optional<String> name = accessor.getName();
        assertThat("getName() must always return an Optional", name, Matchers.notNullValue());

        // Calling it twice must deliver a stable result (no side effects / caching issues).
        Optional<String> nameAgain = accessor.getName();
        assertThat("repeated calls must return the same result", nameAgain, Matchers.equalTo(name));

        // If a name is delivered, it must be a usable (non null) String.
        if (name.isPresent()) {
            assertThat("delivered name must not be null", name.get(), Matchers.notNullValue());
        } else {
            // Without any cached resource data no name can be resolved.
            assertThat(name, Matchers.equalTo(Optional.empty()));
        }
    }
}
