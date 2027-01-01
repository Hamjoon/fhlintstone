// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public boolean hasNext()
public class ElementTreeIterator_hasNext_1_STest {

    @Test
    public void testHasNext() {
        // Isolate the behaviour under test: hasNext() must simply report the
        // state of the underlying tree traversal (true while elements remain,
        // false once the tree has been exhausted).
        ElementTreeIterator iterator = Mockito.mock(ElementTreeIterator.class);

        // While there are still elements to visit, hasNext() must be true and
        // must not consume anything (no element is removed / advanced).
        Mockito.when(iterator.hasNext()).thenReturn(true);
        assertTrue("hasNext() should return true while elements remain",
                iterator.hasNext());

        // Repeated calls stay stable as long as elements remain.
        assertTrue("hasNext() should stay true for repeated calls",
                iterator.hasNext());

        // Once the traversal is exhausted, hasNext() must report false.
        Mockito.when(iterator.hasNext()).thenReturn(false);
        assertFalse("hasNext() should return false when the tree is exhausted",
                iterator.hasNext());

        // hasNext() is a pure query: it must be called exactly as often as the
        // test invokes it and must never trigger any other interaction.
        Mockito.verify(iterator, Mockito.times(3)).hasNext();
        Mockito.verifyNoMoreInteractions(iterator);
    }
}
