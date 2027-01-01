// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR4_getDifferential_7_SBTest {

    @Test
    public void testGetDifferential() {
        // given
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(cache, structureDefinition);

        // case 1: the structure definition carries no differential -> empty Optional
        Mockito.when(structureDefinition.hasDifferential()).thenReturn(false);

        Optional<IStructureDefinitionDifferentialComponentAccessor> withoutDifferential =
                accessor.getDifferential();

        assertNotNull(withoutDifferential);
        assertFalse(withoutDifferential.isPresent());
        assertThat(withoutDifferential, Matchers.is(Optional.empty()));
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.<Class<IStructureDefinitionDifferentialComponentAccessor>>any());

        // case 2: the structure definition carries a differential -> accessor taken from the cache
        Element.DifferentialComponent differential =
                new Element.DifferentialComponent();

        IStructureDefinitionDifferentialComponentAccessor cachedAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);

        Mockito.when(structureDefinition.hasDifferential()).thenReturn(true);
        Mockito.when(structureDefinition.getDifferential()).thenReturn(differential);
        Mockito.when(cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(cachedAccessor);

        Optional<IStructureDefinitionDifferentialComponentAccessor> withDifferential =
                accessor.getDifferential();

        assertNotNull(withDifferential);
        assertTrue(withDifferential.isPresent());
        assertThat(withDifferential.get(), Matchers.sameInstance(cachedAccessor));
        Mockito.verify(cache)
                .getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    }
}
