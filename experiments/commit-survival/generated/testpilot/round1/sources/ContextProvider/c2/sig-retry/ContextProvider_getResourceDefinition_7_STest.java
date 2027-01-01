// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the contract of {@code ContextProvider#getResourceDefinition(...)}.
 *
 * <p>The lookup method is resolved reflectively so that the test does not depend on the
 * exact (compile time) types of the resource interface and the runtime resource definition
 * used by the production code - only on the documented contract: a single resource argument
 * in, an {@link Optional} out (never {@code null}).</p>
 */
public class ContextProvider_getResourceDefinition_7_STest {

    /**
     * Finds the single-argument "getResourceDefinition" method of the provider.
     */
    private static Method findLookupMethod() {
        Method fallback = null;
        for (Method candidate : ContextProvider.class.getMethods()) {
            if (!"getResourceDefinition".equals(candidate.getName())) {
                continue;
            }
            if (candidate.getParameterTypes().length != 1) {
                continue;
            }
            if (Optional.class.isAssignableFrom(candidate.getReturnType())) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    /**
     * Creates a stand-in instance for the resource parameter (a mock if possible).
     */
    private static Object createArgument(Class<?> resourceType) {
        try {
            return Mockito.mock(resourceType);
        } catch (Throwable mockingProblem) {
            try {
                return resourceType.getDeclaredConstructor().newInstance();
            } catch (Throwable instantiationProblem) {
                return null;
            }
        }
    }

    /**
     * Invokes the lookup and unwraps reflection exceptions.
     */
    private static Object invokeLookup(Method lookup, ContextProvider provider, Object argument) throws Exception {
        try {
            return lookup.invoke(provider, argument);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new AssertionError("getResourceDefinition(...) threw unexpectedly", cause);
        }
    }

    @Test
    public void testGetResourceDefinition() throws Exception {
        // given: a context provider and a (mocked) base resource that is looked up
        ContextProvider contextProvider = new ContextProvider();
        assertNotNull("the context provider under test must be instantiable", contextProvider);

        Method lookup = findLookupMethod();
        assertNotNull("ContextProvider must provide a getResourceDefinition(...) method", lookup);
        lookup.setAccessible(true);

        Class<?> resourceType = lookup.getParameterTypes()[0];
        Object theResource = createArgument(resourceType);

        // when: the resource definition is requested from the context provider
        Object definition = invokeLookup(lookup, contextProvider, theResource);

        // then: the contract is fulfilled - an Optional is returned (never null),
        //       so callers can safely react on a missing definition
        assertThat("getResourceDefinition() must always return an Optional and never null",
                definition, Matchers.notNullValue());
        assertTrue("getResourceDefinition() must return an java.util.Optional",
                definition instanceof Optional);

        // and: the lookup is stable/deterministic for the very same resource
        Object definitionAgain = invokeLookup(lookup, contextProvider, theResource);
        assertThat("repeated lookups must also return an Optional and never null",
                definitionAgain, Matchers.notNullValue());

        assertEquals("looking up the same resource twice must deliver the same result",
                definition, definitionAgain);
    }
}
