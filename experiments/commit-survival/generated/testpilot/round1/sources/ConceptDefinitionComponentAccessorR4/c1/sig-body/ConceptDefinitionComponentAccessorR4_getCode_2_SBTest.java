// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.concept.hasCode()) {
//             return Optional.of(this.concept.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptDefinitionComponentAccessorR4_getCode_2_SBTest {

    @Test
    public void testGetCode() throws Exception {
        final String code = "http://terminology.hl7.org/CodeSystem/test#test-code";

        // ------------------------------------------------------------------
        // the wrapped concept model the accessor delegates to (field "concept")
        // ------------------------------------------------------------------
        Field conceptField = null;
        for (Class<?> type = ConceptDefinitionComponentAccessorR4.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            try {
                conceptField = type.getDeclaredField("concept");
                break;
            } catch (NoSuchFieldException notDeclaredHere) {
                // keep searching up the hierarchy
            }
        }
        assertNotNull("the accessor is expected to hold a 'concept'", conceptField);
        conceptField.setAccessible(true);
        Class<?> conceptType = conceptField.getType();

        Method hasCodeMethod = conceptType.getMethod("hasCode");
        Method getCodeMethod = conceptType.getMethod("getCode");
        hasCodeMethod.setAccessible(true);
        getCodeMethod.setAccessible(true);

        Object concept = Mockito.mock(conceptType);

        // ------------------------------------------------------------------
        // an accessor instance wired with that concept
        // ------------------------------------------------------------------
        ConceptDefinitionComponentAccessorR4 accessor = null;
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length && usable; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isPrimitive() || parameterType.isEnum()) {
                    usable = false;
                } else if (parameterType == String.class) {
                    arguments[i] = "";
                } else if (parameterType.isArray()) {
                    arguments[i] = Array.newInstance(parameterType.getComponentType(), 0);
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable notMockable) {
                        usable = false;
                    }
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                accessor = (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
                break;
            } catch (Throwable failed) {
                // try the next constructor
            }
        }
        if (accessor == null) {
            // last resort: an instance that was built without running a constructor
            accessor = Mockito.mock(ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        }
        conceptField.set(accessor, concept);

        // ------------------------------------------------------------------
        // concept.hasCode() == true  ->  the code is returned
        // ------------------------------------------------------------------
        Mockito.doReturn(Boolean.TRUE).when(concept);
        hasCodeMethod.invoke(concept);
        Mockito.doReturn(code).when(concept);
        getCodeMethod.invoke(concept);

        Optional<String> result = accessor.getCode();
        assertNotNull("getCode() must never return null", result);
        assertThat(result, is(Optional.of(code)));

        // ------------------------------------------------------------------
        // concept.hasCode() == false ->  an empty optional is returned
        // ------------------------------------------------------------------
        Mockito.doReturn(Boolean.FALSE).when(concept);
        hasCodeMethod.invoke(concept);

        Optional<String> emptyResult = accessor.getCode();
        assertNotNull("getCode() must never return null", emptyResult);
        assertThat(emptyResult, is(Optional.<String>empty()));
    }
}
