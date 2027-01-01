// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

public class ElementTreeNode_toString_10_SBUTest {

    @Test
    public void testToString() throws Exception {
        // The node is built around a snapshot element definition, so use a mock for it.
        final IElementDefinitionAccessor snapshotElement = Mockito.mock(IElementDefinitionAccessor.class);

        // Pick the most specific constructor that can be filled with the mock and/or plain strings.
        Constructor<?> constructor = null;
        Object[] arguments = null;

        for (final Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            final Object[] candidateArguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(IElementDefinitionAccessor.class)) {
                    candidateArguments[i] = snapshotElement;
                } else if (String.class.equals(parameterTypes[i])) {
                    candidateArguments[i] = "value" + i;
                } else {
                    usable = false;
                    break;
                }
            }

            if (!usable) {
                continue;
            }
            if (constructor == null || parameterTypes.length > constructor.getParameterCount()) {
                constructor = candidate;
                arguments = candidateArguments;
            }
        }

        assertNotNull("ElementTreeNode does not expose a usable constructor", constructor);
        constructor.setAccessible(true);

        final ElementTreeNode node = (ElementTreeNode) constructor.newInstance(arguments);
        final String result = node.toString();

        // "ElementTreeNode [snapshotElement=" + snapshotElement + ", localName=" + localName
        //         + ", sliceName=" + sliceName + "]"
        assertThat(result, Matchers.startsWith("ElementTreeNode [snapshotElement="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.containsString(", localName="));
        assertThat(result, Matchers.containsString(", sliceName="));

        for (final Object argument : arguments) {
            if (argument instanceof String) {
                assertThat(result, Matchers.containsString((String) argument));
            }
        }
    }
}
