// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getName()
public class StructureDefinitionAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // The accessor requires its cache dependency; a mock is sufficient because
        // getName() only reports the name of the structure definition itself.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4B accessor = new StructureDefinitionAccessorR4B(cache);

        Optional<String> name = accessor.getName();

        // getName() must always deliver an Optional and never null ...
        assertNotNull("getName() must never return null", name);
        assertThat(name, Matchers.notNullValue());

        // ... and the result has to be stable for repeated calls on the same accessor.
        assertThat("getName() must return a consistent result",
                accessor.getName(), Matchers.equalTo(name));
    }
}
