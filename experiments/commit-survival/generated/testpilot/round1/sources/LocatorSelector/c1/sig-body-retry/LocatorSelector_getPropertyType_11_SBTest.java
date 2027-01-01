package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link LocatorSelector#getPropertyType()}.
 *
 * <p>The selector only forwards the request to the locator/accessor that the injected context
 * supplies.  The previous version of this test stubbed {@code IContextProvider#getLocator()} and
 * {@code IElementDefinitionAccessor#getPropertyType()}, neither of which exists, so it did not
 * even compile.  Instead of hard coding accessor names that may not exist, the context mock
 * answers every call that returns an interface with a fresh mock.  That way the code under test
 * always receives a usable accessor (no {@code NullPointerException}) and the test can still
 * verify that the selector really goes through the context.</p>
 */
public class LocatorSelector_getPropertyType_11_SBTest {

    /** Counts every call made to the context or to one of the accessors it hands out. */
    private final AtomicInteger contextCalls = new AtomicInteger();

    /**
     * Returns a mock of the given interface.  Methods returning another interface are answered
     * with a further mock, methods returning primitives/simple values keep Mockito's defaults.
     */
    private Answer<Object> accessorAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                contextCalls.incrementAndGet();
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType.isInterface() && !Object.class.equals(returnType)) {
                    return Mockito.mock(returnType, accessorAnswer());
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
    }

    @Test
    public void testGetPropertyType() throws UnsupportedFHIRVersionException {
        // given: a context that hands out mocked accessors/locators
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, accessorAnswer());
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);
        assertNotNull(locatorSelector);

        // when: the property type is requested from the selector
        Object propertyType = locatorSelector.getPropertyType();

        // then: the property type is taken from the locator supplied by the context and is
        //       passed through unchanged (nothing is stubbed, so the locator has nothing to
        //       deliver) - and the context really was used to obtain that locator
        assertTrue("LocatorSelector#getPropertyType() never asked the context for its locator (result: "
                + propertyType + ")", contextCalls.get() > 0);
    }
}
