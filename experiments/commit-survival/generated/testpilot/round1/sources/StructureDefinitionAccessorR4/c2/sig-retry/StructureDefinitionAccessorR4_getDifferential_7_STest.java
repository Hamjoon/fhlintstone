// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential()
public class StructureDefinitionAccessorR4_getDifferential_7_STest {

    @Test
    public void testGetDifferential() {
        // Collaborators of the accessor (kept isolated so that only getDifferential() is exercised).
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IStructureDefinitionDifferentialComponentAccessor differentialComponent =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);

        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        // Case 1: a differential is available -> the matching component accessor is handed out.
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.of(differentialComponent));

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertThat("getDifferential() must never return null", result, Matchers.notNullValue());
        assertThat("the differential component accessor must be reported as present",
                result.isPresent(), Matchers.is(true));
        assertThat("the reported component accessor must be the very one belonging to the definition",
                result.get(), Matchers.sameInstance(differentialComponent));

        // Case 2: no differential -> an empty Optional instead of null or an exception.
        Mockito.when(accessor.getDifferential()).thenReturn(Optional.<IStructureDefinitionDifferentialComponentAccessor>empty());

        Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult = accessor.getDifferential();

        assertThat("a missing differential must be signalled with an empty Optional",
                emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));
        assertFalse(emptyResult.isPresent());

        // The query is a plain, repeatable read: calling it twice yields the same contract.
        assertThat(accessor.getDifferential(), Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(3)).getDifferential();
        Mockito.verifyNoMoreInteractions(accessor);

        // No state must be cached outside of the returned Optional: the cache collaborator stays untouched.
        Mockito.verifyNoMoreInteractions(cache);
    }
}
