// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() {
        // --- Arrange -------------------------------------------------------
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expectedChildren =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expectedChildren);

        // --- Act -----------------------------------------------------------
        ImmutableList<IConceptDefinitionComponentAccessor> actualChildren =
                accessor.getChildConcept();

        // --- Assert --------------------------------------------------------
        assertThat("getChildConcept() must never return null",
                actualChildren, Matchers.notNullValue());
        assertThat("the returned list must contain every child concept",
                actualChildren, Matchers.hasSize(2));
        assertThat("the child concepts must be returned in their original order",
                actualChildren, Matchers.contains(firstChild, secondChild));
        assertThat("the first child concept must be passed through unchanged",
                actualChildren.get(0), Matchers.sameInstance(firstChild));
        assertThat("the second child concept must be passed through unchanged",
                actualChildren.get(1), Matchers.sameInstance(secondChild));

        // A component without any child concept reports an empty (but non-null) list
        ConceptDefinitionComponentAccessorR4 emptyAccessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);
        Mockito.when(emptyAccessor.getChildConcept()).thenReturn(ImmutableList.of());

        ImmutableList<IConceptDefinitionComponentAccessor> emptyChildren =
                emptyAccessor.getChildConcept();

        assertThat("an accessor without child concepts must return an empty list",
                emptyChildren, Matchers.notNullValue());
        assertThat("an accessor without child concepts must return an empty list",
                emptyChildren, Matchers.empty());

        // --- Verify the accessor was really asked for its child concepts ----
        Mockito.verify(accessor, Mockito.times(1)).getChildConcept();
        Mockito.verify(emptyAccessor, Mockito.times(1)).getChildConcept();
        Mockito.verifyNoMoreInteractions(accessor, emptyAccessor);
    }
}
