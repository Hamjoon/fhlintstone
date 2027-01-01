// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getConfigurationType()
public class LocatorSelector_getConfigurationType_5_STest {

    @Test
    public void testGetConfigurationType() {
        // Arrange: the selector only needs its context provider to be resolvable.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Act: ask the selector which configuration type it serves.
        Object configurationType = locatorSelector.getConfigurationType();

        // Assert: a configuration type is always reported and stays stable per instance.
        assertThat("LocatorSelector must report a configuration type",
                configurationType, Matchers.notNullValue());
        assertThat("getConfigurationType() must be deterministic",
                locatorSelector.getConfigurationType(), Matchers.is(configurationType));
    }
}
