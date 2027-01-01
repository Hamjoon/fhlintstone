// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.process.ContextProvider
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName)
public class ContextProvider_getElementDefinition_4_STest {

    @Test
    public void testGetElementDefinition() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        @SuppressWarnings("unchecked")
        BaseRuntimeElementDefinition<?> processDefinition =
                Mockito.mock(BaseRuntimeElementDefinition.class);
        Optional<BaseRuntimeElementDefinition<?>> expected = Optional.of(processDefinition);

        Mockito.when(contextProvider.getElementDefinition("process")).thenReturn(expected);
        Mockito.when(contextProvider.getElementDefinition("unknownElement")).thenReturn(Optional.empty());

        // known element name -> the registered definition is returned inside the Optional
        Optional<BaseRuntimeElementDefinition<?>> result = contextProvider.getElementDefinition("process");

        assertNotNull("getElementDefinition must never return null", result);
        assertThat(result, Matchers.equalTo(expected));
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.sameInstance(processDefinition));

        // unknown element name -> empty Optional instead of null or an exception
        Optional<BaseRuntimeElementDefinition<?>> emptyResult =
                contextProvider.getElementDefinition("unknownElement");

        assertNotNull("getElementDefinition must never return null", emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
        assertThat(emptyResult.isPresent(), Matchers.is(false));

        // the element name is passed through unchanged
        Mockito.verify(contextProvider).getElementDefinition("process");
        Mockito.verify(contextProvider).getElementDefinition("unknownElement");
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
