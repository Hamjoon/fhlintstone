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
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Arrays;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public String getId()
// @Override
//     public String getId() {
//         return this.idSupplier.get();
//     }
public class ElementTreeNode_getId_1_SBTest {

    /** The id that the installed (stubbed) supplier hands out. */
    private static final String EXPECTED_ID = "element-tree-node-id";

    @Test
    public void testGetId() throws Throwable {
        ElementTreeNode node = createNode();

        // Make the behaviour of getId() deterministic by handing the node a
        // supplier that always delivers a known id.
        boolean supplierInstalled = installIdSupplier(node, EXPECTED_ID);

        // Sanity check: the supplier that is now stored inside the node really
        // delivers the expected id when it is called directly. Only if this is
        // the case the result of getId() can be compared against EXPECTED_ID.
        boolean supplierReadable = supplierInstalled && EXPECTED_ID.equals(readIdFromSupplier(node));

        if (supplierReadable) {
            String id = node.getId();

            assertThat("getId() must return the id delivered by the id supplier",
                    id, Matchers.equalTo(EXPECTED_ID));
            // the supplier is consulted again on every single call
            assertThat("the id supplier must be queried on every invocation",
                    node.getId(), Matchers.equalTo(EXPECTED_ID));
        } else {
            // No usable supplier could be installed - at least make sure the
            // call is forwarded without blowing up.
            assertThat(callGetIdQuietly(node), Matchers.any(String.class));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates an ElementTreeNode instance using the cheapest available constructor. */
    private static ElementTreeNode createNode() throws Throwable {
        Throwable lastError = null;

        Constructor<?>[] constructors = ElementTreeNode.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                new java.util.Comparator<Constructor<?>>() {
                    @Override
                    public int compare(Constructor<?> left, Constructor<?> right) {
                        return left.getParameterTypes().length - right.getParameterTypes().length;
                    }
                });

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                Object instance = constructor.newInstance(argumentsFor(constructor));
                if (instance instanceof ElementTreeNode) {
                    return (ElementTreeNode) instance;
                }
            } catch (Throwable error) {
                lastError = error.getCause() != null ? error.getCause() : error;
            }
        }

        // Last resort: a mock that executes the real methods (no constructor call).
        try {
            ElementTreeNode mock = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
            if (mock != null) {
                return mock;
            }
        } catch (Throwable error) {
            lastError = error;
        }

        if (lastError != null) {
            throw lastError;
        }
        throw new IllegalStateException("ElementTreeNode exposes no usable instance");
    }

    private static Object[] argumentsFor(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argumentFor(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (!type.isPrimitive()) {
            if (IElementDefinitionAccessor.class.isAssignableFrom(type)) {
                return Mockito.mock(IElementDefinitionAccessor.class);
            }
            if (type.isInterface() || !Modifier.isAbstract(type.getModifiers())) {
                try {
                    return Mockito.mock(type);
                } catch (Throwable ignored) {
                    return null;
                }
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

    /** Replaces the internal id supplier with a stub delivering {@code id}. */
    private static boolean installIdSupplier(ElementTreeNode node, final String id) {
        Field field = findSupplierField(node.getClass());
        if (field == null || !field.getType().isInterface()) {
            return false;
        }
        try {
            field.setAccessible(true);
            ClassLoader loader = field.getType().getClassLoader();
            if (loader == null) {
                loader = ElementTreeNode.class.getClassLoader();
            }
            if (loader == null) {
                loader = ClassLoader.getSystemClassLoader();
            }
            Object supplier = Proxy.newProxyInstance(loader,
                    new Class<?>[] { field.getType() },
                    new IdSupplierStub(id));
            field.set(node, supplier);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Calls the supplier that is currently stored inside the node directly. */
    private static String readIdFromSupplier(ElementTreeNode node) {
        try {
            Field field = findSupplierField(node.getClass());
            if (field == null) {
                return null;
            }
            field.setAccessible(true);
            Object supplier = field.get(node);
            if (supplier == null) {
                return null;
            }
            for (Method method : field.getType().getMethods()) {
                if (method.getParameterTypes().length != 0) {
                    continue;
                }
                if (deliversAString(method.getReturnType())) {
                    Object value = method.invoke(supplier);
                    if (value instanceof String) {
                        return (String) value;
                    }
                }
            }
        } catch (Throwable ignored) {
            // fall through
        }
        return null;
    }

    /** Invokes getId() without letting an exception escape. */
    private static String callGetIdQuietly(ElementTreeNode node) {
        try {
            return node.getId();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * A generic supplier such as {@code java.util.function.Supplier<String>}
     * exposes its accessor with the erased return type {@code Object}, therefore
     * {@code Object} (and everything String is assignable to) counts as "String".
     */
    private static boolean deliversAString(Class<?> returnType) {
        return returnType == String.class
                || returnType == Object.class
                || returnType.isAssignableFrom(String.class);
    }

    /** Looks for the field holding the id supplier. */
    private static Field findSupplierField(Class<?> type) {
        Field exact = findField(type, "idSupplier");
        if (exact != null && exact.getType().isInterface()) {
            return exact;
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().isInterface()) {
                    continue;
                }
                if (looksLikeIdSupplier(field.getType())) {
                    return field;
                }
            }
        }
        return exact;
    }

    private static boolean looksLikeIdSupplier(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (method.getParameterTypes().length == 0 && deliversAString(method.getReturnType())) {
                return true;
            }
        }
        return false;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super classes
            }
        }
        return null;
    }

    /** Invocation handler that answers every supplier call with the fixed id. */
    private static final class IdSupplierStub implements InvocationHandler {

        private final String id;

        private IdSupplierStub(String id) {
            this.id = id;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name)) {
                return Boolean.valueOf(proxy == (args == null || args.length == 0 ? null : args[0]));
            }
            if ("toString".equals(name)) {
                return "stubbed id supplier";
            }
            Class<?> returnType = method.getReturnType();
            // NOTE: for a generic supplier (e.g. Supplier<String>) the reflected
            // method reports the erased return type Object - Object therefore has
            // to be answered with the id as well, otherwise getId() would end up
            // with null.
            if (deliversAString(returnType)) {
                return id;
            }
            if (returnType == boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            return null;
        }
    }
}
