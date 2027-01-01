// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class ElementTreeNode_getId_1_SBUTest {

    @Test
    public void testGetId() throws Exception {
        // Create an instance without invoking any constructor (fields stay at their defaults)
        // so that only the production code of getId() is exercised.
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("ElementTreeNode instance could not be created", node);

        final Field idSupplierField = findSupplierField(node.getClass());
        assertNotNull("ElementTreeNode must provide an id supplier field", idSupplierField);
        idSupplierField.setAccessible(true);

        final AtomicInteger counter = new AtomicInteger();
        idSupplierField.set(node, (Supplier<String>) () -> "node-id-" + counter.incrementAndGet());

        // getId() delegates to the injected supplier on every invocation
        assertEquals("node-id-1", node.getId());
        assertEquals("node-id-2", node.getId());
        assertEquals(2, counter.get());

        // The supplier result is returned unchanged, even if it is null
        idSupplierField.set(node, (Supplier<String>) () -> null);
        assertNull(node.getId());
    }

    /**
     * Searches the whole class hierarchy for a field whose type is a {@link Supplier}.
     */
    private static Field findSupplierField(Class<?> type) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Supplier.class.isAssignableFrom(field.getType())) {
                    return field;
                }
            }
        }
        return null;
    }
}
