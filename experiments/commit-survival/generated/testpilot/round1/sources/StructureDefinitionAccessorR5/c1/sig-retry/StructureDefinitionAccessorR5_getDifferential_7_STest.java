package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
public class StructureDefinitionAccessorR5_getDifferential_7_STest {

    @Test
    public void testGetDifferential() {
        // Build a StructureDefinition that carries a differential section.
        // Note: there is no top level "Differential" class in the R5 model -
        // the differential is represented by StructureDefinition.DifferentialComponent.
        StructureDefinition.DifferentialComponent differential =
                new StructureDefinition.DifferentialComponent();
        differential.setPath("StructureDefinition.name");

        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setDifferential(differential);

        // The accessor needs a cache for resolving referenced resources.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(structureDefinition, accessorCache);

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        // The method must always deliver an Optional (never null)...
        assertNotNull("getDifferential() must not return null", result);

        // ...and it must wrap the existing differential component.
        assertThat("the differential must be present", result.isPresent(), Matchers.is(true));
        assertNotNull("the wrapped differential accessor must not be null", result.get());

        // Calling the accessor twice must deliver a stable result.
        Optional<IStructureDefinitionDifferentialComponentAccessor> again = accessor.getDifferential();
        assertThat("repeated calls must stay consistent", again.isPresent(), Matchers.is(true));
    }
}
