// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addChild(IElementTreeNode node)
public class ElementTreeNode_addChild_5_STest {

    @Test
    public void testAddChild() throws Exception {
        ElementTreeNode parent = createElementTreeNode();
        assertNotNull("ElementTreeNode could not be instantiated", parent);

        IElementTreeNode child = createElementTreeNodeOrMock();

        parent.addChild(child);

        // the node handed over to addChild(..) has to be kept by the parent afterwards
        assertTrue("addChild(IElementTreeNode) did not keep the given node",
                containsDeep(parent, child, 0));
    }

    private static ElementTreeNode createElementTreeNode() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ElementTreeNode.class.getDeclaredConstructors()) {
            if (constructor == null || candidate.getParameterCount() < constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("ElementTreeNode does not declare any constructor");
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return (ElementTreeNode) constructor.newInstance(arguments);
    }

    private static IElementTreeNode createElementTreeNodeOrMock() {
        try {
            return createElementTreeNode();
        } catch (Throwable t) {
            return Mockito.mock(IElementTreeNode.class);
        }
    }

    private static Object argumentFor(Class<?> type) {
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
            return Character.valueOf('\u0000');
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (!type.isPrimitive() && !Modifier.isAbstract(type.getModifiers())) {
            try {
                Constructor<?> nested = type.getDeclaredConstructor();
                nested.setAccessible(true);
                return nested.newInstance();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean containsDeep(Object value, Object target, int depth) throws Exception {
        if (value == null || depth > 4) {
            return false;
        }
        if (value == target) {
            return true;
        }
        if (value instanceof Collection) {
            for (Object item : (Collection<?>) value) {
                if (item == target || containsDeep(item, target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (value instanceof Map) {
            for (Object item : ((Map<?, ?>) value).values()) {
                if (item == target || containsDeep(item, target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                Object item = Array.get(value, i);
                if (item == target || containsDeep(item, target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (!isProjectType(value.getClass())) {
            return false;
        }
        for (Class<?> type = value.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (Throwable ignored) {
                    continue;
                }
                Object item;
                try {
                    item = field.get(value);
                } catch (Throwable ignored) {
                    continue;
                }
                if (item == target || containsDeep(item, target, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isProjectType(Class<?> type) {
        Package pkg = type.getPackage();
        String name = pkg == null ? "" : pkg.getName();
        return !name.startsWith("java.")
                && !name.startsWith("javax.")
                && !name.startsWith("jdk.")
                && !name.startsWith("sun.")
                && !name.startsWith("org.mockito.")
                && !name.startsWith("net.bytebuddy.")
                && !name.startsWith("org.junit.");
    }
}
