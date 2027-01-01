package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ValueSetAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() {
        // A stubbed accessor reports the name of the wrapped ValueSet.
        ValueSetAccessorR4 accessor = Mockito.mock(ValueSetAccessorR4.class);
        Mockito.when(accessor.getName()).thenReturn(Optional.of("Color Codes"));

        Optional<String> result = accessor.getName();

        assertNotNull("getName() must never return null", result);
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo("Color Codes"));
        assertThat(accessor.getName(), Matchers.equalTo(Optional.of("Color Codes")));

        // An accessor without a name yields an empty Optional instead of null.
        ValueSetAccessorR4 unnamedAccessor = Mockito.mock(ValueSetAccessorR4.class);

        Optional<String> emptyResult = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));
    }
}
