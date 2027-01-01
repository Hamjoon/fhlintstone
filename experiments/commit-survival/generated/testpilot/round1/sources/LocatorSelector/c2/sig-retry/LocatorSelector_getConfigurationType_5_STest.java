package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.Configuration;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class LocatorSelector_getConfigurationType_5_STest {

    @Test
    public void testGetConfigurationType() {
        // Arrange: the selector resolves its configuration through the context provider.
        // A plain mock returns Optional.empty() for Optional-returning methods, which makes
        // the selector call Optional.get()/orElseThrow() on an empty value and blow up with
        // NoSuchElementException. Provide a present configuration so the lookup succeeds.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Configuration configuration = Mockito.mock(Configuration.class);
        Mockito.when(configuration.getConfigurationType()).thenReturn("LOCATOR");
        Mockito.when(contextProvider.getConfiguration()).thenReturn(Optional.of(configuration));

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
