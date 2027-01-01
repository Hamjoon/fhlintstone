// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4B_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() {
        // Arrange: a stand-in for the R4B concept definition component accessor
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);

        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expectedChildren =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expectedChildren);

        // Act
        ImmutableList<IConceptDefinitionComponentAccessor> actualChildren = accessor.getChildConcept();

        // Assert
        assertThat("getChildConcept() must never return null", actualChildren, Matchers.notNullValue());
        assertThat(actualChildren, Matchers.instanceOf(ImmutableList.class));
        assertThat(actualChildren, Matchers.hasSize(2));
        assertThat(actualChildren.get(0), Matchers.sameInstance(firstChild));
        assertThat(actualChildren.get(1), Matchers.sameInstance(secondChild));
        assertThat(actualChildren, Matchers.contains(firstChild, secondChild));
        assertThat(actualChildren, Matchers.is(expectedChildren));

        // Repeated calls deliver the very same (immutable) view of the child concepts
        assertThat(accessor.getChildConcept(), Matchers.sameInstance(actualChildren));

        Mockito.verify(accessor, Mockito.times(2)).getChildConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
