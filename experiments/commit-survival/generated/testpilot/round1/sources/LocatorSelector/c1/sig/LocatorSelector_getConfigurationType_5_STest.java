// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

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
    public void testGetConfigurationType() throws Exception {
        // Arrange: the selector needs a context provider to determine its configuration.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Act
        Object configurationType = locatorSelector.getConfigurationType();

        // Assert: a concrete configuration type must be reported (never null) and
        // must be reported consistently on repeated invocations.
        assertThat("LocatorSelector must expose a configuration type",
                configurationType, Matchers.notNullValue());
        assertThat("The configuration type must be reported consistently",
                locatorSelector.getConfigurationType(), Matchers.equalTo(configurationType));
    }
}
