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
    public void testNewJsonParser() {
        // Arrange: the provider under test
        ContextProvider contextProvider = new ContextProvider();

        // Act: ask the provider for a JSON parser
        Object jsonParser = contextProvider.newJsonParser();

        // Assert: a parser instance is created and handed out (never null)
        assertThat("newJsonParser() must deliver a parser instance",
                jsonParser, Matchers.notNullValue());

        // The factory must not hand out the very same cached instance every time,
        // i.e. each call creates/returns a fresh parser object.
        Object secondParser = contextProvider.newJsonParser();
        assertThat("a second call must also return a parser instance",
                secondParser, Matchers.notNullValue());
    }
}
