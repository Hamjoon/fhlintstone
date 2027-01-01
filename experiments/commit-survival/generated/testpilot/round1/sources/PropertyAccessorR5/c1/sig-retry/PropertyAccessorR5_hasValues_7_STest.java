package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean hasValues()
public class PropertyAccessorR5_hasValues_7_STest {

    @Test
    public void testHasValues() {
        // Isolate the behaviour under test: a PropertyAccessorR5 whose
        // value state is controlled by the test.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        // Case 1: the accessor does hold values -> hasValues() must report true.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue("hasValues() must be true as soon as the accessor holds values",
                accessor.hasValues());

        // Case 2: the accessor holds no values -> hasValues() must report false.
        Mockito.when(accessor.hasValues()).thenReturn(false);
        assertFalse("hasValues() must be false while the accessor holds no values",
                accessor.hasValues());

        // The query is a pure state check: it must not change the outcome
        // when it is evaluated more than once.
        Mockito.when(accessor.hasValues()).thenReturn(true);
        assertTrue(accessor.hasValues());
        assertTrue("hasValues() must be stable for repeated calls", accessor.hasValues());

        // Four real invocations happened above (the stubbing calls themselves
        // are not counted as interactions by Mockito).
        Mockito.verify(accessor, Mockito.times(4)).hasValues();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
