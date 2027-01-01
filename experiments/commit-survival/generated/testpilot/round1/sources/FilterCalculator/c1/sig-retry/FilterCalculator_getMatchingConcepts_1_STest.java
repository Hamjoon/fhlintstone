// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.generator.GeneratorException;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link FilterCalculator#getMatchingConcepts(String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor)}.
 */
public class FilterCalculator_getMatchingConcepts_1_STest {

    /** Canonical url of the value set which is handed over to the calculator. */
    private static final String VALUE_SET_URL =
            "http://fhlintstone.example.org/fhir/ValueSet/filter-calculator-test";

    /** Upper bound for nested mocks so that no endless mock chains can be built. */
    private static final int MAX_MOCK_DEPTH = 2;

    /** Enum constants which are pure placeholders and therefore never describe a usable filter. */
    private static final Set<String> PLACEHOLDER_ENUM_NAMES = new LinkedHashSet<>(Arrays.asList(
            "NONE", "NULL", "UNSET", "UNDEFINED", "UNKNOWN", "EMPTY", "INVALID", "OTHER", "NA"));

    @Test
    public void testGetMatchingConcepts() throws GeneratorException {
        // The filter component is mocked with a "valid" answer: it delivers a complete filter
        // (at least one criterion, enabled flags, meaningful enum constants and mocked sub
        // accessors). Otherwise the calculator rejects the filter as invalid before it even
        // looks at the code system.
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class, answer(true, 0));

        // The mocked code system does not contain a single concept, therefore no concept is able
        // to match the requested filter component.
        ICodeSystemAccessor codeSystemAccessor =
                Mockito.mock(ICodeSystemAccessor.class, answer(false, 0));

        FilterCalculator calculator = new FilterCalculator();

        ImmutableList<IConceptDefinitionComponentAccessor> matchingConcepts =
                calculator.getMatchingConcepts(VALUE_SET_URL, filterAccessor, codeSystemAccessor);

        assertNotNull("getMatchingConcepts() must always return a list and never null.",
                matchingConcepts);
        assertTrue("The returned collection must be empty if the code system holds no concept.",
                matchingConcepts.isEmpty());
        assertEquals("A code system without concepts cannot deliver matching concepts.",
                0, matchingConcepts.size());
    }

    /**
     * Creates an answer which supplies sensible default values for every method call on a mock.
     * Compared to the plain Mockito defaults this prevents {@code NullPointerException}s inside
     * the code under test (e.g. {@code null} for {@code String} or {@code enum} return values).
     *
     * @param populate {@code true} delivers "complete" values (non empty collections, {@code true}
     *                 flags), {@code false} delivers "empty" values.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Answer answer(final boolean populate, final int depth) {
        return new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return valueFor(invocation.getMethod(), populate, depth + 1);
            }
        };
    }

    /**
     * Determines a sensible value for the return type of the given method.
     */
    @SuppressWarnings("unchecked")
    private static Object valueFor(Method method, boolean populate, int depth) {
        Class<?> type = method.getReturnType();

        if (type == String.class) {
            // Use the very same canonical url that is passed to the calculator, so that any
            // internal comparison of urls stays consistent.
            return VALUE_SET_URL;
        }
        if (type.isEnum()) {
            return enumConstant(type);
        }
        if (type == boolean.class || type == Boolean.class) {
            return populate ? Boolean.TRUE : Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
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
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == void.class || type == Void.class) {
            return null;
        }

        Type generic = method.getGenericReturnType();

        if (Map.class.isAssignableFrom(type)) {
            if (!populate) {
                return Collections.emptyMap();
            }
            Map<Object, Object> map = new LinkedHashMap<>();
            map.put(VALUE_SET_URL, sampleValue(typeArgument(generic, 1), populate, depth));
            return map;
        }
        if (Set.class.isAssignableFrom(type)) {
            if (!populate) {
                return Collections.emptySet();
            }
            Set<Object> set = new LinkedHashSet<>();
            set.add(sampleValue(typeArgument(generic, 0), populate, depth));
            return set;
        }
        if (Iterator.class.isAssignableFrom(type)) {
            if (!populate) {
                return Collections.emptyIterator();
            }
            return Collections.singletonIterator(sampleValue(typeArgument(generic, 0), populate, depth));
        }
        if (Collection.class.isAssignableFrom(type)) {
            // Covers List (including ImmutableList) as well as Set return types.
            if (!populate) {
                return Collections.emptyList();
            }
            List<Object> list = new ArrayList<>();
            list.add(sampleValue(typeArgument(generic, 0), populate, depth));
            return list;
        }
        if (depth <= MAX_MOCK_DEPTH && isModelType(type)) {
            // Sub accessors are mocked as well, so that the calculator never sees a null object.
            return Mockito.mock(type, answer(populate, depth));
        }
        return null;
    }

    /**
     * Delivers a single element which fits into a collection/map of the given element type.
     */
    @SuppressWarnings("unchecked")
    private static Object sampleValue(Type genericType, boolean populate, int depth) {
        Class<?> type = rawClass(genericType);
        if (type == null) {
            return VALUE_SET_URL;
        }
        Object simple = simpleValue(type);
        if (simple != null) {
            return simple;
        }
        if (depth <= MAX_MOCK_DEPTH && isModelType(type)) {
            return Mockito.mock(type, answer(populate, depth));
        }
        return null;
    }

    private static Object simpleValue(Class<?> type) {
        if (type == String.class) {
            return VALUE_SET_URL;
        }
        if (type.isEnum()) {
            return enumConstant(type);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1d);
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        return null;
    }

    /**
     * Picks an enum constant which is able to describe a real filter instead of a placeholder
     * constant such as {@code NONE} or {@code UNKNOWN}.
     */
    private static Object enumConstant(Class<?> type) {
        Object[] constants = type.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return null;
        }
        for (Object constant : constants) {
            if (!PLACEHOLDER_ENUM_NAMES.contains(((Enum<?>) constant).name())) {
                return constant;
            }
        }
        return constants[0];
    }

    /**
     * Only the model accessors (interfaces of the application) are mocked, JDK types are not.
     */
    private static boolean isModelType(Class<?> type) {
        if (type == null || type.isPrimitive() || type == Object.class) {
            return false;
        }
        String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("kotlin.")) {
            return false;
        }
        return type.isInterface() && !Modifier.isFinal(type.getModifiers());
    }

    private static Type typeArgument(Type genericType, int index) {
        if (genericType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (index < arguments.length) {
                return arguments[index];
            }
        }
        return null;
    }

    private static Class<?> rawClass(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawClass(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return rawClass(upperBounds[0]);
            }
            return null;
        }
        if (type instanceof GenericArrayType) {
            return Object[].class;
        }
        return null;
    }
}
