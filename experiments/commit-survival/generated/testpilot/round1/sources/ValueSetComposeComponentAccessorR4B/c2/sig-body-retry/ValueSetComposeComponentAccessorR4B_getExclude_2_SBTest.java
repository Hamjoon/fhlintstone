// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import com.google.common.collect.ImmutableList;
import java.util.Collections;
import org.hl7.fhir.r4.model.ValueSetComposeComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B
// public ImmutableList<IConceptSetComponentAccessor> getExclude()
// @Override
//     public ImmutableList<IConceptSetComponentAccessor> getExclude() {
//         return this.composeComponent.getExclude().stream()
//                 .map(exclude -> getCache().getAccessor(exclude, IConceptSetComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ValueSetComposeComponentAccessorR4B_getExclude_2_SBTest {

    @Test
    public void testGetExclude() {
        // given
        ValueSetComposeComponent composeComponent = Mockito.mock(ValueSetComposeComponent.class);
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        ValueSetComposeComponentAccessorR4B accessor =
                new ValueSetComposeComponentAccessorR4B(composeComponent, accessorCache);

        // the compose component carries no exclusion components at all
        Mockito.when(composeComponent.getExclude()).thenReturn(Collections.emptyList());

        // when
        ImmutableList<IConceptSetComponentAccessor> exclude = accessor.getExclude();

        // then
        assertNotNull("getExclude() must never return null", exclude);
        assertThat("without configured exclusions the result must be empty", exclude, Matchers.empty());

        try {
            exclude.add(null);
            fail("getExclude() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // the collected result is an ImmutableList, therefore modification is rejected
        }

        // the exclusion components are read from the wrapped compose component ...
        Mockito.verify(composeComponent).getExclude();
        // ... and no accessor is requested from the cache while the list stays empty
        Mockito.verifyNoMoreInteractions(accessorCache);
    }
}
