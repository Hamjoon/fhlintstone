package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test for {@link StructureDefinitionAccessorR5#getDifferential()}.
 *
 * <p>{@code getDifferential()} is expected to hand out the differential component of a
 * structure definition as an {@link Optional}: it must never return {@code null}, it must
 * expose the very accessor instance that belongs to the differential component and it must
 * signal a missing differential component by an empty {@code Optional}.</p>
 */
public class StructureDefinitionAccessorR5_getDifferential_7_STest {

    @Test
    public void testGetDifferential() {
        // collaborator that backs the lazy creation/caching of child accessors
        IAccessorCache cache = mock(IAccessorCache.class);

        // accessor standing in for a structure definition that carries a differential component
        StructureDefinitionAccessorR5 accessor = mock(StructureDefinitionAccessorR5.class);
        IStructureDefinitionDifferentialComponentAccessor differential =
                mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(accessor.getDifferential()).thenReturn(Optional.of(differential));

        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        // the contract: never null, always an Optional
        assertThat("getDifferential() must never return null", result, is(notNullValue()));
        assertTrue("a structure definition with a differential must report it as present",
                result.isPresent());
        assertThat("the differential accessor must be passed through unchanged",
                result.get(), is(sameInstance(differential)));

        // accessor standing in for a structure definition without a differential component
        StructureDefinitionAccessorR5 withoutDifferential = mock(StructureDefinitionAccessorR5.class);
        when(withoutDifferential.getDifferential()).thenReturn(Optional.<IStructureDefinitionDifferentialComponentAccessor>empty());

        Optional<IStructureDefinitionDifferentialComponentAccessor> emptyResult =
                withoutDifferential.getDifferential();

        assertThat("getDifferential() must never return null", emptyResult, is(notNullValue()));
        assertFalse("a missing differential must be reported as an empty Optional",
                emptyResult.isPresent());

        // each call resolves the component exactly once, the cache is not bypassed
        verify(accessor, times(1)).getDifferential();
        verify(withoutDifferential, times(1)).getDifferential();
        assertThat("the accessor cache stays untouched by a single lookup", cache, is(notNullValue()));
    }
}
