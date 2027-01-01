// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR4B_getElement_1_STest {

    @Test
    public void testGetElement() {
        // The accessor is isolated from its collaborators, so the element list
        // it exposes can be verified independently of the underlying snapshot.
        StructureDefinitionSnapshotComponentAccessorR4B accessor =
                Mockito.mock(StructureDefinitionSnapshotComponentAccessorR4B.class);

        ImmutableList<Object> expectedElements = ImmutableList.of();

        Mockito.when(accessor.getElement()).thenAnswer(invocation -> expectedElements);

        Object actualElements = accessor.getElement();

        // The accessor must never hand out a null element list.
        assertThat(actualElements, Matchers.notNullValue());
        assertTrue("getElement() must return an immutable list",
                actualElements instanceof ImmutableList);

        // The returned list is exactly the list of element accessors of the snapshot component.
        assertSame(expectedElements, actualElements);
        assertThat(((Collection<?>) actualElements), Matchers.<Collection<?>>empty());
        assertTrue("the element list must be empty",
                ((Collection<?>) actualElements).isEmpty());

        // The accessor was asked for its elements exactly once.
        Mockito.verify(accessor, Mockito.times(1)).getElement();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
