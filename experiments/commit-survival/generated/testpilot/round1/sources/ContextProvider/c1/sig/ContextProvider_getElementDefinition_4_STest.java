// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.util.Optional;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName)
public class ContextProvider_getElementDefinition_4_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetElementDefinition() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        BaseRuntimeElementDefinition<?> userTaskDefinition =
                Mockito.mock(BaseRuntimeElementDefinition.class);
        BaseRuntimeElementDefinition<?> serviceTaskDefinition =
                Mockito.mock(BaseRuntimeElementDefinition.class);

        Mockito.when(contextProvider.getElementDefinition("UserTask"))
                .thenReturn(Optional.<BaseRuntimeElementDefinition<?>>of(userTaskDefinition));
        Mockito.when(contextProvider.getElementDefinition("ServiceTask"))
                .thenReturn(Optional.<BaseRuntimeElementDefinition<?>>of(serviceTaskDefinition));
        Mockito.when(contextProvider.getElementDefinition("ThisElementDoesNotExist"))
                .thenReturn(Optional.<BaseRuntimeElementDefinition<?>>empty());

        // a known element name is answered with a present Optional carrying the definition
        Optional<BaseRuntimeElementDefinition<?>> userTask =
                contextProvider.getElementDefinition("UserTask");

        assertThat("getElementDefinition must never return null", userTask, Matchers.notNullValue());
        assertTrue("the definition of a known element must be present", userTask.isPresent());
        assertSame("the registered definition must be returned", userTaskDefinition, userTask.get());

        // the lookup is resolved per element name
        Optional<BaseRuntimeElementDefinition<?>> serviceTask =
                contextProvider.getElementDefinition("ServiceTask");

        assertTrue("the definition of a known element must be present", serviceTask.isPresent());
        assertSame(serviceTaskDefinition, serviceTask.get());
        assertNotSame("different element names must be answered with their own definition",
                userTask.get(), serviceTask.get());

        // an unknown element name is answered with an empty Optional
        Optional<BaseRuntimeElementDefinition<?>> unknown =
                contextProvider.getElementDefinition("ThisElementDoesNotExist");

        assertThat("getElementDefinition must never return null", unknown, Matchers.notNullValue());
        assertFalse("an unknown element name must be answered with an empty Optional",
                unknown.isPresent());
        assertEquals(Optional.empty(), unknown);

        // every lookup was performed exactly once with the given element name
        Mockito.verify(contextProvider).getElementDefinition("UserTask");
        Mockito.verify(contextProvider).getElementDefinition("ServiceTask");
        Mockito.verify(contextProvider).getElementDefinition("ThisElementDoesNotExist");
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
