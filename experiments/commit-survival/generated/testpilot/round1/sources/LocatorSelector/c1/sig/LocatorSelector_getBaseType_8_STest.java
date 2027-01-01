package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link LocatorSelector#getBaseType()}.
 */
public class LocatorSelector_getBaseType_8_STest {

    @Test
    public void testGetBaseType() {
        // Arrange: the selector needs a processing context to resolve the
        // element it points at, therefore a mocked context provider is used.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Act
        Object baseType = locatorSelector.getBaseType();

        // Assert: a base type must be delivered and it must carry a usable name.
        assertNotNull("getBaseType() must deliver a base type", baseType);
        assertThat("the delivered base type must carry a name",
                baseType.toString(), Matchers.not(Matchers.emptyString()));

        // The resolution must be stable, i.e. repeated calls deliver the same base type.
        Object baseTypeAgain = locatorSelector.getBaseType();
        assertNotNull("getBaseType() must be repeatable", baseTypeAgain);
        assertThat("getBaseType() must deliver a consistent base type",
                baseTypeAgain.toString(), Matchers.is(baseType.toString()));
    }
}
