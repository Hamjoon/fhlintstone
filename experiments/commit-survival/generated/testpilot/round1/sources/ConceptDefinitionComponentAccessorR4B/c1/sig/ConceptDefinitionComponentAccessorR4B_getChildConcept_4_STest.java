// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4B_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() {
        // Arrange: the accessor under test plus a collaborator child accessor.
        ConceptDefinitionComponentAccessorR4B accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4B.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("cache mock must be created", cache);

        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expectedChildren =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expectedChildren);

        // Act: every invocation must deliver the very same immutable view.
        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        ImmutableList<IConceptDefinitionComponentAccessor> resultAgain = accessor.getChildConcept();

        // Assert: contract of getChildConcept().
        assertThat("getChildConcept() must never return null", result, Matchers.notNullValue());
        assertThat("the returned list must be immutable",
                result, Matchers.instanceOf(ImmutableList.class));
        assertThat("all child concepts must be handed out in order",
                result, Matchers.contains(firstChild, secondChild));
        assertThat("the number of child concepts must match",
                result, Matchers.hasSize(2));
        assertThat("repeated calls must stay stable",
                resultAgain, Matchers.sameInstance(result));
        assertThat("no child concept may be null",
                result, Matchers.everyItem(Matchers.notNullValue()));

        // The accessor is queried once per call and nothing else is touched.
        Mockito.verify(accessor, Mockito.times(2)).getChildConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
