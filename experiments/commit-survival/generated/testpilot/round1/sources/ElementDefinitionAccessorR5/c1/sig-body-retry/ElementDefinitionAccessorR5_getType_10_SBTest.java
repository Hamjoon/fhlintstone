// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Arrays;

import com.google.common.collect.ImmutableList;

import org.hl7.fhir.r5.model.ElementDefinition;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
// @Override
//     public ImmutableList<IElementTypeRefComponentAccessor> getType() {
//         return this.elementDefinition.getType().stream()
//                 .map(component -> getCache().getAccessor(component, IElementTypeRefComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ElementDefinitionAccessorR5_getType_10_SBTest {

    @Test
    public void testGetType() {
        // --- given ---------------------------------------------------------
        ElementDefinition.TypeRefComponent stringType = new ElementDefinition.TypeRefComponent();
        stringType.setCode("string");

        ElementDefinition.TypeRefComponent observationType = new ElementDefinition.TypeRefComponent();
        observationType.setCode("observation");

        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setType(Arrays.asList(stringType, observationType));

        IElementTypeRefComponentAccessor stringAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor observationAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(stringType, IElementTypeRefComponentAccessor.class))
               .thenReturn(stringAccessor);
        Mockito.when(cache.getAccessor(observationType, IElementTypeRefComponentAccessor.class))
               .thenReturn(observationAccessor);

        // The constructor of ElementDefinitionAccessorR5 expects the cache first
        // and the wrapped element afterwards.
        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(cache, elementDefinition);

        // --- when ----------------------------------------------------------
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        // --- then ----------------------------------------------------------
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.hasSize(2));
        assertSame(stringAccessor, result.get(0));
        assertSame(observationAccessor, result.get(1));

        Mockito.verify(cache).getAccessor(stringType, IElementTypeRefComponentAccessor.class);
        Mockito.verify(cache).getAccessor(observationType, IElementTypeRefComponentAccessor.class);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
