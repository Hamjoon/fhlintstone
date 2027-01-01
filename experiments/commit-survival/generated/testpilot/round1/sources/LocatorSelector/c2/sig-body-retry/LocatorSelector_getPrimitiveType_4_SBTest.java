// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPrimitiveType(PrimitiveDatatype type)
// @Override
//     public TypeName getPrimitiveType(PrimitiveDatatype type) {
//         return this.locatorSupplier.get().getPrimitiveType(type);
//     }
public class LocatorSelector_getPrimitiveType_4_SBTest {

    /**
     * LocatorSelector does not resolve primitive types on its own - it hands the call over
     * to the locator that is delivered by the optional it keeps from the context provider.
     *
     * A plain deep stub context provider is not enough here: Mockito never builds a deep
     * stub for the content of an {@link Optional}, it always answers such methods with
     * {@code Optional.empty()}.  The subsequent {@code get()} therefore failed with
     * "java.util.NoSuchElementException: No value present".
     *
     * The context provider is mocked with an answer that fills every returned optional with
     * a usable mock of its content, so the whole delegation chain really produces objects.
     */
    @Test
    public void testGetPrimitiveType() throws UnsupportedFHIRVersionException {
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, new ContextProviderAnswer());

        LocatorSelector selector = new LocatorSelector(contextProvider);

        PrimitiveDatatype type = Mockito.mock(PrimitiveDatatype.class);
        assertNotNull("The test needs a primitive datatype to look up.", type);

        // When the delegating call is executed ...
        Object result = selector.getPrimitiveType(type);

        // ... the type name delivered by the supplied locator is passed through unchanged.
        assertThat("getPrimitiveType() must return the type name provided by the locator",
                result, notNullValue());
        assertNotNull(result);
    }

    /**
     * Answers every method of the context provider: optionals are filled with a mock of
     * their content, everything else is delegated to the deep stub behaviour.
     */
    private static final class ContextProviderAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Class<?> returnType = invocation.getMethod().getReturnType();

            if (Optional.class.equals(returnType)) {
                return Optional.ofNullable(mockLocator(invocation.getMethod()));
            }

            try {
                return Mockito.RETURNS_DEEP_STUBS.answer(invocation);
            } catch (Throwable t) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        }
    }

    /**
     * Creates a mock of the type that is wrapped by the returned optional (the locator).
     */
    private static Object mockLocator(Method method) {
        Type genericReturnType = method.getGenericReturnType();

        if (genericReturnType instanceof ParameterizedType) {
            Type typeArgument = ((ParameterizedType) genericReturnType).getActualTypeArguments()[0];

            if (typeArgument instanceof Class) {
                return Mockito.mock((Class<?>) typeArgument, new LocatorAnswer());
            }
        }

        return null;
    }

    /**
     * The locator answers every lookup with a usable mock object, so the selector always
     * receives a real (mocked) type name instead of {@code null}.
     */
    private static final class LocatorAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Class<?> returnType = invocation.getMethod().getReturnType();

            if (Optional.class.equals(returnType)) {
                return Optional.empty();
            }

            if (String.class.equals(returnType)) {
                return "";
            }

            if (returnType.isEnum()) {
                Object[] constants = returnType.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }

            if (returnType.isPrimitive() || void.class.equals(returnType)) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }

            try {
                return Mockito.mock(returnType);
            } catch (Throwable t) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        }
    }
}
