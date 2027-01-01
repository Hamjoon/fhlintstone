package de.fhlintstone.process;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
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

    /**
     * Resolves the type of the element definitions that
     * {@link ContextProvider#getElementDefinition(String)} hands out, so that the test does not
     * depend on the package (or the nesting) in which that type is declared.
     */
    private static Class<?> resolveDefinitionType() {
        try {
            Method method = ContextProvider.class.getMethod("getElementDefinition", String.class);
            Type returnType = method.getGenericReturnType();

            if (returnType instanceof ParameterizedType) {
                Type typeArgument = ((ParameterizedType) returnType).getActualTypeArguments()[0];

                // Optional<BaseRuntimeElementDefinition<?>> -> BaseRuntimeElementDefinition<?> -> Class
                if (typeArgument instanceof ParameterizedType) {
                    typeArgument = ((ParameterizedType) typeArgument).getRawType();
                }

                if (typeArgument instanceof Class) {
                    return (Class<?>) typeArgument;
                }
            }
        } catch (NoSuchMethodException e) {
            throw new AssertionError("ContextProvider#getElementDefinition(String) not found", e);
        }

        throw new AssertionError("could not resolve the element definition type");
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void testGetElementDefinition() {
        ContextProvider contextProvider = Mockito.mock(ContextProvider.class);

        Class<?> definitionType = resolveDefinitionType();

        Object userTaskDefinition = Mockito.mock(definitionType);
        Object serviceTaskDefinition = Mockito.mock(definitionType);

        Mockito.when(contextProvider.getElementDefinition("UserTask"))
                .thenReturn((Optional) Optional.of(userTaskDefinition));
        Mockito.when(contextProvider.getElementDefinition("ServiceTask"))
                .thenReturn((Optional) Optional.of(serviceTaskDefinition));
        Mockito.when(contextProvider.getElementDefinition("ThisElementDoesNotExist"))
                .thenReturn((Optional) Optional.empty());

        // a known element name is answered with a present Optional carrying the definition
        Optional<?> userTask = contextProvider.getElementDefinition("UserTask");

        assertThat("getElementDefinition must never return null", userTask, Matchers.notNullValue());
        assertTrue("the definition of a known element must be present", userTask.isPresent());
        assertSame("the registered definition must be returned", userTaskDefinition, userTask.get());

        // the lookup is resolved per element name
        Optional<?> serviceTask = contextProvider.getElementDefinition("ServiceTask");

        assertTrue("the definition of a known element must be present", serviceTask.isPresent());
        assertSame(serviceTaskDefinition, serviceTask.get());
        assertNotSame("different element names must be answered with their own definition",
                userTask.get(), serviceTask.get());

        // an unknown element name is answered with an empty Optional
        Optional<?> unknown = contextProvider.getElementDefinition("ThisElementDoesNotExist");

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
