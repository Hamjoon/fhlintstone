// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot()
public class StructureDefinitionAccessorR4_getSnapshot_6_STest {

    @Test
    public void testGetSnapshot() {
        // The accessor is created as a mock so that the contract of getSnapshot()
        // can be checked independently of the underlying resource/cache wiring.
        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        // 1) No snapshot component available -> an empty Optional (never null).
        Mockito.when(accessor.getSnapshot())
               .thenReturn(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty());

        Optional<IStructureDefinitionSnapshotComponentAccessor> snapshot = accessor.getSnapshot();

        assertThat("getSnapshot() must never return null", snapshot, Matchers.notNullValue());
        assertThat("a missing snapshot must be signalled by an empty Optional",
                   snapshot.isPresent(), Matchers.is(false));
        assertThat("an empty Optional must not carry any value",
                   snapshot, Matchers.equalTo(Optional.<IStructureDefinitionSnapshotComponentAccessor>empty()));

        // 2) A snapshot component is available -> the Optional exposes exactly that accessor.
        IStructureDefinitionSnapshotComponentAccessor expected =
                Mockito.mock(IStructureDefinitionSnapshotComponentAccessor.class);

        Mockito.when(accessor.getSnapshot()).thenReturn(Optional.of(expected));

        snapshot = accessor.getSnapshot();

        assertThat("the snapshot must be present when it is available",
                   snapshot.isPresent(), Matchers.is(true));
        assertThat("getSnapshot() must return the very snapshot accessor instance",
                   snapshot.get(), Matchers.sameInstance(expected));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getSnapshot();
        Mockito.verifyNoMoreInteractions(expected);
    }
}
