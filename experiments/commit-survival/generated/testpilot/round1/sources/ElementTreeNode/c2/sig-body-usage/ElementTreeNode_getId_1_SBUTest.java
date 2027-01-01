// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

public class ElementTreeNode_getId_1_SBUTest {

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
     * First a real constructor is used (if one matches), otherwise a mock
     * instance is created and the supplier field is injected reflectively.
     */
    private static ElementTreeNode createNode(final String id) throws Exception {
        for (final Constructor<?> constructor : ElementTreeNode.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> type = parameterTypes[i];
                if (Supplier.class.isAssignableFrom(type)) {
                    final Supplier<String> supplier = () -> id;
                    arguments[i] = supplier;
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
                return (ElementTreeNode) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        // fallback: create the instance without running a constructor and inject the supplier
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        injectIdSupplier(node, id);
        return node;
    }

    private static void injectIdSupplier(final ElementTreeNode node, final String id) throws Exception {
        // 1) a supplier based field (e.g. idSupplier)
        for (Class<?> current = node.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (Supplier.class.isAssignableFrom(field.getType()) && !Modifier.isStatic(field.getModifiers())) {
                    final Supplier<String> supplier = () -> id;
                    field.setAccessible(true);
                    field.set(node, supplier);
                    return;
                }
            }
        }

        // 2) a plain String id field
        for (Class<?> current = node.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (String.class.equals(field.getType()) && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    field.set(node, id);
                    return;
                }
            }
        }

        throw new IllegalStateException("Could not provide an id for ElementTreeNode");
    }
}
