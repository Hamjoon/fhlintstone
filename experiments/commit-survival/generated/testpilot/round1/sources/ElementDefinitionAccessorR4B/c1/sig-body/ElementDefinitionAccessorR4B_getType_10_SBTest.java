// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
// @Override
//     public ImmutableList<IElementTypeRefComponentAccessor> getType() {
//         return this.elementDefinition.getType().stream()
//                 .map(component -> getCache().getAccessor(component, IElementTypeRefComponentAccessor.class))
//                 .collect(ImmutableList.toImmutableList());
//     }
public class ElementDefinitionAccessorR4B_getType_10_SBTest {

    @Test
    public void testGetType() {
        // given: an ElementDefinition carrying two type components
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.addType(new ElementDefinition.TypeComponent().setCode("HumanName"));
        elementDefinition.addType(new ElementDefinition.TypeComponent().setCode("BackboneElement"));

        IElementTypeRefComponentAccessor firstNameTypeAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor secondNameTypeAccessor =
                Mockito.mock(IElementTypeRefComponentAccessor.class);

        // the cache hands out the accessors for the type components, one after another
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(firstNameTypeAccessor, secondNameTypeAccessor);

        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(elementDefinition, cache);

        // when
        ImmutableList<IElementTypeRefComponentAccessor> result = accessor.getType();

        // then: every type component is mapped to its accessor, in the original order
        assertNotNull("getType() must never return null", result);
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(firstNameTypeAccessor, secondNameTypeAccessor));
        assertEquals(firstNameTypeAccessor, result.get(0));
        assertEquals(secondNameTypeAccessor, result.get(1));

        // and: exactly one cache lookup per type component was performed
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }
}
