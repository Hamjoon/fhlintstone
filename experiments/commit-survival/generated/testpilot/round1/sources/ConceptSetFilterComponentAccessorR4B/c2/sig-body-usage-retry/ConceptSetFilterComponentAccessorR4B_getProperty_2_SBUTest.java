// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.util.Optional;

public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SBUTest {

    @Test
    public void testGetProperty() throws Exception {
        final String expectedProperty = "http://example.org/fhir/CodeSystem/some#property";
        // switch controlling the behaviour of the wrapped filter component
        final boolean[] hasProperty = { true };

        // create an accessor instance without invoking its (unknown) constructor
        // so that the real implementation of getProperty() is executed
        ConceptSetFilterComponentAccessorR4B accessor = Mockito.mock(
                ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("the accessor under test must be created", accessor);

        // locate the wrapped filter component ("filter") somewhere in the type hierarchy
        Class<?> current = ConceptSetFilterComponentAccessorR4B.class;
        Field filterField = null;
        while (current != null && filterField == null) {
            try {
                filterField = current.getDeclaredField("filter");
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        assertNotNull("the accessor must hold the wrapped filter component", filterField);
        filterField.setAccessible(true);

        // a stand-in for the wrapped filter component answering hasProperty()/getProperty()
        Answer<Object> filterBehaviour = new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String methodName = invocation.getMethod().getName();
                if ("hasProperty".equals(methodName)) {
                    return hasProperty[0] ? Boolean.TRUE : Boolean.FALSE;
                }
                if ("getProperty".equals(methodName)) {
                    return expectedProperty;
                }
                try {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                } catch (Throwable t) {
                    // fall back to a neutral default value
                    return null;
                }
            }
        };

        Object filter = Mockito.mock(filterField.getType(), filterBehaviour);
        filterField.set(accessor, filter);

        // 1) the filter carries a property -> the value must be returned
        Optional<String> result = accessor.getProperty();
        assertThat("getProperty() must return the property of the wrapped filter",
                result, Matchers.equalTo(Optional.of(expectedProperty)));
        assertTrue("the returned optional must be present", result.isPresent());
        assertEquals("the returned optional must carry the filter's property",
                expectedProperty, result.get());

        // 2) the filter carries no property -> an empty optional must be returned
        hasProperty[0] = false;
        Optional<String> emptyResult = accessor.getProperty();
        assertThat("getProperty() must be empty when the filter has no property",
                emptyResult, Matchers.equalTo(Optional.empty()));
        assertFalse("the returned optional must not be present", emptyResult.isPresent());
    }
}
