package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ConceptMap;
import org.hl7.fhir.r4b.model.UriType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import org.mockito.Mockito;

public class ConceptPropertyComponentAccessorR4B_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // given - a cache that hands out the accessor for the wrapped value
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // given - a property component that carries a value
        // NOTE: in the R4B model the "value" element of a ConceptPropertyComponent
        //       is of type UriType (there is no class named UriElement).
        final ConceptMap.Group.Concept.ConceptPropertyComponent propertyWithValue =
                new ConceptMap.Group.Concept.ConceptPropertyComponent();
        propertyWithValue.setValue(new UriType("http://example.org/fhir/Patient/example"));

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
        assertThat(result.get(), is(sameInstance(expectedAccessor)));

        // and - a property component without a value leads to an empty result
        final ConceptMap.Group.Concept.ConceptPropertyComponent propertyWithoutValue =
                new ConceptMap.Group.Concept.ConceptPropertyComponent();
        assertFalse("The fixture must not carry a value.", propertyWithoutValue.hasValue());

        final ConceptPropertyComponentAccessorR4B emptyAccessor =
                new ConceptPropertyComponentAccessorR4B(propertyWithoutValue, cache);

        final Optional<ITypeAccessor> emptyResult = emptyAccessor.getValue();

        assertNotNull(emptyResult);
        assertFalse("A missing value must lead to an empty result.", emptyResult.isPresent());
        assertThat(emptyResult.isPresent(), is(false));
    }
}
