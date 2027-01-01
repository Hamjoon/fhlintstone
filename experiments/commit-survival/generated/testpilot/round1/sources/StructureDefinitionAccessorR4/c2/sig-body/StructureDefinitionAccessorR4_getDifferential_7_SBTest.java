package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.DifferentialComponent;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class StructureDefinitionAccessorR4_getDifferential_7_SBTest {

    @Test
    public void testGetDifferential() {
        // given
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        DifferentialComponent differential = Mockito.mock(DifferentialComponent.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Mockito.when(structureDefinition.hasDifferential()).thenReturn(true);
        Mockito.when(structureDefinition.getDifferential()).thenReturn(differential);
        Mockito.when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(differentialAccessor);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        // when
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        // then
        assertTrue(result.isPresent());
        assertThat(result, Matchers.is(Optional.of(differentialAccessor)));
        Mockito.verify(cache).getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);

        // and when the structure definition carries no differential at all
        Mockito.when(structureDefinition.hasDifferential()).thenReturn(false);
        Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult = accessor.getDifferential();
        assertFalse(emptyResult.isPresent());
        assertFalse(emptyResult.isPresent());
    }
}
