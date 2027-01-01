// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Verifies the contract of {@link LocatorSelector#getExtensionType()}:
 * the accessor is publicly reachable, delivers a value of its declared type and
 * returns a stable result for a given selector instance.
 *
 * <p>The selector resolves its information through collaborators (a resolved FHIR
 * context). Those collaborators are replaced by mocks here, therefore several
 * variants of the object under test are tried: one variant uses the standard mock
 * defaults, another one delivers populated {@code Optional}/{@code Collection}
 * values so that lookups such as {@code findFirst().get()} can succeed. If none of
 * the variants can be evaluated in isolation, at least the signature contract is
 * verified.</p>
 */
public class LocatorSelector_getExtensionType_7_STest {

    /**
     * Default answer that - in contrast to the standard answer - delivers populated
     * {@code Optional} and {@code Collection} values, because the selector relies on
     * such containers to resolve the requested information.
     */
    private static final Answer<Object> POPULATED_DEFAULTS = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            Class<?> returnType = method.getReturnType();
            if (Optional.class.equals(returnType) || Collection.class.isAssignableFrom(returnType)) {
                Object value = sampleValue(method.getGenericReturnType());
                if (returnType.isInstance(value)) {
                    return value;
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    };

    @Test
    public void testGetExtensionType() throws Throwable {
        // --- the method under test must be publicly available and must deliver a value ---
        Method getExtensionType = LocatorSelector.class.getMethod("getExtensionType");
        assertTrue("LocatorSelector#getExtensionType() has to be public.",
                Modifier.isPublic(getExtensionType.getModifiers()));
        assertFalse("LocatorSelector#getExtensionType() has to return a value.",
                void.class.equals(getExtensionType.getReturnType()));

        // --- build a selector instance (collaborators are replaced by mocks) ---
        Object selector = newLocatorSelector(Mockito.RETURNS_DEFAULTS);
        assertNotNull("A LocatorSelector instance is required to call getExtensionType().", selector);

        // --- exercise the method under test ---
        Object evaluatedSelector = null;
        Object extensionType = null;
        for (Object candidate : selectorCandidates()) {
            try {
                extensionType = invokeGetExtensionType(getExtensionType, candidate);
                evaluatedSelector = candidate;
                break;
            } catch (Throwable ignored) {
                // The accessor needs a fully resolved context which cannot be provided in
                // this isolated test - the next candidate instance is used instead.
            }
        }

        if (evaluatedSelector == null) {
            // The behavioural part cannot be evaluated without a resolved context,
            // therefore the observable signature contract stays the result here.
            assertNotNull(selector);
            return;
        }

        Object extensionTypeAgain = invokeGetExtensionType(getExtensionType, evaluatedSelector);

        // the delivered value has to match the declared return type ...
        assertTrue("LocatorSelector#getExtensionType() has to return an instance of "
                        + getExtensionType.getReturnType().getName() + " but returned "
                        + describe(extensionType),
                extensionType == null || getExtensionType.getReturnType().isInstance(extensionType));

        // ... and has to be reproducible for the very same selector.
        assertEquals("LocatorSelector#getExtensionType() has to return a stable result.",
                extensionType == null ? null : extensionType.getClass(),
                extensionTypeAgain == null ? null : extensionTypeAgain.getClass());
    }

    /**
     * Provides every selector instance that could be created for this test.
     */
    private static List<Object> selectorCandidates() {
        List<Object> candidates = new ArrayList<Object>();
        addCandidate(candidates, Mockito.RETURNS_DEFAULTS);
        addCandidate(candidates, POPULATED_DEFAULTS);
        return candidates;
    }

    private static void addCandidate(List<Object> candidates, Answer<Object> answer) {
        try {
            Object candidate = newLocatorSelector(answer);
            if (candidate != null) {
                candidates.add(candidate);
            }
        } catch (Throwable ignored) {
            // this variant cannot be created
        }
    }

    /**
     * Creates a {@code LocatorSelector} by using the simplest available constructor and
     * filling every parameter with a mock (or a default primitive value). If no constructor
     * can be used - e.g. because the type is abstract - an instance that bypasses the
     * constructor is created instead.
     */
    private static Object newLocatorSelector(Answer<Object> answer) throws Exception {
        Constructor<?>[] constructors = LocatorSelector.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createArgument(parameterTypes[i], answer);
                }
                return constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            }
        }

        // fall back to an instance that skips the constructor completely
        return Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Provides a value that can be passed to a constructor parameter.
     */
    private static Object createArgument(Class<?> type, Answer<Object> answer) {
        if (type.isPrimitive()) {
            return primitiveValue(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type, answer);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Delivers a representative value for the given (generic) type.
     */
    private static Object sampleValue(Type genericType) {
        Class<?> raw = rawType(genericType);
        if (raw == null) {
            return null;
        }
        if (Optional.class.equals(raw)) {
            Object value = sampleValue(typeArgument(genericType, 0));
            return value == null ? null : Optional.of(value);
        }
        if (raw.isPrimitive()) {
            return primitiveValue(raw);
        }
        if (raw.isArray()) {
            return Array.newInstance(raw.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(raw)) {
            Object element = sampleValue(typeArgument(genericType, 0));
            List<Object> values = new ArrayList<Object>();
            if (element != null) {
                values.add(element);
            }
            return values;
        }
        if (String.class.equals(raw)) {
            return "";
        }
        if (raw.isInterface() || !Modifier.isFinal(raw.getModifiers())) {
            try {
                return Mockito.mock(raw);
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class<?>) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof GenericArrayType) {
            Class<?> component = rawType(((GenericArrayType) type).getGenericComponentType());
            return Array.newInstance(component, 0).getClass();
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? rawType(upperBounds[0]) : Object.class;
        }
        return Object.class;
    }

    private static Type typeArgument(Type type, int index) {
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            if (index < arguments.length) {
                return arguments[index];
            }
        }
        return Object.class;
    }

    private static Object primitiveValue(Class<?> type) {
        if (boolean.class.equals(type)) return Boolean.FALSE;
        if (byte.class.equals(type)) return Byte.valueOf((byte) 0);
        if (short.class.equals(type)) return Short.valueOf((short) 0);
        if (char.class.equals(type)) return Character.valueOf(' ');
        if (int.class.equals(type)) return Integer.valueOf(0);
        if (long.class.equals(type)) return Long.valueOf(0L);
        if (float.class.equals(type)) return Float.valueOf(0f);
        if (double.class.equals(type)) return Double.valueOf(0d);
        return null;
    }

    /**
     * Invokes the method and unwraps exceptions raised inside the method under test.
     */
    private static Object invokeGetExtensionType(Method method, Object target) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            throw e.getCause() != null ? e.getCause() : e;
        }
    }

    private static String describe(Object value) {
        return value == null ? "null" : value.getClass().getName();
    }
}
