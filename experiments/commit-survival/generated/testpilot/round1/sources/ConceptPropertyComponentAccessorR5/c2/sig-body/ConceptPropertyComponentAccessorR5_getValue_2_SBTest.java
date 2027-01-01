// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Questionnaire;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5
// public Optional<ITypeAccessor> getValue()
// @Override
//     public Optional<ITypeAccessor> getValue() {
//         if (this.property.hasValue()) {
//             return Optional.of(getCache().getAccessor(this.property.getValue(), ITypeAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR5_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // ------------------------------------------------------------------
        // given: a concept property that carries a value + a mocked cache
        // ------------------------------------------------------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ITypeAccessor cachedAccessor = Mockito.mock(ITypeAccessor.class);

        Coding coding = new Coding();
        coding.setSystem("http://example.org/fhir/CodeSystem/concept-property");
        coding.setCode("test-code");
        coding.setDisplay("Test Concept Property");

        Questionnaire.QuestionnaireItemComponent.ConceptPropertyComponent property =
                new Questionnaire.QuestionnaireItemComponent.ConceptPropertyComponent();
        property.setValueCoding(coding);

        ConceptPropertyComponentAccessorR5 accessor =
                new ConceptPropertyComponentAccessorR5(property, cache);

        Mockito.when(cache.getAccessor(coding, ITypeAccessor.class)).thenReturn(cachedAccessor);

        // ------------------------------------------------------------------
        // when
        // ------------------------------------------------------------------
        Optional<ITypeAccessor> value = accessor.getValue();

        // ------------------------------------------------------------------
        // then: the cached accessor of the property value is returned
        // ------------------------------------------------------------------
        assertNotNull("getValue() must never return null", value);
        assertTrue("an existing value has to be wrapped into an Optional", value.isPresent());
        assertThat("the accessor delivered by the cache has to be returned",
                value.get(), Matchers.is(Matchers.sameInstance(cachedAccessor)));
        Mockito.verify(cache).getAccessor(coding, ITypeAccessor.class);

        // ------------------------------------------------------------------
        // and: a property without a value results in Optional.empty()
        // ------------------------------------------------------------------
        IAccessorCache unusedCache = Mockito.mock(IAccessorCache.class);
        Questionnaire.QuestionnaireItemComponent.ConceptPropertyComponent emptyProperty =
                new Questionnaire.QuestionnaireItemComponent.ConceptPropertyComponent();
        ConceptPropertyComponentAccessorR5 emptyAccessor =
                new ConceptPropertyComponentAccessorR5(emptyProperty, unusedCache);

        Optional<ITypeAccessor> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertFalse("a missing value must not be wrapped into an Optional", emptyValue.isPresent());
        assertEquals(Optional.empty(), emptyValue);
        Mockito.verify(unusedCache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }
}
