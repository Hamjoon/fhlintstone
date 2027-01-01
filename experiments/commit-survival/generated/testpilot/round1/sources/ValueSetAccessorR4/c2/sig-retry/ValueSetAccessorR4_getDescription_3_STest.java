// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getDescription()
public class ValueSetAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // The accessor only needs the cache for lazy lookups, so a plain mock is enough here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        org.hl7.fhir.r4.model.ValueSet valueSet = new org.hl7.fhir.r4.model.ValueSet();
        valueSet.setDescription("Value sets used by the quality reporting measure.");

        // The constructor expects the cache first and the wrapped resource second.
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(cache, valueSet);

        Optional<String> description = accessor.getDescription();

        // The description of the wrapped resource is returned as an Optional.
        assertNotNull("getDescription() must never return null", description);
        assertTrue("description should be present", description.isPresent());
        assertEquals("Value sets used by the quality reporting measure.", description.get());
        assertThat(description, Matchers.equalTo(Optional.of("Value sets used by the quality reporting measure.")));

        // A value set without a description results in an empty Optional instead of null.
        org.hl7.fhir.r4.model.ValueSet withoutDescription = new org.hl7.fhir.r4.model.ValueSet();
        withoutDescription.setDescription(null);

        ValueSetAccessorR4 emptyAccessor = new ValueSetAccessorR4(cache, withoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();
        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("description should not be present", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
