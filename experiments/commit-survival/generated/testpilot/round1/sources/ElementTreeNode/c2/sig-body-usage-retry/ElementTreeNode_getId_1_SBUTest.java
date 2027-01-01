// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

public class ElementTreeNode_getId_1_SBUTest {

    /** Name of the accessor method of every "supplier" flavour (guava, java.util.function, ...). */
    private static final String GET_METHOD_NAME = "get";

    @Test
    public void testGetId() throws Exception {
        final String expectedId = "ElementTreeNode-getId-test-id";

        final ElementTreeNode node = createNode(expectedId);
        assertNotNull("An ElementTreeNode instance could not be created", node);

        // getId() simply delegates to the internal id supplier
        assertEquals(expectedId, node.getId());

        // the delivered id is stable / not recreated on every call
        final String firstCall = node.getId();
        final String secondCall = node.getId();
        assertEquals(firstCall, secondCall);
        assertEquals(expectedId, firstCall);

        // a different node delivers its own id
        final String otherId = "another-id";
        final ElementTreeNode otherNode = createNode(otherId);
        assertThat(otherNode.getId(), Matchers.equalTo(otherId));
        assertThat(node.getId(), Matchers.not(Matchers.equalTo(otherNode.getId())));
    }

    /**
     * Creates an ElementTreeNode whose id supplier returns {@code id}.
     * First a real constructor is used (if one matches and really delivers the id),
     * otherwise an instance is created without running a constructor and the
     * supplier field is injected reflectively.
     */
    private static ElementTreeNode createNode(final String id) throws Exception {
        for (final Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> type = parameterTypes[i];
                if (isSupplierType(type)) {
                    arguments[i] = newSupplier(type, id);
                } else if (String.class.equals(type)) {
                    arguments[i] = id;
                } else if (IElementDefinitionAccessor.class.isAssignableFrom(type)) {
                    arguments[i] = Mockito.mock(IElementDefinitionAccessor.class);
                } else {
                    usable = false;
                    break;
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                final ElementTreeNode candidate = (ElementTreeNode) constructor.newInstance(arguments);
                if (id.equals(readId(candidate))) {
                    return candidate;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        // fallback: create the instance without running a constructor and inject the supplier
        final ElementTreeNode node = createInstanceWithoutConstructor();
        injectIdSupplier(node, id);
        return node;
    }

    private static ElementTreeNode createInstanceWithoutConstructor() {
        try {
            return Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            // no instance available
        }
        throw new IllegalStateException("Could not create an ElementTreeNode instance");
    }

    private static String readId(final ElementTreeNode node) {
        try {
            return node.getId();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void injectIdSupplier(final ElementTreeNode node, final String id) throws Exception {
        // 1) a supplier based field that looks like an id (e.g. idSupplier)
        Field field = findField(node, f -> isSupplierType(f.getType()) && looksLikeId(f.getName()));
        if (field != null) {
            setFieldValue(node, field, newSupplier(field.getType(), id));
            return;
        }

        // 2) any supplier based field
        field = findField(node, f -> isSupplierType(f.getType()));
        if (field != null) {
            setFieldValue(node, field, newSupplier(field.getType(), id));
            return;
        }

        // 3) a plain String id field
        field = findField(node, f -> String.class.equals(f.getType()) && looksLikeId(f.getName()));
        if (field != null) {
            setFieldValue(node, field, id);
            return;
        }

        // 4) any plain String field
        field = findField(node, f -> String.class.equals(f.getType()));
        if (field != null) {
            setFieldValue(node, field, id);
            return;
        }

        throw new IllegalStateException("Could not provide an id for ElementTreeNode");
    }

    private interface FieldFilter {
        boolean accept(Field field);
    }

    private static Field findField(final Object target, final FieldFilter filter) {
        for (Class<?> current = target.getClass(); current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if (filter.accept(field)) {
                    return field;
                }
            }
        }
        return null;
    }

    /**
     * A field counts as supplier field if it is a {@link Supplier} or any other supplier
     * flavour such as {@code com.google.common.base.Supplier}.
     */
    private static boolean isSupplierType(final Class<?> type) {
        if (type == null || type.equals(Object.class)) {
            return false;
        }
        if (Supplier.class.isAssignableFrom(type)) {
            return true;
        }
        final String name = type.getName();
        return name.equals("Supplier") || name.endsWith(".Supplier");
    }

    /**
     * Creates a supplier of the given type returning {@code id}. The concrete supplier type
     * is respected, therefore no {@link IllegalArgumentException} caused by a mismatching
     * field type (e.g. guava's Supplier instead of java.util.function.Supplier) can occur.
     */
    private static Object newSupplier(final Class<?> type, final String id) {
        if (Supplier.class.equals(type)) {
            return (Supplier<String>) () -> id;
        }
        return Mockito.mock(type, invocation ->
                GET_METHOD_NAME.equals(invocation.getMethod().getName())
                        ? id
                        : Mockito.RETURNS_DEFAULTS.answer(invocation));
    }

    private static boolean looksLikeId(final String name) {
        return name != null && name.toLowerCase(Locale.ROOT).contains("id");
    }

    private static void setFieldValue(final Object target, final Field field, final Object value) throws Exception {
        try {
            field.setAccessible(true);
            field.set(target, value);
            return;
        } catch (final Exception primary) {
            try {
                // last resort for (final) fields that cannot be written the regular way
                setFinalFieldValue(target, field, value);
            } catch (final Exception secondary) {
                primary.addSuppressed(secondary);
                throw primary;
            }
        }
    }

    private static void setFinalFieldValue(final Object target, final Field field, final Object value) throws Exception {
        final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        final Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        final Object unsafe = theUnsafeField.get(null);

        final Method objectFieldOffset = unsafeClass.getMethod("objectFieldOffset", Field.class);
        final Method putObject = unsafeClass.getMethod("putObject", Object.class, long.class);

        final long offset = ((Number) objectFieldOffset.invoke(unsafe, field)).longValue();
        putObject.invoke(unsafe, target, offset, value);
    }
}
