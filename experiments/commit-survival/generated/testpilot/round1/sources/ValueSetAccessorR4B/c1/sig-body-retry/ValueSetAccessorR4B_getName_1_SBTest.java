package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        // --- case 1: the underlying ValueSet does have a name ---
        ValueSet namedValueSet = Mockito.mock(ValueSet.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Mockito.when(namedValueSet.hasName()).thenReturn(true);
        Mockito.when(namedValueSet.getName()).thenReturn("My ValueSet");

        // the constructor expects the cache first and the ValueSet second
        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, namedValueSet);

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null", result);
        assertTrue("getName() must return a present Optional when the ValueSet has a name",
                result.isPresent());
        assertThat(result.get(), Matchers.equalTo("My ValueSet"));

        // --- case 2: the underlying ValueSet has no name ---
        ValueSet unnamedValueSet = Mockito.mock(ValueSet.class);
        IAccessorCache otherCache = Mockito.mock(IAccessorCache.class);

        Mockito.when(unnamedValueSet.hasName()).thenReturn(false);

        ValueSetAccessorR4B emptyAccessor = new ValueSetAccessorR4B(otherCache, unnamedValueSet);

        Optional<String> emptyResult = emptyAccessor.getName();

        assertNotNull("getName() must never return null", emptyResult);
        assertFalse("getName() must return an empty Optional when the ValueSet has no name",
                emptyResult.isPresent());
    }
}
