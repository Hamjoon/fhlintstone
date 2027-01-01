// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ConceptMap.Group.ConceptMapElement.Target.ConceptPropertyComponent;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<ITypeAccessor> getValue()
// @Override
//     public Optional<ITypeAccessor> getValue() {
//         if (this.property.hasValue()) {
//             return Optional.of(getCache().getAccessor(this.property.getValue(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR4_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // --- given: the concept property carries a value -------------------
        CodeableConcept value = new CodeableConcept();
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setValue(value);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ConceptPropertyComponentAccessorR4 cachedAccessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4.class);
        Mockito.doReturn(cachedAccessor)
                .when(cache)
                .getAccessor(Mockito.same(value), Mockito.any());

        ConceptPropertyComponentAccessorR4 underTest =
                new ConceptPropertyComponentAccessorR4(property, cache);

        // --- when ----------------------------------------------------------
        Optional<?> result = underTest.getValue();

        // --- then: the accessor of the property value is handed out --------
        assertThat("getValue() must return a value if the property has one",
                result.isPresent(), Matchers.is(true));
        assertSame("getValue() must return the accessor delivered by the cache",
                cachedAccessor, result.get());
        Mockito.verify(cache).getAccessor(Mockito.same(value), Mockito.any());

        // --- and: a property without a value stays empty -------------------
        IAccessorCache untouchedCache = Mockito.mock(IAccessorCache.class);
        ConceptPropertyComponent emptyProperty = new ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR4 emptyUnderTest =
                new ConceptPropertyComponentAccessorR4(emptyProperty, untouchedCache);

        Optional<?> emptyResult = emptyUnderTest.getValue();

        assertThat("getValue() must stay empty if the property has no value",
                emptyResult.isPresent(), Matchers.is(false));
        Mockito.verifyNoMoreInteractions(untouchedCache);
    }
}
