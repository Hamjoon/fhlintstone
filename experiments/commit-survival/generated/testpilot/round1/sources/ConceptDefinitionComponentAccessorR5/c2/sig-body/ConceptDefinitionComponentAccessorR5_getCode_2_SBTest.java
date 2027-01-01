// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.concept.hasCode()) {
//             return Optional.of(this.concept.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptDefinitionComponentAccessorR5_getCode_2_SBTest {

    @Test
    public void testGetCode() throws Exception {
        final String expectedCode = "urn:oid:1.2.276.0.398026#1.0.1";

        // --- case 1: the wrapped concept carries a code -------------------
        ConceptDefinitionComponent conceptWithCode = new ConceptDefinitionComponent();
        conceptWithCode.setCode(expectedCode);

        ConceptDefinitionComponentAccessorR5 accessor = newAccessor(conceptWithCode);
        assertNotNull("the accessor under test must have been created", accessor);

        Optional<String> code = accessor.getCode();
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present when the concept has a code", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(expectedCode)));

        // --- case 2: the wrapped concept has no code ----------------------
        ConceptDefinitionComponent conceptWithoutCode = new ConceptDefinitionComponent();

        ConceptDefinitionComponentAccessorR5 accessorWithoutCode = newAccessor(conceptWithoutCode);
        Optional<String> emptyCode = accessorWithoutCode.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty when the concept has no code", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates the accessor for the given concept, no matter which constructor
     * signature the accessor exposes (with or without an {@link IAccessorCache}).
     */
    private static ConceptDefinitionComponentAccessorR5 newAccessor(ConceptDefinitionComponent concept) throws Exception {
        List<Constructor<?>> candidates = new ArrayList<Constructor<?>>();
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            candidates.add(constructor);
        }
        // prefer the constructors that really receive the wrapped concept
        candidates.sort(new java.util.Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(score(left, concept), score(right, concept));
            }
        });

        for (Constructor<?> constructor : candidates) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (ConceptDefinitionComponent.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = concept;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(IAccessorCache.class);
                } else {
                    arguments[i] = null;
                }
            }
            try {
                constructor.setAccessible(true);
                return (ConceptDefinitionComponentAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next available constructor
            }
        }

        // last resort: create the instance without a constructor call and inject the concept
        ConceptDefinitionComponentAccessorR5 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Field conceptField = findField(ConceptDefinitionComponentAccessorR5.class, "concept");
        if (conceptField != null) {
            conceptField.setAccessible(true);
            conceptField.set(accessor, concept);
        }
        return accessor;
    }

    private static int score(final Constructor<?> constructor, final ConceptDefinitionComponent concept) {
        boolean receivesConcept = false;
        int penalty = 0;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (ConceptDefinitionComponent.class.isAssignableFrom(parameterType)) {
                receivesConcept = true;
            } else if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                penalty += 10;
            }
        }
        if (!receivesConcept) {
            penalty += 1000;
        }
        return penalty;
    }

    private static Field findField(final Class<?> type, final String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
