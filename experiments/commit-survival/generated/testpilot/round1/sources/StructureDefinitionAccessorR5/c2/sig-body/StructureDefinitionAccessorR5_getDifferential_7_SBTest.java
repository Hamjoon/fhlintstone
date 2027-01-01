// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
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
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the structure definition does carry a differential -------------------
        final StructureDefinition structureDefinition = new StructureDefinition();
        final StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        structureDefinition.setDifferential(differential);
        assertTrue("precondition: differential must be present",
                structureDefinition.hasDifferential());

        final IStructureDefinitionDifferentialComponentAccessor expectedAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        Mockito.when(cache.getAccessor(differential,
                        IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(expectedAccessor);

        final StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(structureDefinition, cache);

        final Optional<IStructureDefinitionDifferentialComponentAccessor> result =
                accessor.getDifferential();

        assertNotNull("result must never be null", result);
        assertTrue("differential accessor must be present", result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(expectedAccessor));

        Mockito.verify(cache, Mockito.times(1))
                .getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);

        // --- case 2: the structure definition has no differential -------------------------
        final StructureDefinition withoutDifferential = new StructureDefinition();
        assertFalse("precondition: no differential must be present",
                withoutDifferential.hasDifferential());

        final StructureDefinitionAccessorR5 accessorWithoutDifferential =
                new StructureDefinitionAccessorR5(withoutDifferential, cache);

        final Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult =
                accessorWithoutDifferential.getDifferential();

        assertNotNull("result must never be null", emptyResult);
        assertThat(emptyResult, Matchers.is(Matchers.empty()));
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        Mockito.verify(cache, Mockito.never())
                .getAccessor(withoutDifferential.getDifferential(),
                        IStructureDefinitionDifferentialComponentAccessor.class);
    }
}
