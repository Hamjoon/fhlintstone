// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // The accessor is backed by an accessor cache; a plain mock is sufficient here,
        // because it deliberately delivers no cached information at all.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The accessor needs the structure definition itself as well - use a plain,
        // freshly created resource whose description has not been set (i.e. is null).
        StructureDefinition structureDefinition = new StructureDefinition();

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        Optional<String> description = accessor.getDescription();

        // Contract 1: getDescription() must never hand out null - absence is expressed
        // through the Optional itself.
        assertThat("getDescription() must always return an Optional instance",
                description, Matchers.notNullValue());
        assertThat(description, Matchers.instanceOf(Optional.class));

        // Contract 2: since neither the cache nor the structure definition provides a
        // description, the accessor has to report "not present" instead of failing or
        // inventing a value.
        assertFalse("A structure definition without a description must yield an empty Optional",
                description.isPresent());
        assertEquals(Optional.empty(), description);

        // Contract 3: the lookup is side effect free, therefore repeated calls stay stable.
        assertEquals(description, accessor.getDescription());
        assertEquals(Optional.empty(), accessor.getDescription());
    }
}
