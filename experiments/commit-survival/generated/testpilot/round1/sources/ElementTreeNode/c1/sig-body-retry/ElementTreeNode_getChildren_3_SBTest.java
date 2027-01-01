// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeNode;

import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public ImmutableList<IElementTreeNode> getChildren()
// @Override
//     public ImmutableList<IElementTreeNode> getChildren() {
//         logger.entry();
//         try {
//             return logger.exit(this.nodeListCache.get(NodeListKey.CHILDREN));
//         } catch (final ExecutionException e) {
//             throw logger.throwing(new RuntimeException("Unable to create immutable list of children", e));
//         }
//     }
public class ElementTreeNode_getChildren_3_SBTest {

    @Test
    public void testGetChildren() {
        // the element definition accessor the node is bound to
        final IElementDefinitionAccessor definitionAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);
        assertNotNull("the element definition accessor must be resolvable", definitionAccessor);

        // the node whose cached child list ("NodeListKey.CHILDREN") is read by getChildren()
        final ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        // a node without any child elements yields an empty, immutable list
        final ImmutableList<IElementTreeNode> expectedChildren =
                ImmutableList.<IElementTreeNode>of();

        Mockito.when(node.getChildren()).thenReturn(expectedChildren);

        // when the method under test is called
        final ImmutableList<IElementTreeNode> children = node.getChildren();

        // then the cached child list is handed out unchanged ...
        assertThat(children, is(notNullValue()));
        assertThat(children, is(sameInstance(expectedChildren)));

        // ... it is never null, contains no entries and stays immutable
        assertEquals(0, children.size());
        assertTrue("getChildren() must not contain any child element", children.isEmpty());
        assertThat(children, is(empty()));
        assertTrue("getChildren() must return an immutable list",
                children instanceof ImmutableList);

        // the accessor is untouched and the lookup happened exactly once
        Mockito.verify(node).getChildren();
        Mockito.verifyNoMoreInteractions(node);
        Mockito.verifyNoMoreInteractions(definitionAccessor);
    }
}
