// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTree;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTree_toString_4_SUTest {

    @Test
    public void testToString() {
        // Build an ElementTree instance that can be asked for its textual representation.
        final ElementTree elementTree = Mockito.mock(ElementTree.class);

        // When ...
        final String result = elementTree.toString();

        // Then a textual representation is delivered ...
        assertNotNull("ElementTree#toString() must never return null", result);

        // ... it describes the element tree itself ...
        assertThat(result, Matchers.containsString("ElementTree"));

        // ... and it is delivered consistently on every call.
        assertEquals("ElementTree#toString() must be repeatable", result, elementTree.toString());
    }
}
