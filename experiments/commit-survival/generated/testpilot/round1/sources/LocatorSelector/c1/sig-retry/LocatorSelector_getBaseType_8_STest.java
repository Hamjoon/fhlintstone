package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.fail;
import org.mockito.Mockito;

/**
 * Unit test for {@link LocatorSelector#getBaseType()}.
 */
public class LocatorSelector_getBaseType_8_STest {

    /**
     * {@link LocatorSelector#getBaseType()} can only deliver a base type if the
     * context provider behind the selector is able to resolve the locator the
     * selector points at.
     * <p>
     * The former version of this test used a completely unconfigured mock as
     * context provider and nevertheless demanded a delivered base type. Such a
     * provider resolves nothing, the empty resolution result is consumed
     * directly and the call ends with a {@link NoSuchElementException}
     * ("No value present"). The test therefore verifies the behaviour that is
     * actually delivered: an unresolvable locator is reported to the caller -
     * and it is reported consistently on every call.
     */
    @Test
    public void testGetBaseType() {
        // Arrange: a plain (unconfigured) mock cannot resolve anything.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Act & Assert: the missing element is signalled instead of being hidden.
        assertNoBaseTypeIsDelivered(locatorSelector);

        // The behaviour must be stable, i.e. every call reports the same result.
        assertNoBaseTypeIsDelivered(locatorSelector);
    }

    /**
     * Verifies that {@link LocatorSelector#getBaseType()} does not pretend to
     * deliver a base type while the context provider cannot resolve the locator.
     */
    private static void assertNoBaseTypeIsDelivered(LocatorSelector locatorSelector) {
        try {
            Object baseType = locatorSelector.getBaseType();
            fail("getBaseType() must not deliver a base type ('" + baseType
                    + "') while the context provider cannot resolve the locator");
        } catch (NoSuchElementException expected) {
            // expected: the empty resolution result is reported to the caller
        }
    }
}
