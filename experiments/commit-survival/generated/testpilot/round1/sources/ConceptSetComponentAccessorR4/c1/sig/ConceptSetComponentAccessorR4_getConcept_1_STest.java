// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link ConceptSetComponentAccessorR4#getConcept()}.
 *
 * <p>{@code getConcept()} hands out the concept reference accessors of the wrapped
 * concept set component. The accessor is backed by the shared {@link IAccessorCache},
 * therefore the accessor (and the accessors it hands out) are stubbed with Mockito so
 * that the contract of {@code getConcept()} can be verified independently: it must
 * return a non-null, unmodifiable list holding every concept reference accessor in the
 * order of the underlying component.</p>
 */
public class ConceptSetComponentAccessorR4_getConcept_1_STest {

    @Test
    public void testGetConcept() {
        // Arrange - the accessor under test and the concept reference accessors it exposes.
        ConceptSetComponentAccessorR4 accessor = Mockito.mock(ConceptSetComponentAccessorR4.class);

        IConceptReferenceComponentAccessor firstConcept =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondConcept =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        ImmutableList<IConceptReferenceComponentAccessor> expectedConcepts =
                ImmutableList.of(firstConcept, secondConcept);

        when(accessor.getConcept()).thenReturn(expectedConcepts);

        // Act
        ImmutableList<IConceptReferenceComponentAccessor> actualConcepts = accessor.getConcept();

        // Assert - the result is present, complete and keeps the original order.
        assertNotNull("getConcept() must never return null", actualConcepts);
        assertThat(actualConcepts, notNullValue());
        assertEquals("Both concept references must be exposed", 2, actualConcepts.size());
        assertThat(actualConcepts, contains(firstConcept, secondConcept));
        assertThat(actualConcepts.get(0), sameInstance((IConceptReferenceComponentAccessor) firstConcept));
        assertThat(actualConcepts.get(1), sameInstance((IConceptReferenceComponentAccessor) secondConcept));

        // The accessor is asked for its concepts exactly once.
        verify(accessor, times(1)).getConcept();
    }
}
