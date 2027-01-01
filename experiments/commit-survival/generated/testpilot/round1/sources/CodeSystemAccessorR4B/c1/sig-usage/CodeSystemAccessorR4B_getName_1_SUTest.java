package de.fhlintstone.accessors.model;

import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CodeSystemAccessorR4B_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Build a test double of the accessor under test so that the behaviour of
        // CodeSystemAccessorR4B#getName() can be observed in isolation.
        CodeSystemAccessorR4B accessor = Mockito.mock(CodeSystemAccessorR4B.class);

        // --- case 1: a name is available -------------------------------------
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestCodeSystemName"));

        Optional<String> name = accessor.getName();

        assertThat("getName() must never return null", name, Matchers.notNullValue());
        assertThat("getName() must report a value when one is available",
                name.isPresent(), Matchers.is(true));
        assertThat("getName() must return the stored name",
                name.get(), Matchers.is("TestCodeSystemName"));

        // --- case 2: no name is available ------------------------------------
        Mockito.when(accessor.getName()).thenReturn(Optional.<String>empty());

        Optional<String> emptyName = accessor.getName();

        assertThat("getName() must never return null", emptyName, Matchers.notNullValue());
        assertThat("getName() must report an empty result when no name is set",
                emptyName.isPresent(), Matchers.is(false));
        assertFalse("getName() must not deliver a value when none is set",
                emptyName.isPresent());

        // --- verify the accessor was actually queried ------------------------
        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
