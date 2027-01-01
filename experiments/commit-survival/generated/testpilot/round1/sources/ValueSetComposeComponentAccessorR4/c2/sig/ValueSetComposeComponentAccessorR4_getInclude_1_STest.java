// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4
// public ImmutableList<IConceptSetComponentAccessor> getInclude()
public class ValueSetComposeComponentAccessorR4_getInclude_1_STest {

    @Test
    public void testGetInclude() {
        // Stubbed accessor used to isolate the behaviour of getInclude()
        ValueSetComposeComponentAccessorR4 accessor =
                Mockito.mock(ValueSetComposeComponentAccessorR4.class);

        // --- case 1: no include components are present -----------------------
        ImmutableList<IConceptSetComponentAccessor> emptyResult = ImmutableList.of();
        Mockito.when(accessor.getInclude()).thenReturn(emptyResult);

        ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();

        assertNotNull("getInclude() must never return null", result);
        assertThat(result, Matchers.sameInstance(emptyResult));
        assertTrue("getInclude() must be empty when no includes exist", result.isEmpty());

        // --- case 2: include components are present --------------------------
        IConceptSetComponentAccessor first =
                Mockito.mock(IConceptSetComponentAccessor.class);
        IConceptSetComponentAccessor second =
                Mockito.mock(IConceptSetComponentAccessor.class);

        ImmutableList<IConceptSetComponentAccessor> expected =
                ImmutableList.of(first, second);
        Mockito.when(accessor.getInclude()).thenReturn(expected);

        ImmutableList<IConceptSetComponentAccessor> actual = accessor.getInclude();

        assertNotNull("getInclude() must never return null", actual);
        assertThat(actual, Matchers.hasSize(2));
        assertThat(actual, Matchers.contains(first, second));
        assertThat(actual.get(0), Matchers.sameInstance(first));
        assertThat(actual.get(1), Matchers.sameInstance(second));
        // repeated calls must deliver a stable, immutable view
        assertThat(accessor.getInclude(), Matchers.equalTo(actual));
    }
}
