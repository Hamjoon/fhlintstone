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
// @Override
//     public boolean hasNext() {
//         return !this.stack.isEmpty();
//     }
public class ElementTreeIterator_hasNext_1_SBTest {

    @Test
    public void testHasNext() {
        // A mocked root element stands in for the head of the element tree.
        Element root = Mockito.mock(Element.class);

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        // The iterator is seeded with the root element, therefore its internal
        // stack is not empty and a next element has to be reported.
        assertTrue("A freshly created ElementTreeIterator must have a next element.",
                iterator.hasNext());
        assertThat(iterator.hasNext(), Matchers.is(true));

        // hasNext() is a pure state query, so repeated calls must not change the result.
        assertTrue("hasNext() must be idempotent while elements are available.",
                iterator.hasNext());

        // Consume the whole tree ...
        while (iterator.hasNext()) {
            assertNotNull(iterator.next());
        }

        // ... afterwards the stack is empty and no further element exists.
        assertFalse("hasNext() must be false once the element tree has been consumed.",
                iterator.hasNext());
    }
}
