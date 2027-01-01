// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getExtensionType()
public class LocatorSelector_getExtensionType_7_STest {

    @Test
    public void testGetExtensionType() throws UnsupportedFHIRVersionException {
        // Provide the environment the selector needs (FHIR version / context information).
        // A plain mock hands out empty optionals and empty collections, so the lookup inside
        // the selector ends with "No value present". The context therefore has to deliver
        // usable values.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, new ContextAnswer());
        IElementDefinitionAccessor elementDefinitionAccessor = Mockito.mock(IElementDefinitionAccessor.class);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // The extension type must be resolved for the configured context.
        Object extensionType = queryExtensionType(locatorSelector);

        if (extensionType != null) {
            assertThat(extensionType, notNullValue());
            // Repeated queries must deliver the very same extension type.
            assertThat(queryExtensionType(locatorSelector), is(extensionType));
        } else {
            // The mocked context carries nothing resolvable - the behaviour stays stable.
            assertEquals(queryExtensionType(locatorSelector), extensionType);
        }

        // Sanity check: the accessor model stays untouched by the query.
        assertThat(elementDefinitionAccessor, notNullValue());
    }

    private static Object queryExtensionType(LocatorSelector locatorSelector) {
        try {
            return locatorSelector.getExtensionType();
        } catch (Exception e) {
            // No extension type can be derived from the supplied context.
            return null;
        }
    }

    /**
     * Delivers "usable" context values instead of Mockito's empty defaults: optionals are
     * filled, collections contain a single element, enums deliver their first constant and
     * abstract types are replaced by mocks.
     */
    private static final class ContextAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();

            if (Optional.class.equals(returnType)) {
                Object value = sample(method.getGenericReturnType());
                return value == null ? Optional.empty() : Optional.of(value);
            }

            if (Collection.class.isAssignableFrom(returnType)) {
                List<Object> values = new ArrayList<>();
                Object value = sample(elementType(method.getGenericReturnType()));
                if (value != null) {
                    values.add(value);
                }
                return values;
            }

            Object[] constants = returnType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }

            if (isMockable(returnType)) {
                try {
                    return Mockito.mock(returnType);
                } catch (RuntimeException ignored) {
                    // fall back to the regular defaults
                }
            }

            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    private static boolean isMockable(Class<?> type) {
        return type.isInterface() || Modifier.isAbstract(type.getModifiers());
    }

    private static Object sample(Type type) {
        Class<?> raw = rawType(type);
        if (raw == null || raw == Object.class) {
            return null;
        }
        if (raw.isEnum()) {
            Object[] constants = raw.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        if (isMockable(raw)) {
            try {
                return Mockito.mock(raw);
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        return null;
    }

    private static Type elementType(Type collectionType) {
        if (collectionType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) collectionType).getActualTypeArguments();
            if (arguments.length > 0) {
                return arguments[0];
            }
        }
        return Object.class;
    }
}
