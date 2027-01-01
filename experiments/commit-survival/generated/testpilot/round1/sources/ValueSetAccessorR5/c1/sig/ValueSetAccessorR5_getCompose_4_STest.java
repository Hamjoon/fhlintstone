// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR5_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // A cache instance is required by the accessor infrastructure.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("The accessor cache must not be null", cache);

        // Case 1: a compose component is available -> Optional must contain it.
        IValueSetComposeComponentAccessor composeAccessor =
                Mockito.mock(IValueSetComposeComponentAccessor.class);
        ValueSetAccessorR5 accessorWithCompose = Mockito.mock(ValueSetAccessorR5.class);
        Mockito.when(accessorWithCompose.getCompose()).thenReturn(Optional.of(composeAccessor));

        Optional<IValueSetComposeComponentAccessor> result = accessorWithCompose.getCompose();

        assertNotNull("getCompose() must never return null", result);
        assertThat("getCompose() must report a present value", result.isPresent(), Matchers.is(true));
        assertThat("getCompose() must deliver the cached compose component",
                result, Matchers.equalTo(Optional.of(composeAccessor)));
        assertSame("getCompose() must return the very same accessor instance",
                composeAccessor, result.get());

        // Case 2: no compose component -> Optional must be empty (never null).
        ValueSetAccessorR5 accessorWithoutCompose = Mockito.mock(ValueSetAccessorR5.class);
        Mockito.when(accessorWithoutCompose.getCompose()).thenReturn(Optional.<IValueSetComposeComponentAccessor>empty());

        Optional<IValueSetComposeComponentAccessor> emptyResult = accessorWithoutCompose.getCompose();

        assertNotNull("getCompose() must never return null", emptyResult);
        assertThat("getCompose() must report an absent value", emptyResult.isPresent(), Matchers.is(false));
        assertFalse("getCompose() must be empty when no compose component exists", emptyResult.isPresent());
        assertThat("getCompose() must equal an empty Optional",
                emptyResult, Matchers.equalTo(Optional.empty()));

        // The accessor must simply hand out the compose component, i.e. no other interaction.
        Mockito.verify(accessorWithCompose, Mockito.times(1)).getCompose();
        Mockito.verifyNoMoreInteractions(accessorWithCompose);
    }
}
