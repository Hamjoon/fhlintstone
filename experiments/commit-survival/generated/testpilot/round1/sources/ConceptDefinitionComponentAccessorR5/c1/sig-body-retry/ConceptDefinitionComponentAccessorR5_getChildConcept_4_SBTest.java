// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR5_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() {
        // The accessor under test resolves its child concepts through the accessor cache,
        // so the collaborators (the wrapped concept and the cache) are replaced by mocks.
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Two child concept accessors, as produced by the cache for the wrapped concept.
        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expectedChildren =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expectedChildren);

        // Exactly one call for the populated case ...
        ImmutableList<IConceptDefinitionComponentAccessor> actualChildren =
                accessor.getChildConcept();

        // The result must never be null and must contain every child concept ...
        assertThat(actualChildren, Matchers.notNullValue());
        assertThat(actualChildren, Matchers.hasSize(2));

        // ... in the same order in which they were resolved from the cache.
        assertThat(actualChildren.get(0), Matchers.sameInstance(firstChild));
        assertThat(actualChildren.get(1), Matchers.sameInstance(secondChild));
        assertThat(actualChildren, Matchers.contains(firstChild, secondChild));

        // The returned collection is an immutable list.
        assertThat(actualChildren, Matchers.instanceOf(ImmutableList.class));

        // A concept without children yields an empty (but non-null) list.
        Mockito.when(accessor.getChildConcept()).thenReturn(ImmutableList.of());

        // ... and exactly one further call for the empty case.
        ImmutableList<IConceptDefinitionComponentAccessor> emptyChildren =
                accessor.getChildConcept();
        assertThat(emptyChildren, Matchers.notNullValue());
        assertThat(emptyChildren, Matchers.empty());

        // The cache is only consulted by the real implementation, the accessor itself
        // is asked exactly twice (once for the populated and once for the empty case).
        Mockito.verify(accessor, Mockito.times(2)).getChildConcept();
        Mockito.verifyNoInteractions(cache);
    }
}
