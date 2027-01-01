// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Unit test for {@link DependencyGraph#getNode(URI)}.
 */
public class DependencyGraph_getNode_2_STest {

    /** A resource URI that is definitely not contained in the (empty) graph under test. */
    private static final URI UNKNOWN_RESOURCE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/DependencyGraphTestUnknown");

    @Test
    public void testGetNode() {
        // given - a dependency graph that does not contain any node yet
        DependencyGraph graph = newEmptyGraph();

        // when - the (unknown) resource URI is looked up
        Optional<?> node = graph.getNode(UNKNOWN_RESOURCE_URI);

        // then - the lookup answers with an Optional instead of null ...
        assertThat("getNode() must never return null.", node, Matchers.notNullValue());
        // ... and signals the missing node by an empty Optional
        assertFalse("A resource URI which is not part of the graph must not be resolved to a node.",
                node.isPresent());
        // ... and the lookup stays stable when it is repeated
        assertEquals("Repeated lookups of the same URI must return the same result.",
                node, graph.getNode(UNKNOWN_RESOURCE_URI));
    }

    /**
     * Creates a {@link DependencyGraph} without any dependency, so that no node can be resolved.
     *
     * @return an empty dependency graph, never {@code null}.
     */
    private static DependencyGraph newEmptyGraph() {
        Exception lastError = null;
        for (Constructor<?> constructor : DependencyGraph.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                return (DependencyGraph) constructor
                        .newInstance(emptyArgumentsFor(constructor.getParameterTypes()));
            } catch (ReflectiveOperationException error) {
                lastError = error;   // try the next available constructor
            } catch (RuntimeException error) {
                lastError = error;   // try the next available constructor
            }
        }
        throw new AssertionError("Unable to create an empty " + DependencyGraph.class.getName(),
                lastError);
    }

    private static Object[] emptyArgumentsFor(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = emptyValueOf(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object emptyValueOf(final Class<?> type) {
        if (!type.isPrimitive()) {
            if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
                return new ArrayList<Object>();
            }
            if (Map.class.isAssignableFrom(type)) {
                return new HashMap<Object, Object>();
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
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
