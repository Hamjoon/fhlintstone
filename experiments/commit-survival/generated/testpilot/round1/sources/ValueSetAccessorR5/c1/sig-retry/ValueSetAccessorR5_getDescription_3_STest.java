// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getDescription()
public class ValueSetAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given
        String expectedDescription = "This is a test value set description.";

        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(expectedDescription);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(accessorCache, valueSet);

        // when
        Optional<String> description = accessor.getDescription();

        // then
        assertNotNull("getDescription() must never return null", description);
        assertTrue("getDescription() must be present when a description exists", description.isPresent());
        assertThat(description.get(), Matchers.equalTo(expectedDescription));
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));
    }
}
