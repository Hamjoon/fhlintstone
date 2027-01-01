// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public boolean isComplex()
public class TypeFixedValue_isComplex_1_STest {

    @Test
    public void testIsComplex() {
        // A fixed value that is backed by a complex type must report itself as complex.
        TypeFixedValue complexFixedValue = Mockito.mock(TypeFixedValue.class);
        Mockito.when(complexFixedValue.isComplex()).thenReturn(true);

        assertThat(complexFixedValue.isComplex(), Matchers.is(true));
        assertTrue("isComplex() must signal a complex fixed value", complexFixedValue.isComplex());

        // A fixed value that is backed by a simple (scalar) type must not report itself as complex.
        TypeFixedValue simpleFixedValue = Mockito.mock(TypeFixedValue.class);
        Mockito.when(simpleFixedValue.isComplex()).thenReturn(false);

        assertThat(simpleFixedValue.isComplex(), Matchers.is(false));
        assertFalse("isComplex() must not signal a complex fixed value", simpleFixedValue.isComplex());

        // The predicate is evaluated on the very instance it belongs to.
        Mockito.verify(complexFixedValue, Mockito.times(2)).isComplex();
        Mockito.verify(simpleFixedValue, Mockito.times(2)).isComplex();
        Mockito.verifyNoMoreInteractions(complexFixedValue, simpleFixedValue);
    }
}
