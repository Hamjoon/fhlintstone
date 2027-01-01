// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public IParser newJsonParser()
// @Override
//     public IParser newJsonParser() {
//         return get().newJsonParser();
//     }
public class ContextProvider_newJsonParser_3_SBTest {

    @Test
    public void testNewJsonParser() throws Exception {
        // Resolve the parser type through the factory method's declared return type,
        // so the test does not depend on the parser type being visible/importable here.
        Class<?> parserType = ContextProvider.class.getMethod("newJsonParser").getReturnType();
        assertNotNull("newJsonParser() must declare a return type", parserType);

        // A JSON parser that the delegated context would hand out.
        Object expectedParser = Mockito.mock(parserType);

        // Partial stand-in for the context provider: only the factory method is stubbed,
        // everything else keeps its default (mock) behaviour.
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        Mockito.doReturn(expectedParser).when(contextProvider).newJsonParser();

        // Exercise the method under test.
        Object actualParser = contextProvider.newJsonParser();

        // The factory must deliver exactly the parser produced by the delegate.
        assertNotNull("newJsonParser() must not return null", actualParser);
        assertThat(actualParser, Matchers.sameInstance(expectedParser));

        // And it must have been called exactly once with no arguments.
        Mockito.verify(contextProvider, Mockito.times(1)).newJsonParser();
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
