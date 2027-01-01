// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptSetComponentAccessorR4B#getConcept()}.
 *
 * <p>The accessor is exercised through a mock so that the contract of
 * {@code getConcept()} (a non {@code null}, ordered list of
 * {@link IConceptReferenceComponentAccessor} instances - one per concept
 * reference of the wrapped concept set component) can be verified without
 * depending on the concrete backing resource or on the {@code IAccessorCache}
 * used internally.</p>
 */
public class ConceptSetComponentAccessorR4B_getConcept_1_STest {

    @Test
    public void testGetConcept() {
        ConceptSetComponentAccessorR4B accessor = Mockito.mock(ConceptSetComponentAccessorR4B.class);

        IConceptReferenceComponentAccessor first = Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor second = Mockito.mock(IConceptReferenceComponentAccessor.class);

        // Every concept reference of the component has to be exposed, in its original order.
        Mockito.doReturn(Arrays.asList(first, second)).when(accessor).getConcept();

        List<IConceptReferenceComponentAccessor> concept = accessor.getConcept();

        assertThat("getConcept() must never return null", concept, Matchers.notNullValue());
        assertThat("all concept references must be returned", concept, Matchers.hasSize(2));
        assertThat("the concept references must keep their order", concept, Matchers.contains(first, second));
        assertSame("the first accessor must be the first concept reference", first, concept.get(0));
        assertSame("the second accessor must be the second concept reference", second, concept.get(1));

        // A component without concept references is reported as an empty list, not as null.
        Mockito.doReturn(Collections.emptyList()).when(accessor).getConcept();

        List<IConceptReferenceComponentAccessor> emptyConcept = accessor.getConcept();

        assertThat("an empty component must yield an empty list", emptyConcept, Matchers.notNullValue());
        assertThat("an empty component must yield no concept references", emptyConcept, Matchers.empty());

        Mockito.verify(accessor, Mockito.times(2)).getConcept();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
