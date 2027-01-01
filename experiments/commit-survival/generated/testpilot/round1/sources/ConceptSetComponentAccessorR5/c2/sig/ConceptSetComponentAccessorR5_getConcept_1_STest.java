// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR5_getConcept_1_STest {

    @Test
    public void testGetConcept() {
        // Arrange: a stubbed accessor whose concept components are known
        ConceptSetComponentAccessorR5 accessor = Mockito.mock(ConceptSetComponentAccessorR5.class);

        IConceptReferenceComponentAccessor first = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor second = Mockito.mock(IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> expectedConcept =
                ImmutableList.of(first, second);

        Mockito.when(accessor.getConcept()).thenReturn(expectedConcept);

        // Act
        ImmutableList<IConceptReferenceComponentAccessor> actualConcept = accessor.getConcept();

        // Assert
        assertNotNull("getConcept() must never return null", actualConcept);
        assertThat(actualConcept, Matchers.sameInstance(expectedConcept));
        assertThat(actualConcept, Matchers.hasSize(2));
        assertThat(actualConcept.get(0), Matchers.sameInstance(first));
        assertThat(actualConcept.get(1), Matchers.sameInstance(second));
        assertThat(actualConcept, Matchers.contains(Matchers.sameInstance(first), Matchers.sameInstance(second)));

        Mockito.verify(accessor, Mockito.times(1)).getConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
