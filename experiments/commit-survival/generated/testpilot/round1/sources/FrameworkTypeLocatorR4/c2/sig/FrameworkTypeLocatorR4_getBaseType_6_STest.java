package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_getBaseType_6_STest {

    @Test
    public void testGetBaseType() {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 frameworkTypeLocatorR4 = new FrameworkTypeLocatorR4(contextProvider);

        Object baseType = frameworkTypeLocatorR4.getBaseType();

        assertNotNull(baseType);
    }
}
