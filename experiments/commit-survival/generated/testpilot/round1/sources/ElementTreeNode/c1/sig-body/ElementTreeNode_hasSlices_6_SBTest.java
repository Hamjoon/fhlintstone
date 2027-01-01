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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasSlices()
// @Override
//     public boolean hasSlices() {
//         return !this.sliceNodes.isEmpty();
//     }
public class ElementTreeNode_hasSlices_6_SBTest {

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testHasSlices() throws Exception {
        // Create a node without invoking any constructor (all fields stay uninitialized),
        // so that the behaviour of hasSlices() can be driven purely through its state.
        ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);

        // 1) no slice nodes registered -> hasSlices() must be false
        setSliceNodes(node, newEmptySliceNodes());
        assertFalse("A node without slice nodes must not report slices.", node.hasSlices());

        // 2) register exactly one slice node -> hasSlices() must be true
        Object sliceNodes = readSliceNodes(node);
        ElementTreeNode sliceNode = Mockito.mock(ElementTreeNode.class);
        if (sliceNodes instanceof Map) {
            ((Map) sliceNodes).put("urn:fake:slice:1", sliceNode);
        } else {
            ((Collection) sliceNodes).add(sliceNode);
        }
        assertTrue("A node with at least one slice node must report slices.", node.hasSlices());

        // 3) removing the slice node again -> back to false
        if (sliceNodes instanceof Map) {
            ((Map) sliceNodes).clear();
        } else {
            ((Collection) sliceNodes).clear();
        }
        assertFalse("After all slice nodes have been removed the node must not report slices.",
                node.hasSlices());
    }

    private static Field sliceNodesField() throws NoSuchFieldException {
        Field field = ElementTreeNode.class.getDeclaredField("sliceNodes");
        field.setAccessible(true);
        return field;
    }

    private static void setSliceNodes(ElementTreeNode node, Object value) throws Exception {
        sliceNodesField().set(node, value);
    }

    private static Object readSliceNodes(ElementTreeNode node) throws Exception {
        return sliceNodesField().get(node);
    }

    /**
     * Creates an empty container matching the declared type of the {@code sliceNodes} field.
     */
    private static Object newEmptySliceNodes() throws Exception {
        Class<?> type = sliceNodesField().getType();
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (List.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        return type.newInstance();
    }
}
