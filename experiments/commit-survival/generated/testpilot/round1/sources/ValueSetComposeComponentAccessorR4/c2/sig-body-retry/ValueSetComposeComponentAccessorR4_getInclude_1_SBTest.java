package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR4_getInclude_1_SBTest {

    @Test
    public void testGetInclude() {
        // given
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ValueSet.ValueSetComposeComponent composeComponent = new ValueSet.ValueSetComposeComponent();
        // NOTE: in the R4 model the include/exclude components are nested directly in
        // ValueSet (ValueSet.IncludeComponent), not in ValueSet.ValueSetComposeComponent
        ValueSet.IncludeComponent include = new ValueSet.IncludeComponent();
        composeComponent.addInclude(include);

        IConceptSetComponentAccessor mappedInclude = Mockito.mock(IConceptSetComponentAccessor.class);
        Mockito.when(cache.getAccessor(include, IConceptSetComponentAccessor.class))
                .thenReturn(mappedInclude);

        ValueSetComposeComponentAccessorR4 accessor =
                new ValueSetComposeComponentAccessorR4(cache, composeComponent);

        // when
        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        // then
        assertNotNull("getInclude() must never return null", result);
        assertEquals(1, result.size());
        assertThat(result, Matchers.contains(mappedInclude));
        assertSame(mappedInclude, result.get(0));
        Mockito.verify(cache).getAccessor(include, IConceptSetComponentAccessor.class);
    }
}
