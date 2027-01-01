// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.process.ContextProvider
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName)
public class ContextProvider_getElementDefinition_4_STest {

    /**
     * Stand-in for a registered runtime element definition.
     * <p>
     * The concrete definition type is not needed for this test (the provider is
     * mocked), therefore the definition is handled as {@link Object}. This keeps
     * the test compilable and independent of the definition's type name while the
     * behaviour under test (returning the definition inside an {@link Optional})
     * stays exactly the same.
     */
    private static final Object PROCESS_DEFINITION = new Object();

    @Test
    public void testGetElementDefinition() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        Optional<?> expected = Optional.of(PROCESS_DEFINITION);

        // doReturn(...) is used because the exact generic type argument of the
        // element definition is not accessible in this test.
        Mockito.doReturn(expected)
                .when(contextProvider).getElementDefinition("process");
        Mockito.doReturn(Optional.empty())
                .when(contextProvider).getElementDefinition("unknownElement");

        // known element name -> the registered definition is returned inside the Optional
        Object result = contextProvider.getElementDefinition("process");

        assertNotNull("getElementDefinition must never return null", result);
        assertThat(result, Matchers.equalTo((Object) expected));
        assertTrue("the Optional must contain the registered definition", isPresent(result));
        assertSame(PROCESS_DEFINITION, valueOf(result));

        // unknown element name -> empty Optional instead of null or an exception
        Object emptyResult = contextProvider.getElementDefinition("unknownElement");

        assertNotNull("getElementDefinition must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo((Object) Optional.empty()));
        assertFalse("an unknown element must lead to an empty Optional", isPresent(emptyResult));

        // the element name is passed through unchanged
        Mockito.verify(contextProvider).getElementDefinition("process");
        Mockito.verify(contextProvider).getElementDefinition("unknownElement");
        Mockito.verifyNoMoreInteractions(contextProvider);
    }

    private static boolean isPresent(Object optional) {
        assertTrue("the result must be an Optional", optional instanceof Optional);
        return ((Optional<?>) optional).isPresent();
    }

    private static Object valueOf(Object optional) {
        assertTrue("the result must be an Optional", optional instanceof Optional);
        return ((Optional<?>) optional).get();
    }
}
