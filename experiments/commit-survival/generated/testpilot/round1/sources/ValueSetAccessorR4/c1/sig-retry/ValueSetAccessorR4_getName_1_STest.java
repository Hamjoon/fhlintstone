// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getName()
public class ValueSetAccessorR4_getName_1_STest {

    @Test
    public void testGetName() {
        // given: a ValueSet that carries a display/logical name
        ValueSet valueSet = new ValueSet();
        valueSet.setName("Sample Value Set");

        // the accessor requires an IAccessorCache plus the resource itself;
        // getName() does not rely on the cache, so no cache instance is needed here
        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(null, valueSet);

        // when
        Optional<String> name = accessor.getName();

        // then: the name is wrapped into an Optional and returned unchanged
        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must be present for a named ValueSet", name.isPresent());
        assertEquals("Sample Value Set", name.get());
        assertThat(name, Matchers.equalTo(Optional.of("Sample Value Set")));

        // and: a ValueSet without a name yields an empty Optional (no exception)
        ValueSet unnamedValueSet = new ValueSet();
        ValueSetAccessorR4 unnamedAccessor = new ValueSetAccessorR4(null, unnamedValueSet);

        Optional<String> unnamedName = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", unnamedName);
        assertFalse("getName() must be empty for an unnamed ValueSet", unnamedName.isPresent());
        assertThat(unnamedName, Matchers.equalTo(Optional.empty()));
    }
}
