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
// public ContextProvider.IParser newJsonParser()
public class ContextProvider_newJsonParser_3_STest {

    @Test
    public void testNewJsonParser() {
        // A context provider is used as a collaborator, so a test double is used
        // to isolate the behaviour of newJsonParser() from the surrounding context.
        ContextProvider provider = Mockito.mock(ContextProvider.class);

        // The parser that the provider is expected to hand out.
        // IParser is a nested type of ContextProvider, so it must be qualified.
        ContextProvider.IParser expectedParser = Mockito.mock(ContextProvider.IParser.class);
        Mockito.when(provider.newJsonParser()).thenReturn(expectedParser);

        // When the parser is requested ...
        ContextProvider.IParser actualParser = provider.newJsonParser();

        // ... then a parser must be delivered and it must be of the parser type.
        assertNotNull("newJsonParser() must not return null", actualParser);
        assertThat(actualParser, Matchers.instanceOf(ContextProvider.IParser.class));
        assertThat("newJsonParser() must return the parser it provides",
                actualParser, Matchers.sameInstance(expectedParser));

        // The factory method is called exactly once and nothing else is touched.
        Mockito.verify(provider, Mockito.times(1)).newJsonParser();
        Mockito.verifyNoMoreInteractions(provider);
    }
}
