// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getName()
public class ValueSetAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: a FHIR R5 ValueSet carrying a name
        org.hl7.fhir.r5.model.ValueSet valueSet = new org.hl7.fhir.r5.model.ValueSet();
        valueSet.setName("TestValueSetName");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The accessor constructor expects the cache first and the model second
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(cache, valueSet);

        // Act
        Optional<String> name = accessor.getName();

        // Assert
        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional", name.isPresent());
        assertEquals("TestValueSetName", name.get());
    }
}
