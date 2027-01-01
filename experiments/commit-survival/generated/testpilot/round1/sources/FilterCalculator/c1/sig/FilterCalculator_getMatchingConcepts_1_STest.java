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
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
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

    @Test
    public void testGetMatchingConcepts() throws GeneratorException {
        // The filter component is completely mocked: every accessor method delivers an "empty"
        // value (see #emptyValueAnswer()), so the calculator can read the filter without running
        // into a NullPointerException.
        IConceptSetFilterComponentAccessor filterAccessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class, emptyValueAnswer());

        // The mocked code system does not contain a single concept, therefore no concept is able
        // to match the requested filter component.
        ICodeSystemAccessor codeSystemAccessor =
                Mockito.mock(ICodeSystemAccessor.class, emptyValueAnswer());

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
     * Creates an answer which supplies "empty" default values for every method call on a mock.
     * Compared to the plain Mockito defaults this prevents {@code NullPointerException}s inside
     * the code under test (e.g. {@code null} for {@code String} or {@code enum} return values).
     */
    @SuppressWarnings("rawtypes")
    private static Answer emptyValueAnswer() {
        return new Answer() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                return emptyValueFor(invocation.getMethod());
            }
        };
    }

    /**
     * Determines a sensible "empty" value for the return type of the given method.
     */
    private static Object emptyValueFor(Method method) {
        Class<?> type = method.getReturnType();

        if (type == String.class) {
            // Use the very same canonical url that is passed to the calculator, so that any
            // internal comparison of urls stays consistent.
            return VALUE_SET_URL;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length == 0 ? null : constants[0];
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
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
        if (Map.class.isAssignableFrom(type)) {
            return Collections.emptyMap();
        }
        if (Set.class.isAssignableFrom(type)) {
            return Collections.emptySet();
        }
        if (Iterator.class.isAssignableFrom(type)) {
            return Collections.emptyIterator();
        }
        if (Collection.class.isAssignableFrom(type)) {
            // Covers List (including ImmutableList) as well as Set return types.
            return Collections.emptyList();
        }
        return null;
    }
}
