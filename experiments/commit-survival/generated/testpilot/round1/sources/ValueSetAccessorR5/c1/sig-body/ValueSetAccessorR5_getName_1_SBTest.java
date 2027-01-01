// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.valueSet.hasName()) {
//             return Optional.of(this.valueSet.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the value set carries a name -> the name is wrapped in an Optional
        org.hl7.fhir.r5.model.ValueSet namedValueSet = new org.hl7.fhir.r5.model.ValueSet();
        namedValueSet.setName("My Named ValueSet");

        ValueSetAccessorR5 namedAccessor = new ValueSetAccessorR5(cache, namedValueSet);

        Optional<String> result = namedAccessor.getName();
        assertNotNull("getName() must never return null", result);
        assertTrue("getName() must return an Optional containing the name", result.isPresent());
        assertEquals("My Named ValueSet", result.get());
        assertThat(namedAccessor.getName(), Matchers.equalTo(Optional.of("My Named ValueSet")));

        // --- case 2: the value set has no name -> an empty Optional is returned
        org.hl7.fhir.r5.model.ValueSet unnamedValueSet = new org.hl7.fhir.r5.model.ValueSet();
        assertFalse("precondition: the value set must not have a name", unnamedValueSet.hasName());

        ValueSetAccessorR5 unnamedAccessor = new ValueSetAccessorR5(cache, unnamedValueSet);

        Optional<String> emptyResult = unnamedAccessor.getName();
        assertNotNull("getName() must never return null", emptyResult);
        assertThat(unnamedAccessor.getName(), Matchers.equalTo(Optional.<String>empty()));
        assertFalse("getName() must be empty when the value set has no name", emptyResult.isPresent());
    }
}
