// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getProperty()
// @Override
//     public Optional<String> getProperty() {
//         if (this.filter.hasProperty()) {
//             return Optional.of(this.filter.getProperty());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SBTest {

    @Test
    public void testGetProperty() throws Exception {
        // getProperty() simply delegates to the wrapped filter component:
        //   filter.hasProperty() == true  -> Optional.of(filter.getProperty())
        //   filter.hasProperty() == false -> Optional.empty()
        // Therefore the accessor is instantiated with mocked collaborators and the
        // behaviour of the filter component is controlled by the test.

        // --- build the accessor with mocked constructor arguments -------------------
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors()) {
            if (candidate.isSynthetic()) {
                continue;
            }
            if (constructor == null || candidate.getParameterCount() > constructor.getParameterCount()) {
                constructor = candidate;
            }
        }
        assertNotNull("The accessor must declare a constructor.", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object filter = null;
        Method hasProperty = null;
        Method getProperty = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive()) {
                if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == long.class) {
                    arguments[i] = Long.valueOf(0L);
                } else if (parameterType == double.class) {
                    arguments[i] = Double.valueOf(0d);
                } else {
                    arguments[i] = Integer.valueOf(0);
                }
                continue;
            }

            Object mock = Mockito.mock(parameterType);
            arguments[i] = mock;

            if (filter == null) {
                try {
                    Method hasPropertyCandidate = parameterType.getMethod("hasProperty");
                    Method getPropertyCandidate = parameterType.getMethod("getProperty");
                    if (hasPropertyCandidate.getReturnType() == boolean.class
                            || hasPropertyCandidate.getReturnType() == Boolean.class) {
                        filter = mock;
                        hasProperty = hasPropertyCandidate;
                        getProperty = getPropertyCandidate;
                    }
                } catch (NoSuchMethodException notTheFilterComponent) {
                    // this parameter is not the filter component - ignore it
                }
            }
        }

        assertNotNull("Could not determine the filter component of the accessor.", filter);

        ConceptSetFilterComponentAccessorR4B accessor =
                (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(arguments);

        // --- 1) the filter has a property -> the property value is returned ---------
        Mockito.when((Boolean) hasProperty.invoke(filter)).thenReturn(true);
        Mockito.when((String) getProperty.invoke(filter)).thenReturn("urn:oid:2.16.840.1.113883.2.22.1");

        Optional<String> result = accessor.getProperty();
        assertTrue("getProperty() must return a value when the filter has a property.", result.isPresent());
        assertEquals("urn:oid:2.16.840.1.113883.2.22.1", result.get());
        assertThat(result, Matchers.equalTo(Optional.of("urn:oid:2.16.840.1.113883.2.22.1")));

        // --- 2) the filter has no property -> an empty Optional is returned ---------
        Mockito.reset(filter);
        Mockito.when((Boolean) hasProperty.invoke(filter)).thenReturn(false);

        Optional<String> emptyResult = accessor.getProperty();
        assertFalse("getProperty() must be empty when the filter has no property.", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));
    }
}
