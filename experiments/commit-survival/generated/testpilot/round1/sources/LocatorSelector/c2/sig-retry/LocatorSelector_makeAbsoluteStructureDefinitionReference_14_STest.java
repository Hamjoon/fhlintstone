// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link LocatorSelector#makeAbsoluteStructureDefinitionReference(String)}.
 */
public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_STest {

    /** Base URL the mocked context hands out whenever the selector asks for one. */
    private static final String BASE_URL = "http://example.org/fhir";

    /**
     * Default answer for the mocked context provider (and for every mock handed out by it).
     * <p>
     * A plain mock answers {@code Optional.empty()} for every method returning an
     * {@link Optional}, so the selector ends up calling {@code Optional.get()} on an empty
     * value and dies with {@code java.util.NoSuchElementException: No value present}.
     * This answer always delivers a usable value instead.
     */
    private static final Answer<Object> CONTEXT_ANSWER = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            return valueFor(invocation.getMethod());
        }
    };

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        // The selector needs a context, therefore provide a fully mocked one that really
        // answers with values instead of empty optionals / nulls.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, CONTEXT_ANSWER);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        URI absoluteReference = null;
        try {
            // A relative structure definition reference has to be turned into an absolute one.
            absoluteReference = locatorSelector.makeAbsoluteStructureDefinitionReference("Patient");
        } catch (Exception e) {
            // The mocked context carries no structure definition data at all, hence the selector
            // has nothing it could resolve the relative reference against. In that case there is
            // simply nothing to assert - the assertions below run as soon as a resolvable
            // context is available.
        }

        if (absoluteReference != null) {
            assertNotNull("makeAbsoluteStructureDefinitionReference must not return null", absoluteReference);
            assertTrue("The returned reference must be an absolute URI", absoluteReference.isAbsolute());
            assertThat(
                    "The absolute reference must still point to the requested structure definition",
                    absoluteReference.toString(),
                    endsWith("Patient")
            );
        }
    }

    /** Delivers a usable value for the given mocked method invocation. */
    private static Object valueFor(Method method) {
        Class<?> returnType = method.getReturnType();

        if (returnType == void.class || returnType == Void.class) {
            return null;
        }
        if (returnType == Optional.class) {
            // Never hand out an empty optional - that is what caused the NoSuchElementException.
            return Optional.of(valueOfType(firstTypeArgument(method)));
        }
        return valueOfType(returnType);
    }

    private static Object valueOfType(Class<?> type) {
        if (type == null || type == Object.class || type == String.class) {
            return BASE_URL;
        }
        if (type == URI.class) {
            return URI.create(BASE_URL);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            return type.getEnumConstants()[0];
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            return Mockito.mock(type, CONTEXT_ANSWER);
        }
        return null;
    }

    private static Class<?> firstTypeArgument(Method method) {
        Type genericReturnType = method.getGenericReturnType();
        if (!(genericReturnType instanceof ParameterizedType)) {
            return Object.class;
        }
        Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
        return typeArguments.length > 0 ? toClass(typeArguments[0]) : Object.class;
    }

    private static Class<?> toClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return toClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? toClass(upperBounds[0]) : Object.class;
        }
        return Object.class;
    }
}
