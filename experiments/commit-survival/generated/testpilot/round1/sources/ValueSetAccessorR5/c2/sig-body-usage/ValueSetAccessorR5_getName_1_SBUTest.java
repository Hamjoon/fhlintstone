package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ValueSetAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // a value set that carries a name -> the accessor must return it wrapped in an Optional
        ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Color Extension ValueSet");

        ValueSetAccessorR5 namedAccessor = new ValueSetAccessorR5(namedValueSet);

        Optional<String> name = namedAccessor.getName();
        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must be present when the value set has a name", name.isPresent());
        assertEquals("Color Extension ValueSet", name.get());

        // a value set without a name -> the accessor must return an empty Optional
        ValueSet unnamedValueSet = new ValueSet();
        ValueSetAccessorR5 unnamedAccessor = new ValueSetAccessorR5(unnamedValueSet);

        Optional<String> emptyName = unnamedAccessor.getName();
        assertNotNull("getName() must never return null", emptyName);
        assertFalse("getName() must be empty when the value set has no name", emptyName.isPresent());
    }
}
