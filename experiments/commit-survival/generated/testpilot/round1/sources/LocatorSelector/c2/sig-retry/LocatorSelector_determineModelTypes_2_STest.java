package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link LocatorSelector#determineModelTypes(IElementDefinitionAccessor)}.
 */
public class LocatorSelector_determineModelTypes_2_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // The selector resolves the type locator that fits the FHIR version of the
        // currently processed resource, therefore it needs a processing context.
        IContextProvider contextProvider = mockResolving(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // An element definition accessor is completely mocked. Plain deep stubs are not
        // sufficient here: as soon as the selector asks one of the mocks for an
        // Optional, the default answer hands back an empty Optional and the very first
        // Optional#get() inside the selector aborts with
        // "java.util.NoSuchElementException: No value present". The answer installed
        // below behaves like RETURNS_DEEP_STUBS but always delivers a *present* value,
        // so the selector can walk the whole object graph without ever seeing an empty
        // Optional.
        IElementDefinitionAccessor element = mockResolving(IElementDefinitionAccessor.class);

        // The concrete result type is deliberately kept generic here, the test only
        // checks the contract of the selector, not the individual mapped types.
        Object modelTypes = selector.determineModelTypes(element);

        // Contract: a determination always delivers a (possibly empty) collection of
        // mapped types - never null.
        assertNotNull("determineModelTypes must never return null", modelTypes);
        assertThat(modelTypes, Matchers_not_nullValue());

        // The selection is stateless, therefore repeated invocations for the very same
        // element definition have to deliver the very same result.
        Object modelTypesAgain = selector.determineModelTypes(element);
        assertThat("determineModelTypes has to be idempotent", modelTypesAgain,
                equalTo(modelTypes));
    }

    private static Object Matchers_not_nullValue() {
        return not(nullValue());
    }

    private static <T> T mockResolving(Class<T> type) {
        return Mockito.mock(type, Mockito.withSettings().defaultAnswer(new ResolvingAnswer()));
    }

    /**
     * Deep stub answer that - in contrast to {@code Mockito.RETURNS_DEEP_STUBS} - never
     * hands out an empty {@link Optional}. Every {@code Optional} returning call is
     * answered with a present value, every other call is answered like a deep stub
     * (empty collections for collection types, nested mocks for object types).
     */
    private static final class ResolvingAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Class<?> returnType = invocation.getMethod().getReturnType();

            if (Optional.class.equals(returnType)) {
                Object value = presentValue(invocation.getMethod().getGenericReturnType());
                return value == null ? Optional.empty() : Optional.of(value);
            }

            Object value = plainValue(returnType);
            if (value != null) {
                return value;
            }

            if (isMockable(returnType)) {
                return newMock(returnType);
            }
            return null;
        }

        private static Object presentValue(Type genericReturnType) {
            Class<?> raw = rawType(genericReturnType);
            if (raw == null || raw == Object.class) {
                return null;
            }
            if (raw == String.class) {
                // Placeholder for a FHIR version / identifier like value.
                return "R4";
            }
            Object value = plainValue(raw);
            if (value != null) {
                return value;
            }
            if (isMockable(raw)) {
                return newMock(raw);
            }
            return null;
        }

        private static Object newMock(Class<?> type) {
            try {
                return Mockito.mock(type, Mockito.withSettings().defaultAnswer(new ResolvingAnswer()));
            } catch (RuntimeException | Error failure) {
                return null;
            }
        }

        private static Object plainValue(Class<?> type) {
            if (type == String.class) {
                return "";
            }
            if (type == Boolean.class || type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == Character.class || type == char.class) {
                return Character.valueOf('\0');
            }
            if (type == Byte.class || type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == Short.class || type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == Integer.class || type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == Long.class || type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == Float.class || type == float.class) {
                return Float.valueOf(0.0f);
            }
            if (type == Double.class || type == double.class) {
                return Double.valueOf(0.0d);
            }
            if (type == Iterable.class || type == Collection.class || type == List.class) {
                return Collections.emptyList();
            }
            if (type == Set.class) {
                return Collections.emptySet();
            }
            if (type == Map.class) {
                return Collections.emptyMap();
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                return constants == null || constants.length == 0 ? null : constants[0];
            }
            if (type == URI.class) {
                return URI.create("http://hl7.org/fhir");
            }
            if (type == BigDecimal.class) {
                return BigDecimal.ZERO;
            }
            if (type == BigInteger.class) {
                return BigInteger.ZERO;
            }
            if (type == Instant.class) {
                return Instant.EPOCH;
            }
            if (type == LocalDate.class) {
                return LocalDate.EPOCH;
            }
            if (type == LocalDateTime.class) {
                return LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
            }
            return null;
        }

        private static boolean isMockable(Class<?> type) {
            if (type == null || type.isPrimitive() || type.isArray() || type.isEnum()) {
                return false;
            }
            if (type.isInterface()) {
                return true;
            }
            if (type == Object.class || Modifier.isFinal(type.getModifiers())) {
                return false;
            }
            String name = type.getName();
            return !(name.startsWith("java.") || name.startsWith("javax.")
                    || name.startsWith("jakarta.") || name.startsWith("sun.")
                    || name.startsWith("jdk.") || name.startsWith("kotlin."));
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
                return component == null ? null : Array.newInstance(component, 0).getClass();
            }
            if (type instanceof WildcardType) {
                Type[] upperBounds = ((WildcardType) type).getUpperBounds();
                return upperBounds.length == 0 ? null : rawType(upperBounds[0]);
            }
            if (type instanceof TypeVariable) {
                Type[] bounds = ((TypeVariable<?>) type).getBounds();
                return bounds.length == 0 ? null : rawType(bounds[0]);
            }
            return null;
        }
    }
}
