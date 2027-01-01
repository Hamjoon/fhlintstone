// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.Answers;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.filter.hasValue()) {
//             return Optional.of(this.filter.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR4B_getValue_3_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create an instance without invoking a (unknown) constructor and let the real
        // implementation of getValue() be executed.
        ConceptSetFilterComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        Field filterField = findField(ConceptSetFilterComponentAccessorR4B.class, "filter");
        filterField.setAccessible(true);
        final Class<?> filterType = filterField.getType();

        // --- Case 1: the filter has no value -> Optional.empty() -------------------
        Object emptyFilter = Mockito.mock(filterType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                // default answers: hasValue() == false, getValue() == null
                return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
        });
        filterField.set(accessor, emptyFilter);

        Optional<String> resultEmpty = accessor.getValue();
        assertNotNull("getValue() must never return null", resultEmpty);
        assertFalse("getValue() must be empty when the filter has no value", resultEmpty.isPresent());
        assertEquals(Optional.empty(), resultEmpty);

        // --- Case 2: the filter has a value -> Optional.of(value) ------------------
        final String expectedValue = "http://fhir.de/CodeSystem/bfarm/icpc-2018|123456789";
        Object valueFilter = Mockito.mock(filterType, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                String name = method.getName();
                if ("hasValue".equals(name)) {
                    return Boolean.TRUE;
                }
                if ("getValue".equals(name)) {
                    return expectedValue;
                }
                return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
        });
        filterField.set(accessor, valueFilter);

        Optional<String> resultPresent = accessor.getValue();
        assertNotNull("getValue() must never return null", resultPresent);
        assertTrue("getValue() must be present when the filter has a value", resultPresent.isPresent());
        assertThat(resultPresent, Matchers.equalTo(Optional.of(expectedValue)));
        assertEquals(expectedValue, resultPresent.get());
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
