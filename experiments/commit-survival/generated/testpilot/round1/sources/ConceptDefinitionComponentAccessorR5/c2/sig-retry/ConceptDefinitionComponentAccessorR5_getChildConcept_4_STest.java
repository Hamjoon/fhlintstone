// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR5_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() {
        // Stubbed accessor whose child concept list is known up front.
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);

        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expectedChildren =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expectedChildren);

        // Exercise the method under test.
        ImmutableList<IConceptDefinitionComponentAccessor> actualChildren = accessor.getChildConcept();

        // The returned list must not be null and must contain exactly the child concepts.
        assertNotNull("getChildConcept() must never return null", actualChildren);
        assertThat(actualChildren, Matchers.sameInstance(expectedChildren));
        assertThat(actualChildren, Matchers.contains(firstChild, secondChild));
        assertEquals(2, actualChildren.size());
        assertTrue(actualChildren.contains(firstChild));
        assertTrue(actualChildren.contains(secondChild));

        // Verify the accessor was asked for its child concepts (first round).
        Mockito.verify(accessor, Mockito.times(1)).getChildConcept();

        // An empty child concept list is reported as such.
        ImmutableList<IConceptDefinitionComponentAccessor> emptyChildren = ImmutableList.of();
        Mockito.reset(accessor);
        Mockito.when(accessor.getChildConcept()).thenReturn(emptyChildren);

        ImmutableList<IConceptDefinitionComponentAccessor> actualEmpty = accessor.getChildConcept();
        assertNotNull(actualEmpty);
        assertThat(actualEmpty, Matchers.empty());
        assertEquals(0, actualEmpty.size());

        // Verify the accessor was asked for its child concepts again.
        // Note: Mockito.reset() clears the recorded invocations, so only the
        // second round of calls is counted here.
        Mockito.verify(accessor, Mockito.times(1)).getChildConcept();
    }
}
