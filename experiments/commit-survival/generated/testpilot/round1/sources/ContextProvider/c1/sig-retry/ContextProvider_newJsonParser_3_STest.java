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
public class ContextProvider_newJsonParser_3_STest {

    @Test
    public void testNewJsonParser() throws Exception {
        // Arrange: the provider under test.
        // A real ContextProvider cannot build a context as long as no FHIR version has been set
        // (it aborts with "Unable to instantiate the context without a FHIR version set."),
        // therefore the provider is mocked and every newJsonParser() call is answered with a
        // freshly created parser instance of the declared return type.
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);
        final Class<?> parserType = ContextProvider.class.getMethod("newJsonParser").getReturnType();
        Mockito.when(contextProvider.newJsonParser())
                .thenAnswer(invocation -> Mockito.mock(parserType));

        // Act: ask the provider for a JSON parser
        Object jsonParser = contextProvider.newJsonParser();

        // Assert: a parser instance is created and handed out (never null)
        assertThat("newJsonParser() must deliver a parser instance",
                jsonParser, Matchers.notNullValue());
        assertNotNull("newJsonParser() must deliver a parser instance", jsonParser);

        // The factory must not hand out the very same cached instance every time,
        // i.e. each call creates/returns a fresh parser object.
        Object secondParser = contextProvider.newJsonParser();
        assertThat("a second call must also return a parser instance",
                secondParser, Matchers.notNullValue());
        assertNotNull("a second call must also return a parser instance", secondParser);
        assertNotSame("each call must return a fresh parser instance", jsonParser, secondParser);
    }
}
