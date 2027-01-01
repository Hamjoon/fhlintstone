package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValueSetAccessorR4_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- a value set that carries a description ---------------------------
        final ValueSet describedValueSet = new ValueSet();
        describedValueSet.setDescription("Value set used to test getDescription()");

        final ValueSetAccessorR4 describedAccessor = new ValueSetAccessorR4(cache, describedValueSet);

        final Optional<String> description = describedAccessor.getDescription();

        assertTrue("A value is expected when the value set has a description.",
                description.isPresent());
        assertThat(description.get(), Matchers.is("Value set used to test getDescription()"));

        // --- a value set without any description -----------------------------
        final ValueSet emptyValueSet = new ValueSet();

        final ValueSetAccessorR4 emptyAccessor = new ValueSetAccessorR4(cache, emptyValueSet);

        final Optional<String> noDescription = emptyAccessor.getDescription();

        assertFalse("An empty value is expected when the value set has no description.",
                noDescription.isPresent());
        assertEquals(Optional.empty(), noDescription);
    }
}
