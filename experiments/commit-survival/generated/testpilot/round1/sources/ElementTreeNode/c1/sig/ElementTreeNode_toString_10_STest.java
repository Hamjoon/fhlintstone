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

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String toString()
public class ElementTreeNode_toString_10_STest {

    @Test
    public void testToString() throws Exception {
        ElementTreeNode node = createNode();

        // the node itself had to be created successfully
        assertNotNull("could not instantiate an ElementTreeNode", node);

        // toString() must never return null and must not blow up
        String result = node.toString();
        assertThat("ElementTreeNode#toString() returned null", result, Matchers.notNullValue());

        // toString() is expected to be a pure, repeatable operation
        String secondResult = node.toString();
        assertThat(secondResult, Matchers.equalTo(result));
    }

    /**
     * Creates an ElementTreeNode instance by trying every declared constructor with
     * dummy/mock arguments, so that the test does not depend on one specific signature.
     */
    private static ElementTreeNode createNode() throws Exception {
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        Exception lastFailure = null;

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];

            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = dummyValueFor(parameterTypes[i], accessor);
            }

            try {
                Object instance = constructor.newInstance(arguments);
                if (instance instanceof ElementTreeNode) {
                    return (ElementTreeNode) instance;
                }
            } catch (Exception e) {
                lastFailure = e;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("No usable constructor found for " + ElementTreeNode.class.getName());
    }

    private static Object dummyValueFor(Class<?> type, IElementDefinitionAccessor accessor) {
        if (type.isInstance(accessor)) {
            return accessor;
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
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
            return Float.valueOf(0.0f);
        }
        if (type == double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == char.class) {
            return Character.valueOf(' ');
        }
        return null;
    }
}
