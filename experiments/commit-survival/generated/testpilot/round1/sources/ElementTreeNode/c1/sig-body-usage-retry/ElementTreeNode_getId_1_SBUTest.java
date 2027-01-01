// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class ElementTreeNode_getId_1_SBUTest {

    /** Names of the supplier interfaces that may be used to provide the id. */
    private static final Set<String> SUPPLIER_TYPE_NAMES = new HashSet<>(Arrays.asList(
            "com.google.common.base.Supplier",
            "java.util.function.Supplier"));

    @Test
    public void testGetId() throws Exception {
        // Create an instance without invoking any constructor (fields stay at their defaults)
        // so that only the production code of getId() is exercised.
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("ElementTreeNode instance could not be created", node);

        final Field idSupplierField = findSupplierField(node.getClass());
        assertNotNull("ElementTreeNode must provide an id supplier field", idSupplierField);

        final AtomicInteger counter = new AtomicInteger();

        // getId() delegates to the injected supplier on every invocation
        setFieldValue(idSupplierField, node,
                newSupplier(idSupplierField, args -> "node-id-" + counter.incrementAndGet()));

        assertEquals("node-id-1", node.getId());
        assertEquals("node-id-2", node.getId());
        assertEquals(2, counter.get());

        // The supplier result is returned unchanged, even if it is null
        setFieldValue(idSupplierField, node, newSupplier(idSupplierField, args -> null));
        assertNull(node.getId());
    }

    /**
     * Searches the whole class hierarchy for a field that provides the id (a supplier).
     */
    private static Field findSupplierField(Class<?> type) {
        Field fallback = null;
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!isSupplierType(field.getType())) {
                    continue;
                }
                if ("idSupplier".equals(field.getName())) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static boolean isSupplierType(Class<?> candidate) {
        if (candidate == null) {
            return false;
        }
        if (SUPPLIER_TYPE_NAMES.contains(candidate.getName())
                || java.util.function.Supplier.class.isAssignableFrom(candidate)) {
            return true;
        }
        for (Class<?> current = candidate; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Class<?> iface : current.getInterfaces()) {
                if (SUPPLIER_TYPE_NAMES.contains(iface.getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Creates a supplier instance of exactly the field's type (Guava or JDK supplier)
     * whose {@code get()} is delegated to the given logic.
     */
    private static Object newSupplier(final Field field, final Function<Object[], Object> logic) {
        final Class<?> supplierType = field.getType();
        ClassLoader loader = supplierType.getClassLoader();
        if (loader == null) {
            loader = ClassLoader.getSystemClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[]{supplierType},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "get":
                            return logic.apply(args == null ? new Object[0] : args);
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == (args == null || args.length == 0 ? null : args[0]);
                        case "toString":
                            return "TestSupplier<" + System.identityHashCode(proxy) + ">";
                        default:
                            return null;
                    }
                });
    }

    /**
     * Writes a value into the field, also coping with {@code final} fields.
     */
    private static void setFieldValue(final Field field, final Object target, final Object value)
            throws Exception {
        field.setAccessible(true);

        try {
            field.set(target, value);
            return;
        } catch (IllegalAccessException | RuntimeException plainReflectionFailed) {
            // The field is final - fall back to the lower level strategies below.
        }

        if (setViaVarHandle(field, target, value)) {
            return;
        }
        if (setViaUnsafe(field, target, value)) {
            return;
        }

        fail("Unable to inject a value into the field '" + field.getName() + "'");
    }

    private static boolean setViaVarHandle(final Field field, final Object target, final Object value) {
        try {
            final MethodHandles.Lookup lookup =
                    MethodHandles.privateLookupIn(field.getDeclaringClass(), MethodHandles.lookup());
            final VarHandle handle =
                    lookup.findVarHandle(field.getDeclaringClass(), field.getName(), field.getType());
            handle.set(target, value);
            return true;
        } catch (RuntimeException | ReflectiveOperationException unsupported) {
            return false;
        }
    }

    private static boolean setViaUnsafe(final Field field, final Object target, final Object value) {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            final Object unsafe = theUnsafeField.get(null);

            final Method objectFieldOffset = unsafeClass.getMethod("objectFieldOffset", Field.class);
            final long offset = ((Number) objectFieldOffset.invoke(unsafe, field)).longValue();

            final Method putObject =
                    unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);
            putObject.invoke(unsafe, target, offset, value);
            return true;
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            return false;
        }
    }
}
