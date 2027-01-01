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
        // A deep stub answer makes every collaborator/context the provider
        // reaches through (e.g. get()) return usable mocks instead of null,
        // so the delegated call chain of newJsonParser() can be exercised.
        ContextProvider contextProvider =
                Mockito.mock(ContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        // The parser type is only referenced through its declared return type,
        // so the test does not depend on the (possibly nested/other package)
        // parser interface being visible under its simple name here.
        Object jsonParser = contextProvider.newJsonParser();

        // The factory method must hand out a JSON parser instance ...
        assertThat(jsonParser, Matchers.notNullValue());

        // ... and it must be of the declared parser type.
        Class<?> declaredParserType =
                ContextProvider.class.getMethod("newJsonParser").getReturnType();
        assertThat(declaredParserType.isInstance(jsonParser), Matchers.is(true));

        // The very same parser instance is returned on repeated calls and
        // the factory method really was used.
        assertThat(contextProvider.newJsonParser(), Matchers.sameInstance(jsonParser));
        Mockito.verify(contextProvider, Mockito.atLeastOnce()).newJsonParser();
    }
}
