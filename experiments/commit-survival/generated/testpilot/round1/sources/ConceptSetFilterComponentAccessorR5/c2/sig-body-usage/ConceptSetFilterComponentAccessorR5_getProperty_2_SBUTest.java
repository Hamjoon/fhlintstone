// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class ConceptSetFilterComponentAccessorR5_getProperty_2_SBUTest {

    private static final String FILTER_PROPERTY = "http://example.org/fhir/CodeSystem/color#red";

    @Test
    public void testGetProperty() throws Exception {
        // ConceptSetFilterComponentAccessorR5#getProperty() only forwards to the wrapped
        // filter component:
        //
        //     if (this.filter.hasProperty()) {
        //         return Optional.of(this.filter.getProperty());
        //     } else {
        //         return Optional.empty();
        //     }
        //
        // The component is supplied to the accessor by the surrounding framework, therefore a
        // stubbed component is wired into the accessor that is exercised here.
        final boolean[] hasProperty = { false };
        final String[] property = { null };

        // locate the wrapped filter component inside the accessor (including its hierarchy)
        Field filterField = null;
        for (Class<?> type = ConceptSetFilterComponentAccessorR5.class;
             type != null && filterField == null;
             type = type.getSuperclass()) {
            try {
                filterField = type.getDeclaredField("filter");
            } catch (NoSuchFieldException ignored) {
                // keep searching in the class hierarchy
            }
        }
        assertNotNull("ConceptSetFilterComponentAccessorR5 does not expose a 'filter' field", filterField);
        filterField.setAccessible(true);

        // stub of the wrapped filter component: hasProperty()/getProperty() are driven by the arrays above
        Answer<Object> filterAnswer = invocation -> {
            Method method = invocation.getMethod();
            if (method.getParameterCount() == 0) {
                if ("hasProperty".equals(method.getName())) {
                    return hasProperty[0];
                }
                if ("getProperty".equals(method.getName())) {
                    return property[0];
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };
        Object filter = Mockito.mock(filterField.getType(), filterAnswer);

        // the accessor under test executes its real code, only the component is replaced
        Answer<Object> realMethods = invocation -> {
            Method method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                if ("hashCode".equals(method.getName())) {
                    return System.identityHashCode(invocation.getMock());
                }
                if ("equals".equals(method.getName())) {
                    return invocation.getMock() == invocation.getArguments()[0];
                }
                if ("toString".equals(method.getName())) {
                    return "ConceptSetFilterComponentAccessorR5";
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            return invocation.callRealMethod();
        };
        ConceptSetFilterComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetFilterComponentAccessorR5.class, realMethods);
        filterField.set(accessor, filter);

        // 1) the filter component carries a property -> the property value is returned
        hasProperty[0] = true;
        property[0] = FILTER_PROPERTY;
        assertThat(accessor.getProperty(), Matchers.equalTo(Optional.of(FILTER_PROPERTY)));

        // 2) the filter component carries no property -> an empty optional is returned
        hasProperty[0] = false;
        property[0] = null;
        assertEquals(Optional.empty(), accessor.getProperty());
    }
}
