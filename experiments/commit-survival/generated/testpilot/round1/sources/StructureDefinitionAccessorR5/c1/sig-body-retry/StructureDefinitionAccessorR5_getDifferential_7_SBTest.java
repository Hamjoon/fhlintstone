// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
// @Override
//     public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential() {
//         if (this.structureDefinition.hasDifferential()) {
//             return Optional.of(getCache()
//                     .getAccessor(
//                             this.structureDefinition.getDifferential(),
//                             IStructureDefinitionDifferentialComponentAccessor.class));
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getDifferential_7_SBTest {

    @Test
    public void testGetDifferential() {
        // given a structure definition that carries a differential component
        StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.setId("differential");
        differential.addElement(new Element());

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(differential);

        assertTrue("precondition: the differential must be present", structureDefinition.hasDifferential());

        // the cache delivers the accessor for the differential component
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(differentialAccessor);

        StructureDefinitionAccessorR5 accessor = new StructureDefinitionAccessorR5(cache, structureDefinition);

        // when
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        // then the differential accessor is wrapped in a present optional
        assertNotNull("the returned optional must not be null", result);
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.sameInstance(differentialAccessor));
        Mockito.verify(cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);

        // and a structure definition without a differential yields an empty optional
        StructureDefinition withoutDifferential = new StructureDefinition();
        assertFalse("precondition: no differential must be set", withoutDifferential.hasDifferential());

        StructureDefinitionAccessorR5 emptyAccessor = new StructureDefinitionAccessorR5(cache, withoutDifferential);
        Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult = emptyAccessor.getDifferential();

        assertNotNull("the returned optional must not be null", emptyResult);
        assertThat(emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.is(Optional.empty()));
        Mockito.verifyNoMoreInteractions(cache);
    }
}
