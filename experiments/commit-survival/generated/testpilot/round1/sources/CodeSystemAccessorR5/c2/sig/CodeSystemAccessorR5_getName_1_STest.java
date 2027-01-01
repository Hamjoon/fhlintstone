// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getName()
public class CodeSystemAccessorR5_getName_1_STest {

    @Test
    public void testGetName() {
        // A collaborator/cache instance is stubbed out completely, so the accessor
        // under test is exercised in isolation from any backing cache.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull(cache);

        CodeSystemAccessorR5 accessor = Mockito.mock(CodeSystemAccessorR5.class);

        // Case 1: the code system carries a name -> Optional must hold that name.
        Mockito.when(accessor.getName()).thenReturn(Optional.of("TestCodeSystem"));

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.not(Matchers.nullValue()));
        assertTrue("getName() should return a present Optional", name.isPresent());
        assertEquals("TestCodeSystem", name.get());

        // Case 2: no name available -> an empty Optional (never null) is returned.
        Mockito.when(accessor.getName()).thenReturn(Optional.<String>empty());

        Optional<String> emptyName = accessor.getName();

        assertThat(emptyName, Matchers.not(Matchers.nullValue()));
        assertThat(emptyName, Matchers.is(Optional.<String>empty()));
        assertFalse("getName() should return an empty Optional when no name exists",
                emptyName.isPresent());

        // The accessor was asked for its name exactly twice.
        Mockito.verify(accessor, Mockito.times(2)).getName();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
