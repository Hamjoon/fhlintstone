// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String toString()
// @Override
//     public String toString() {
//         return "ElementTreeNode [snapshotElement=" + this.snapshotElement + ", localName=" + this.localName
//                 + ", sliceName=" + this.sliceName + "]";
//     }
public class ElementTreeNode_toString_10_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange
        IElementDefinitionAccessor snapshotElement = Mockito.mock(IElementDefinitionAccessor.class);
        String localName = "value";
        String sliceName = "mySlice";

        ElementTreeNode elementTreeNode = createNode(snapshotElement, localName, sliceName);

        // Act
        String result = elementTreeNode.toString();

        // Assert
        assertNotNull("toString() must not return null", result);

        // Additional sanity checks on the individual parts of the rendered string
        assertThat(result, Matchers.startsWith("ElementTreeNode [snapshotElement="));
        assertThat(result, Matchers.startsWith(
                "ElementTreeNode [snapshotElement=" + snapshotElement + ", localName=" + localName + ", sliceName="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.containsString(", localName=" + localName));
        assertThat(result, Matchers.containsString("sliceName="));
        assertThat(result, Matchers.containsString(sliceName));
        assertThat(result, Matchers.containsString(String.valueOf(snapshotElement)));
    }

    /**
     * Builds an ElementTreeNode through its (only) constructor. The constructor signature is resolved
     * reflectively so that the test does not depend on the exact parameter list / types of the
     * surrounding model classes.
     */
    private static ElementTreeNode createNode(IElementDefinitionAccessor snapshotElement,
                                              String localName,
                                              String sliceName) throws Exception {

        Constructor<?> target = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (target == null || candidate.getParameterCount() > target.getParameterCount()) {
                target = candidate;
            }
        }
        assertNotNull("ElementTreeNode must declare a constructor", target);
        target.setAccessible(true);

        Class<?>[] paramTypes = target.getParameterTypes();
        Object[] args = new Object[paramTypes.length];

        boolean snapshotAssigned = false;
        boolean localNameAssigned = false;
        int firstOptionalIndex = -1;

        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> type = paramTypes[i];

            if (type == Optional.class) {
                if (firstOptionalIndex < 0) {
                    firstOptionalIndex = i;
                }
                args[i] = Optional.empty();
            } else if (type.isPrimitive()) {
                args[i] = primitiveDefault(type);
            } else if (!snapshotAssigned && IElementDefinitionAccessor.class.isAssignableFrom(type)) {
                args[i] = snapshotElement;
                snapshotAssigned = true;
            } else if (type == String.class) {
                if (!localNameAssigned) {
                    args[i] = localName;
                    localNameAssigned = true;
                } else {
                    args[i] = sliceName;
                }
            } else {
                args[i] = mockOrNull(type);
            }
        }

        // the first optional parameter carries the slice name
        if (firstOptionalIndex >= 0) {
            args[firstOptionalIndex] = Optional.of(sliceName);
        }

        return (ElementTreeNode) target.newInstance(args);
    }

    private static Object mockOrNull(Class<?> type) {
        if (type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
