package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ConceptMap;
import org.hl7.fhir.r4b.model.UriElement;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR4B_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // given - a cache that hands out the accessor for the wrapped value
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given - a property component that carries a value
        final ConceptMap.Group.Concept.ConceptPropertyComponent propertyWithValue =
                new ConceptMap.Group.Concept.ConceptPropertyComponent();
        propertyWithValue.setValue(new UriElement("http://example.org/fhir/Patient/example"));

        final ITypeAccessor expectedAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(propertyWithValue.getValue(), ITypeAccessor.class))
                .thenReturn(expectedAccessor);

        final ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(propertyWithValue, cache);

        // when
        final Optional<ITypeAccessor> result = accessor.getValue();

        // then - the cached accessor of the value is returned
        assertTrue("A present value must lead to a present result.", result.isPresent());
        assertSame(expectedAccessor, result.get());
        assertThat(result, contains(sameInstance(expectedAccessor)));

        // and - a property component without a value leads to an empty result
        final ConceptMap.Group.Concept.ConceptPropertyComponent propertyWithoutValue =
                new ConceptMap.Group.Concept.ConceptPropertyComponent();
        assertFalse("The fixture must not carry a value.", propertyWithoutValue.hasValue());

        final ConceptPropertyComponentAccessorR4B emptyAccessor =
                new ConceptPropertyComponentAccessorR4B(propertyWithoutValue, cache);

        final Optional<ITypeAccessor> emptyResult = emptyAccessor.getValue();

        assertNotNull(emptyResult);
        assertFalse("A missing value must lead to an empty result.", emptyResult.isPresent());
        assertThat(emptyResult, is(empty()));
    }
}
