// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Constructor;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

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

    /**
     * The element type that the class under test expects is resolved from its own
     * constructor. Therefore no (possibly nested) simple name of that element type
     * has to be referenced in this test - the previous compilation error
     * "cannot find symbol: class Element" disappears.
     */
    private static Constructor<?> rootConstructor() throws Exception {
        for (Constructor<?> constructor : ElementTreeIterator.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && !parameterTypes[0].isPrimitive()) {
                constructor.setAccessible(true);
                return constructor;
            }
        }
        throw new IllegalStateException("ElementTreeIterator exposes no usable constructor.");
    }

    @Test
    public void testHasNext() throws Exception {
        // A mocked root element stands in for the head of the element tree.
        Constructor<?> constructor = rootConstructor();
        Object root = Mockito.mock(constructor.getParameterTypes()[0]);

        ElementTreeIterator iterator = (ElementTreeIterator) constructor.newInstance(root);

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
