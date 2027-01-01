// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getId()
public class ElementDefinitionAccessorR4_getId_1_STest {

    @Test
    public void testGetId() {
        // The accessor needs a cache for its nested accessors - a plain mock is enough here,
        // because getId() only reads the identifier of the wrapped element.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinition element = new ElementDefinition();
        element.setId("ElementDefinition.identifier");

        // The constructor expects the cache first and the wrapped element second.
        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(cache, element);

        Optional<String> id = accessor.getId();

        // getId() must never return null, but always an Optional
        assertThat(id, Matchers.notNullValue());
        assertThat(id.isPresent(), Matchers.is(true));

        // the Optional must carry the identifier of the wrapped ElementDefinition
        assertThat(id.get(), Matchers.equalTo("ElementDefinition.identifier"));
        assertThat(id.get(), Matchers.is(element.getId()));
    }
}
