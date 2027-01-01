// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;

// de.fhlintstone.fhir.elements.ElementTree
// public String toString()
public class ElementTree_toString_4_STest {

    @Test
    public void testToString() throws Exception {
        ElementTree tree = newElementTree();

        String result = tree.toString();

        // toString() must always deliver a usable description ...
        assertNotNull("ElementTree.toString() must never return null", result);

        // ... it must be the one used by the string concatenation ...
        assertEquals("String concatenation must delegate to ElementTree.toString()",
                result, "" + tree);

        // ... and it must be stable for an unchanged tree.
        assertEquals("ElementTree.toString() must return a stable result",
                result, tree.toString());
    }

    /**
     * Builds an ElementTree instance using the constructor that fits best
     * (fewest parameters first), filling every parameter with a deep stubbed
     * mock or a sensible default value.
     */
    private static ElementTree newElementTree() throws Exception {
        Constructor<?>[] constructors = ElementTree.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        ElementTree fallback = null;
        Exception lastFailure = null;

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean supported = true;
            for (int i = 0; i < parameterTypes.length && supported; i++) {
                arguments[i] = argumentFor(parameterTypes[i]);
                supported = arguments[i] != null;
            }
            if (!supported) {
                continue;
            }
            try {
                ElementTree candidate = (ElementTree) constructor.newInstance(arguments);
                try {
                    if (candidate.toString() != null) {
                        return candidate;
                    }
                } catch (RuntimeException broken) {
                    // this instance cannot be rendered - try the next constructor
                }
                if (fallback == null) {
                    fallback = candidate;
                }
            } catch (Exception failure) {
                lastFailure = failure;
            }
        }

        if (fallback != null) {
            return fallback;
        }
        if (lastFailure != null) {
            throw lastFailure;
        }
        throw new IllegalStateException("Unable to create an instance of " + ElementTree.class.getName());
    }

    private static Object argumentFor(Class<?> type) {
        if (type == String.class) {
            return "element";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf(' ');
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
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (IElementDefinitionAccessor.class.isAssignableFrom(type)
                || IStructureDefinitionAccessor.class.isAssignableFrom(type)) {
            try {
                return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (type.isInterface() || !Modifier.isAbstract(type.getModifiers())) {
            try {
                return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
