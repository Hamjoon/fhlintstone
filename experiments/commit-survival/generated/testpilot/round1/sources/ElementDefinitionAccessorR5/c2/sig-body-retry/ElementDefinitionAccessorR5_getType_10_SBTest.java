// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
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
        // mocked cache that hands out pre-created accessors for the type components
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // the underlying R5 model with two "type" components
        ElementDefinition.TypeRefComponent stringType = new ElementDefinition.TypeRefComponent();
        stringType.setCode("string");
        ElementDefinition.TypeRefComponent integerType = new ElementDefinition.TypeRefComponent();
        integerType.setCode("integer");

        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.addType(stringType);
        elementDefinition.addType(integerType);

        IElementTypeRefComponentAccessor stringAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor integerAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.same(stringType),
                        Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(stringAccessor);
        Mockito.when(cache.getAccessor(Mockito.same(integerType),
                        Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(integerAccessor);

        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(cache, elementDefinition);

        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        // every type component is mapped to exactly one accessor, in original order
        assertNotNull(result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(stringAccessor, integerAccessor));
        assertThat(result.get(0), Matchers.sameInstance(stringAccessor));
        assertThat(result.get(1), Matchers.sameInstance(integerAccessor));

        Mockito.verify(cache).getAccessor(Mockito.same(stringType),
                Mockito.eq(IElementTypeRefComponentAccessor.class));
        Mockito.verify(cache).getAccessor(Mockito.same(integerType),
                Mockito.eq(IElementTypeRefComponentAccessor.class));
    }
}
