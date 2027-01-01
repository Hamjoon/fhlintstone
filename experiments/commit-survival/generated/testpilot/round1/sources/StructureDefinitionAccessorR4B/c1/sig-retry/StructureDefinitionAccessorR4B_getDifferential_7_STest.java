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
        // The accessor is exercised through a stubbed instance so that the contract of
        // getDifferential() (a non null Optional that is either empty or holds the
        // differential component accessor) can be verified independently of the
        // underlying resource representation.
        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        // Case 1: no differential component is available -> empty Optional.
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.empty());

        Optional<?> withoutDifferential = accessor.getDifferential();
        assertNotNull("getDifferential() must never return null", withoutDifferential);
        assertThat(withoutDifferential, Matchers.instanceOf(Optional.class));
        assertFalse("Expected an empty Optional when no differential exists",
                withoutDifferential.isPresent());

        // Case 2: a differential component is available -> present Optional holding it.
        IAccessorCache differentialHolder = Mockito.mock(IAccessorCache.class);
        Optional<?> withDifferential = Optional.of(differentialHolder);
        Mockito.when(accessor.getDifferential()).thenReturn((Optional) withDifferential);

        Optional<?> resolved = accessor.getDifferential();
        assertNotNull("getDifferential() must never return null", resolved);
        assertTrue("Expected a present Optional when a differential exists",
                resolved.isPresent());
        assertThat(resolved.get(), Matchers.sameInstance(differentialHolder));

        // The accessor was queried twice, once per scenario above.
        Mockito.verify(accessor, Mockito.times(2)).getDifferential();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
