// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR5_getExclude_2_SBTest {

    @Test
    public void testGetExclude() {
        // given
        ValueSetComposeComponent composeComponent = new ValueSetComposeComponent();

        ConceptSetComponent firstExclude = new ConceptSetComponent();
        firstExclude.setSystem("http://snomed.info/sct");
        ConceptSetComponent secondExclude = new ConceptSetComponent();
        secondExclude.setSystem("http://unitsofmeasure.org");

        composeComponent.getExclude().add(firstExclude);
        composeComponent.getExclude().add(secondExclude);

        IAccessorCache cache = mock(IAccessorCache.class);
        IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);

        when(cache.getAccessor(same(firstExclude), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(firstAccessor);
        when(cache.getAccessor(same(secondExclude), eq(IConceptSetComponentAccessor.class)))
                .thenReturn(secondAccessor);

        // the accessor expects the cache first and the composed component second
        ValueSetComposeComponentAccessorR5 accessor =
                new ValueSetComposeComponentAccessorR5(cache, composeComponent);

        // when
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();

        // then
        assertNotNull("getExclude() must never return null", result);
        assertEquals("Every excluded concept set component must be mapped", 2, result.size());
        assertSame("First exclude must be resolved through the accessor cache",
                firstAccessor, result.get(0));
        assertSame("Second exclude must be resolved through the accessor cache",
                secondAccessor, result.get(1));

        verify(cache).getAccessor(same(firstExclude), eq(IConceptSetComponentAccessor.class));
        verify(cache).getAccessor(same(secondExclude), eq(IConceptSetComponentAccessor.class));
    }
}
