// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getBaseType()
public class LocatorSelector_getBaseType_8_STest {

    @Test
    public void testGetBaseType() throws UnsupportedFHIRVersionException {
        // given: a selector that is wired against its only collaborator
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // when: the base type is requested
        Object baseType = locatorSelector.getBaseType();

        // then: a base type is resolved ...
        assertThat(baseType, Matchers.notNullValue());

        // ... and resolving it repeatedly yields the very same (stable) result
        assertThat(locatorSelector.getBaseType(), Matchers.sameInstance(baseType));

        // the lookup must not touch the mocked collaborator's state
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
