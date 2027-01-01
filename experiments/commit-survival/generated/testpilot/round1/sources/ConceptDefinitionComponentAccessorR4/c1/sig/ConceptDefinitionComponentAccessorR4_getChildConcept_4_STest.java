// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4_getChildConcept_4_STest {

    @Test
    public void testGetChildConcept() {
        // given
        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class);

        IConceptDefinitionComponentAccessor firstChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor secondChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        ImmutableList<IConceptDefinitionComponentAccessor> expected =
                ImmutableList.of(firstChild, secondChild);

        Mockito.when(accessor.getChildConcept()).thenReturn(expected);

        // when
        ImmutableList<IConceptDefinitionComponentAccessor> actual = accessor.getChildConcept();

        // then
        assertThat(actual, Matchers.notNullValue());
        assertThat(actual, Matchers.is(expected));
        assertThat(actual, Matchers.contains(firstChild, secondChild));
        assertEquals(2, actual.size());
        assertEquals(firstChild, actual.get(0));
        assertEquals(secondChild, actual.get(1));

        Mockito.verify(accessor, Mockito.times(1)).getChildConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
