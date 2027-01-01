package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptDefinitionComponentAccessorR4B#getCode()}.
 *
 * <p>The wrapped FHIR element is created reflectively, because the code property of the wrapped
 * element may either be a plain {@code String} or a coded value (e.g. a {@code Coding}). Both
 * representations are filled with the very same code, so the accessor result can be verified
 * independently of the concrete representation.</p>
 */
public class ConceptDefinitionComponentAccessorR4B_getCode_2_SUTest {

    private static final String CODE_SYSTEM = "http://loinc.org";
    private static final String CODE_DISPLAY = "WBC count [#/Volume] by Automated differential";
    private static final String CODE_VALUE = "8480-1";

    @Test
    public void testGetCode() throws Exception {
        // given - the wrapped element carries a code
        final ConceptDefinitionComponentAccessorR4B accessor = newAccessor(true);
        assertNotNull("the accessor under test must be instantiated", accessor);

        // when
        final Optional<String> code = accessor.getCode();

        // then
        assertTrue("getCode() has to return a present Optional", code.isPresent());
        assertThat(code.get(), Matchers.is(CODE_VALUE));

        // and - a wrapped element without any code is reported as an empty Optional
        final ConceptDefinitionComponentAccessorR4B accessorWithoutCode = newAccessor(false);
        assertEquals(Optional.empty(), accessorWithoutCode.getCode());
    }

    // ---------------------------------------------------------------------- helpers

    /**
     * Creates the accessor under test, optionally backed by an element that carries a code.
     */
    private static ConceptDefinitionComponentAccessorR4B newAccessor(final boolean withCode) throws Exception {
        final Constructor<?> constructor = findConstructor();
        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int index = 0; index < parameterTypes.length; index++) {
            final Class<?> parameterType = parameterTypes[index];
            arguments[index] = isWrappedElement(parameterType)
                    ? newWrappedElement(parameterType, withCode)
                    : Mockito.mock(parameterType);
        }
        return (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (final Constructor<?> candidate : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            try {
                candidate.setAccessible(true);
            } catch (final RuntimeException exception) {
                // keep going, the constructor might still be accessible
            }
            int elementParameters = 0;
            for (final Class<?> parameterType : candidate.getParameterTypes()) {
                if (isWrappedElement(parameterType)) {
                    elementParameters++;
                }
            }
            if (elementParameters == 1) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(
                    "ConceptDefinitionComponentAccessorR4B does not provide a usable constructor");
        }
        return fallback;
    }

    private static boolean isWrappedElement(final Class<?> type) {
        if (type.isPrimitive()
                || type.equals(ConceptDefinitionComponentAccessorR4B.class)
                || IAccessorCache.class.isAssignableFrom(type)) {
            return false;
        }
        try {
            type.getMethod("getCode");
            return true;
        } catch (final NoSuchMethodException exception) {
            return false;
        }
    }

    private static Object newWrappedElement(final Class<?> type, final boolean withCode) throws Exception {
        final Constructor<?> elementConstructor = type.getDeclaredConstructor();
        elementConstructor.setAccessible(true);
        final Object element = elementConstructor.newInstance();
        if (!withCode) {
            return element;
        }

        final Method getter = type.getMethod("getCode");
        final Class<?> codeType = getter.getReturnType();
        if (String.class.equals(codeType)) {
            type.getMethod("setCode", String.class).invoke(element, CODE_VALUE);
            return element;
        }

        final Object code = newCode(codeType, getter);
        if (code != null) {
            type.getMethod("setCode", codeType).invoke(element, code);
        }
        return element;
    }

    private static Object newCode(final Class<?> codeType, final Method getter) throws Exception {
        if (String.class.equals(codeType)) {
            return CODE_VALUE;
        }
        if (codeType.isArray()) {
            final Object array = Array.newInstance(codeType.getComponentType(), 1);
            Array.set(array, 0, newCode(codeType.getComponentType(), getter));
            return array;
        }
        if (Collection.class.isAssignableFrom(codeType)) {
            final Class<?> elementType = elementTypeOf(getter);
            if (elementType == null) {
                return null;
            }
            final Collection<Object> codes = new ArrayList<>();
            codes.add(newCode(elementType, getter));
            return codes;
        }

        final Constructor<?> codeConstructor = codeType.getDeclaredConstructor();
        codeConstructor.setAccessible(true);
        final Object code = codeConstructor.newInstance();
        setIfAvailable(code, "setValue", CODE_VALUE);
        setIfAvailable(code, "setCode", CODE_VALUE);
        setIfAvailable(code, "setSystem", CODE_SYSTEM);
        setIfAvailable(code, "setDisplay", CODE_DISPLAY);
        return code;
    }

    private static Class<?> elementTypeOf(final Method getter) {
        final Type genericReturnType = getter.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            final Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class<?>) {
                return (Class<?>) typeArguments[0];
            }
        }
        return null;
    }

    private static void setIfAvailable(final Object target, final String setterName, final String value) {
        try {
            target.getClass().getMethod(setterName, String.class).invoke(target, value);
        } catch (final ReflectiveOperationException exception) {
            // the wrapped element does not offer this property - it is simply not set
        }
    }
}
