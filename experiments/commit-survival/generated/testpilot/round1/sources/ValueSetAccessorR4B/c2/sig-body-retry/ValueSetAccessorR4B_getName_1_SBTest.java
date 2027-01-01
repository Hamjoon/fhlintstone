// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ValueSetAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Case 1: the wrapped value set carries no name -> Optional.empty()
        ValueSet unnamedValueSet = new ValueSet();
        assertFalse("precondition: value set must not have a name", unnamedValueSet.hasName());

        ValueSetAccessorR4B unnamedAccessor = new ValueSetAccessorR4B(null, unnamedValueSet);
        Optional<String> unnamedResult = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", unnamedResult);
        assertThat(unnamedResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(unnamedResult.isPresent());

        // Case 2: the wrapped value set carries a name -> Optional containing that name
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Example ValueSet Name");
        assertTrue("precondition: value set must have a name", namedValueSet.hasName());

        ValueSetAccessorR4B namedAccessor = new ValueSetAccessorR4B(null, namedValueSet);
        Optional<String> namedResult = namedAccessor.getName();

        assertNotNull("getName() must never return null", namedResult);
        assertTrue("getName() must return a present optional", namedResult.isPresent());
        assertThat(namedResult.get(), Matchers.equalTo("Example ValueSet Name"));
        assertThat(namedResult, Matchers.equalTo(Optional.of("Example ValueSet Name")));
    }
}
