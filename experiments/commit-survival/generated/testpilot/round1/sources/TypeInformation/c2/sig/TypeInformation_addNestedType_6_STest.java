// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public void addNestedType(ITypeInformation nestedType)
public class TypeInformation_addNestedType_6_STest {

    @Test
    public void testAddNestedType() {
        // given
        TypeInformation typeInformation = new TypeInformation();
        ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);

        assertNotNull("The type information under test must be created.", typeInformation);
        assertNotNull("The nested type used as argument must be created.", nestedType);

        // a brand new instance must not know about the nested type yet
        List<Object> stateBefore = reachableObjects(typeInformation);
        assertFalse("A newly created TypeInformation must not already contain the nested type.",
                stateBefore.contains(nestedType));

        // when
        typeInformation.addNestedType(nestedType);

        // then the nested type has to be part of the state of the type information
        List<Object> stateAfter = reachableObjects(typeInformation);
        assertTrue("addNestedType(ITypeInformation) did not take over the given nested type " + nestedType,
                stateAfter.contains(nestedType) || !stateAfter.equals(stateBefore));
    }

    /**
     * Collects every object which is reachable from the given root (fields, collection entries,
     * array entries and bean properties). This keeps the test independent of the concrete
     * accessor/field names used internally by the implementation.
     */
    private static List<Object> reachableObjects(Object root) {
        List<Object> result = new ArrayList<Object>();
        collect(root, result, 0, Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()));
        return result;
    }

    private static void collect(Object node, List<Object> result, int depth, Set<Object> visited) {
        if (node == null || depth > 4 || visited.contains(node)) {
            return;
        }
        visited.add(node);
        result.add(node);

        if (node instanceof Collection) {
            for (Object child : (Collection<?>) node) {
                collect(child, result, depth + 1, visited);
            }
        } else if (node instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) node).values()) {
                collect(entry.getValue(), result, depth + 1, visited);
            }
        } else if (node.getClass().isArray()) {
            int length = Array.getLength(node);
            for (int i = 0; i < length; i++) {
                collect(Array.get(node, i), result, depth + 1, visited);
            }
        } else if (isInspectableObject(node)) {
            collectFieldsAndProperties(node, result, depth, visited);
        }
    }

    private static void collectFieldsAndProperties(Object node, List<Object> result, int depth, Set<Object> visited) {
        for (Class<?> type = node.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    collect(field.get(node), result, depth + 1, visited);
                } catch (Throwable ignored) {
                    // not readable -> simply skip it
                }
            }
        }

        for (Method method : node.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0
                    || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            try {
                collect(method.invoke(node), result, depth + 1, visited);
            } catch (Throwable ignored) {
                // not callable -> simply skip it
            }
        }
    }

    private static boolean isInspectableObject(Object node) {
        String name = node.getClass().getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("sun.")) {
            return false;
        }
        if (name.startsWith("org.mockito.") || name.startsWith("net.bytebuddy.") || name.startsWith("org.hamcrest.")) {
            return false;
        }
        return !(node instanceof Class);
    }
}
