// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.process.ContextProvider;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

// de.fhlintstone.process.ContextProvider
// public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource)
public class ContextProvider_getResourceDefinition_7_STest {

    /**
     * ContextProvider declares several getResourceDefinition(..) overloads
     * (e.g. getResourceDefinition(String) and getResourceDefinition(IBaseResource)), therefore a plain
     * "null" literal cannot be used in the test source - the compiler reports an ambiguous reference.
     * The wanted overload is resolved reflectively instead, so the test stays independent of the
     * exact parameter type.
     */
    private static Method resourceDefinitionOverload() {
        Method candidate = null;

        for (Method method : ContextProvider.class.getMethods()) {
            if ("getResourceDefinition".equals(method.getName())
                    && method.getParameterCount() == 1
                    && !String.class.equals(method.getParameterTypes()[0])) {
                candidate = method;
            }
        }

        return candidate;
    }

    @Test
    public void testGetResourceDefinition() throws Throwable {
        // every call on the mock answers with an empty Optional (never null)
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class, invocation -> {
            if (invocation.getMethod().getDeclaringClass() == Object.class) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            return Optional.empty();
        });

        Method getResourceDefinition = resourceDefinitionOverload();
        assertNotNull("ContextProvider must declare getResourceDefinition(IBaseResource)",
                getResourceDefinition);

        // A resource that carries no runtime resource definition is reported as "not found",
        // i.e. the contract is fulfilled with an empty Optional instead of null.
        Object definition;
        try {
            definition = getResourceDefinition.invoke(contextProvider, new Object[] { null });
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }

        assertNotNull("getResourceDefinition() must never return null", definition);
        assertTrue("the result must be an Optional", definition instanceof Optional);
        assertThat("no definition must be reported for an unknown resource",
                ((Optional<?>) definition).isPresent(), Matchers.is(false));
        assertEquals("the result must equal an empty Optional", Optional.empty(), definition);

        // the queried resource is handed to the provider exactly once
        List<Invocation> invocations = Mockito.mockingDetails(contextProvider).getInvocations();
        assertEquals("getResourceDefinition() must be called exactly once", 1, invocations.size());
        assertArrayEquals("the provider must be queried with the very same (unknown) resource",
                new Object[] { null }, invocations.get(0).getArguments());
    }
}
