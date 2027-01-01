package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class StructureDefinitionAccessorR4_getDifferential_7_STest {

    @Test
    public void testGetDifferential() {
        IAccessorCache accessorCache = mock(IAccessorCache.class);

        // --- case 1: the structure definition carries no differential at all ---
        StructureDefinition withoutDifferential = new StructureDefinition();
        StructureDefinitionAccessorR4 accessorWithoutDifferential =
                new StructureDefinitionAccessorR4(accessorCache, withoutDifferential);

        Optional<IStructureDefinitionDifferentialComponentAccessor> resultWithoutDifferential =
                accessorWithoutDifferential.getDifferential();

        assertNotNull("getDifferential() must always return an Optional", resultWithoutDifferential);
        assertFalse("getDifferential() must be empty when no differential is defined",
                resultWithoutDifferential.isPresent());

        // --- case 2: the structure definition carries a differential ---
        StructureDefinition.DifferentialElement differentialElement = new StructureDefinition.DifferentialElement();
        differentialElement.setPath("StructureDefinition.url");

        StructureDefinition.Differential differential = new StructureDefinition.Differential();
        differential.addElement(differentialElement);

        StructureDefinition withDifferential = new StructureDefinition();
        withDifferential.setDifferential(differential);

        StructureDefinitionAccessorR4 accessorWithDifferential =
                new StructureDefinitionAccessorR4(accessorCache, withDifferential);

        Optional<IStructureDefinitionDifferentialComponentAccessor> resultWithDifferential =
                accessorWithDifferential.getDifferential();

        assertNotNull("getDifferential() must always return an Optional", resultWithDifferential);
        assertTrue("getDifferential() must be present when a differential is defined",
                resultWithDifferential.isPresent());
        assertNotNull("the returned differential accessor must not be null", resultWithDifferential.get());
    }
}
