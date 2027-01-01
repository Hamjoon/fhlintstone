// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// FIX: there is no top level type "org.hl7.fhir.r4.model.ConceptDefinitionComponent".
// The concept definition component is a *nested* class of ConceptContainer, so it has to be
// referenced as ConceptContainer.ConceptDefinitionComponent.
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptContainer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4_getCode_2_SBTest {

    private static final String TEST_SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String TEST_VALUE = "AMB";
    private static final String TEST_CODE = TEST_SYSTEM + "#" + TEST_VALUE;

    @Test
    public void testGetCode() throws Exception {
        // given a concept definition component that carries a code ...
        final ConceptContainer.ConceptDefinitionComponent conceptWithCode =
                new ConceptContainer.ConceptDefinitionComponent();
        conceptWithCode.setCode(testCode());

        final ConceptDefinitionComponentAccessorR4 accessorWithCode = newAccessor(conceptWithCode);

        // ... the code is returned wrapped in a present Optional
        final Optional<?> code = accessorWithCode.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when the concept has a code", code.isPresent());
        assertThat("the accessor must expose the code of the concept",
                render(code.get()), Matchers.containsString(TEST_VALUE));

        // given a concept definition component without a code ...
        final ConceptContainer.ConceptDefinitionComponent conceptWithoutCode =
                new ConceptContainer.ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR4 accessorWithoutCode = newAccessor(conceptWithoutCode);

        // ... an empty Optional is returned
        final Optional<?> noCode = accessorWithoutCode.getCode();
        assertNotNull("getCode() must never return null", noCode);
        assertFalse("getCode() must be empty when the concept has no code", noCode.isPresent());
        assertEquals("getCode() must be empty when the concept has no code", Optional.empty(), noCode);
    }

    /**
     * Builds the code element that is placed onto the concept definition component.
     */
    private static CodeableConcept testCode() {
        final CodeableConcept code = new CodeableConcept();
        code.setText(TEST_CODE);
        code.addCoding(new Coding(TEST_SYSTEM, TEST_VALUE, TEST_CODE));
        return code;
    }

    /**
     * Renders whatever the accessor returned so that it can be inspected independently of the
     * concrete value type behind the Optional.
     */
    private static String render(final Object value) {
        return value == null ? "null" : String.valueOf(value);
    }

    /**
     * Creates the accessor under test. The constructor is resolved reflectively so that the
     * test does not depend on the exact constructor signature: the component itself is passed
     * to the matching parameter, further parameters (e.g. the accessor cache) are mocked.
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(
            final ConceptContainer.ConceptDefinitionComponent concept) throws Exception {
        for (final Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            boolean hasConcept = false;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(concept)) {
                    arguments[i] = concept;
                    hasConcept = true;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (final Throwable notMockable) {
                        usable = false;
                        break;
                    }
                }
            }
            if (!usable || !hasConcept) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
            } catch (final Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return newAccessorWithInjectedField(concept);
    }

    private static ConceptDefinitionComponentAccessorR4 newAccessorWithInjectedField(
            final ConceptContainer.ConceptDefinitionComponent concept) throws Exception {
        ConceptDefinitionComponentAccessorR4 accessor = null;
        try {
            accessor = Mockito.mock(ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        } catch (final Throwable notMockable) {
            accessor = null;
        }
        if (accessor == null) {
            final Constructor<?> constructor = ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            accessor = (ConceptDefinitionComponentAccessorR4) constructor.newInstance();
        }
        for (final Field field : declaredFields(ConceptDefinitionComponentAccessorR4.class)) {
            if (field.getType().isInstance(concept)) {
                field.setAccessible(true);
                field.set(accessor, concept);
            }
        }
        return accessor;
    }

    private static List<Field> declaredFields(final Class<?> type) {
        final List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
        }
        return fields;
    }
}
