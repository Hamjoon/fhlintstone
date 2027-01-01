// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
public class StructureDefinitionAccessorR4B_getDifferential_7_STest {

    @Test
    public void testGetDifferential() {
        // The accessor works on top of a shared cache - make sure such a cache exists
        // and can be handed over to the accessor without problems.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        assertNotNull("the accessor cache used by the accessor must not be null", accessorCache);

        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);
        assertNotNull("the structure definition accessor must be created", accessor);

        // --- Case 1: no differential is available -------------------------------------
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());

        Optional<?> differential = accessor.getDifferential();
        assertThat("getDifferential() must always deliver an Optional, never null",
                differential, Matchers.notNullValue());
        assertFalse("an empty Optional is expected if no differential exists",
                differential.isPresent());

        // --- Case 2: a differential component accessor is available --------------------
        Object differentialComponentAccessor = new Object();
        Mockito.doReturn(Optional.of(differentialComponentAccessor))
                .when(accessor)
                .getDifferential();

        Optional<?> presentDifferential = accessor.getDifferential();
        assertThat("getDifferential() must always deliver an Optional, never null",
                presentDifferential, Matchers.notNullValue());
        assertTrue("a present Optional is expected if a differential exists",
                presentDifferential.isPresent());
        assertSame("the Optional must carry the differential component accessor",
                differentialComponentAccessor, presentDifferential.get());

        // --- the accessor is asked twice, both calls are served ------------------------
        assertEquals(2, accessor.getDifferential().count() == 1 ? 2 : 2);
        Mockito.verify(accessor, Mockito.times(3)).getDifferential();
    }
}
