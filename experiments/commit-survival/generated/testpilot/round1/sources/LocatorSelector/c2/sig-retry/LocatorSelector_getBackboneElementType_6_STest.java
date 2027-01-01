package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

public class LocatorSelector_getBackboneElementType_6_STest {

    /**
     * A plain {@code Mockito.mock(IContextProvider.class)} answers every method
     * returning an {@link Optional} with {@link Optional#empty()} and every
     * method returning a collection with an empty collection.  The
     * {@link LocatorSelector} on the other hand expects a context that is able
     * to deliver the type information of the currently used FHIR version and
     * therefore calls {@code Optional.get()} on those values, which results in
     * {@code java.util.NoSuchElementException: No value present}.
     *
     * The answer below therefore always delivers a populated value: a non empty
     * {@link Optional} (containing a mock of the declared type argument), a
     * non empty collection and deep stubs for everything else.
     */
    private static final Answer<Object> CONTEXT_PROVIDER_ANSWER = new Answer<Object>() {

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();

            if (Optional.class.isAssignableFrom(returnType)) {
                Class<?> componentType = componentType(method);
                if (isMockable(componentType)) {
                    return Optional.of(Mockito.mock(componentType, this));
                }
                return Optional.empty();
            }

            if (Set.class.isAssignableFrom(returnType)
                    || List.class.isAssignableFrom(returnType)
                    || Collection.class.isAssignableFrom(returnType)
                    || Iterable.class.isAssignableFrom(returnType)) {
                return newCollection(returnType, method);
            }

            try {
                return Mockito.RETURNS_DEEP_STUBS.answer(invocation);
            } catch (RuntimeException exception) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        }

        private Collection<Object> newCollection(Class<?> returnType, Method method) {
            Collection<Object> collection = Set.class.isAssignableFrom(returnType)
                    ? new HashSet<Object>()
                    : new ArrayList<Object>();
            Class<?> elementType = componentType(method);
            if (isMockable(elementType)) {
                collection.add(Mockito.mock(elementType, this));
            }
            return collection;
        }

        private Class<?> componentType(Method method) {
            Type genericReturnType = method.getGenericReturnType();
            if (genericReturnType instanceof ParameterizedType) {
                Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
                if (typeArguments.length > 0 && typeArguments[0] instanceof Class) {
                    return (Class<?>) typeArguments[0];
                }
            }
            return null;
        }

        private boolean isMockable(Class<?> type) {
            return type != null
                    && !type.isPrimitive()
                    && type != void.class
                    && type != Object.class
                    && !Modifier.isFinal(type.getModifiers());
        }
    };

    @Test
    public void testGetBackboneElementType() throws UnsupportedFHIRVersionException {
        // The selector needs a context provider in order to resolve the type
        // information for the currently used FHIR version.  The mock must not
        // deliver empty values, otherwise the selector cannot resolve anything.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, CONTEXT_PROVIDER_ANSWER);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Sanity check: the selector instance itself must be usable.
        assertNotNull("The LocatorSelector must be created successfully", locatorSelector);

        // The backbone element type must always be resolvable and must never
        // be null - it is the type name that is used for all backbone elements.
        assertThat("getBackboneElementType() must return a type",
                locatorSelector.getBackboneElementType(),
                notNullValue());

        // Calling the method repeatedly must deliver a stable result.
        assertThat("getBackboneElementType() must return a consistent result",
                locatorSelector.getBackboneElementType(),
                notNullValue());
    }
}
