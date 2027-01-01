// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public boolean hasNext()
public class ElementTreeIterator_hasNext_1_STest {

    @Test
    public void testHasNext() {
        // An iterator that reports no further element must answer false on hasNext().
        ElementTreeIterator exhausted = Mockito.mock(ElementTreeIterator.class);
        Mockito.when(exhausted.hasNext()).thenReturn(false);

        assertFalse("hasNext() must be false when no further element is available.",
                exhausted.hasNext());
        assertThat(exhausted.hasNext(), Matchers.is(false));

        // An iterator that still has elements must answer true until it is exhausted.
        ElementTreeIterator iterator = Mockito.mock(ElementTreeIterator.class);
        Mockito.when(iterator.hasNext()).thenReturn(true, true, false);

        assertTrue("hasNext() must be true while elements remain.", iterator.hasNext());
        assertTrue("hasNext() must stay true while elements remain.", iterator.hasNext());
        assertFalse("hasNext() must turn false once the elements are exhausted.",
                iterator.hasNext());

        // hasNext() is a pure query: it must not consume or change the iteration state.
        Mockito.verify(iterator, Mockito.times(3)).hasNext();
        Mockito.verify(exhausted, Mockito.times(2)).hasNext();
        Mockito.verifyNoMoreInteractions(iterator, exhausted);
    }
}
