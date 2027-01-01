// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.ValueSet;

public class ValueSetAccessorR4B_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // The accessor only delegates to the wrapped ValueSet, therefore a plain
        // (unused) cache instance is sufficient for this unit test.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped ValueSet carries a name -------------------------
        final ValueSet namedValueSet = new ValueSet();
        namedValueSet.setName("Example ValueSet");

        final ValueSetAccessorR4B namedAccessor = new ValueSetAccessorR4B(cache, namedValueSet);

        final Optional<String> namedResult = namedAccessor.getName();
        assertNotNull("getName() must never return null", namedResult);
        assertTrue("getName() must be present for a named ValueSet", namedResult.isPresent());
        assertEquals("Example ValueSet", namedResult.get());
        assertThat(namedResult, Matchers.equalTo(Optional.of("Example ValueSet")));

        // --- case 2: the wrapped ValueSet has no name ----------------------------
        final ValueSet unnamedValueSet = new ValueSet();

        final ValueSetAccessorR4B unnamedAccessor = new ValueSetAccessorR4B(cache, unnamedValueSet);

        final Optional<String> unnamedResult = unnamedAccessor.getName();
        assertNotNull("getName() must never return null", unnamedResult);
        assertFalse("getName() must be empty for a ValueSet without name", unnamedResult.isPresent());
        assertEquals(Optional.empty(), unnamedResult);
        assertThat(unnamedResult, Matchers.equalTo(Optional.empty()));
    }
}
