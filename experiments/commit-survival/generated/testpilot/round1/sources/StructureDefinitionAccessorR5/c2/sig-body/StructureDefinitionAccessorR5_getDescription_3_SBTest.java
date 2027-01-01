// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR5
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.structureDefinition.hasDescription()) {
//             return Optional.of(this.structureDefinition.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR5_getDescription_3_SBTest {

    private static final String DESCRIPTION = "A detailed description of the structure definition.";

    /**
     * Candidate model classes for the wrapped structure definition (FHIR R5 first, FHIR R4 as fallback).
     */
    private static final String[] STRUCTURE_DEFINITION_CLASSES = {
            "org.hl7.fhir.r5.model.StructureDefinition",
            "org.hl7.fhir.r4.model.StructureDefinition"
    };

    @Test
    public void testGetDescription() throws Exception {
        Method getDescription = StructureDefinitionAccessorR5.class.getMethod("getDescription");

        // 1) a structure definition that carries a description -> Optional.of(description)
        StructureDefinitionAccessorR5 accessor = newAccessor(DESCRIPTION);
        @SuppressWarnings("unchecked")
        Optional<String> result = (Optional<String>) getDescription.invoke(accessor);
        assertThat(result, Matchers.equalTo(Optional.of(DESCRIPTION)));

        // 2) a structure definition without a description -> Optional.empty()
        StructureDefinitionAccessorR5 emptyAccessor = newAccessor(null);
        @SuppressWarnings("unchecked")
        Optional<String> emptyResult = (Optional<String>) getDescription.invoke(emptyAccessor);
        assertEquals(Optional.empty(), emptyResult);
    }

    /**
     * Creates an accessor around a freshly created structure definition carrying the given description.
     */
    private static StructureDefinitionAccessorR5 newAccessor(String description) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            int modelIndex = structureDefinitionParameter(parameterTypes);
            if (modelIndex < 0) {
                continue;
            }
            Object structureDefinition = newStructureDefinition(parameterTypes[modelIndex], description);
            constructor.setAccessible(true);
            return (StructureDefinitionAccessorR5) constructor
                    .newInstance(argumentsFor(constructor, modelIndex, structureDefinition));
        }
        throw new AssertionError("StructureDefinitionAccessorR5 exposes no constructor taking a StructureDefinition");
    }

    /**
     * Returns the index of the constructor parameter holding the structure definition, or -1 if there is none.
     */
    private static int structureDefinitionParameter(Class<?>[] parameterTypes) {
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if ("StructureDefinition".equals(parameterType.getSimpleName())) {
                return i;
            }
            for (String className : STRUCTURE_DEFINITION_CLASSES) {
                if (isStructureDefinition(parameterType, className)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static boolean isStructureDefinition(Class<?> parameterType, String className) {
        try {
            return parameterType.isAssignableFrom(Class.forName(className));
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Instantiates the concrete structure definition model and sets its description.
     */
    private static Object newStructureDefinition(Class<?> parameterType, String description) throws Exception {
        for (String className : STRUCTURE_DEFINITION_CLASSES) {
            Class<?> modelClass;
            try {
                modelClass = Class.forName(className);
            } catch (ClassNotFoundException e) {
                continue;
            }
            if (!parameterType.isAssignableFrom(modelClass)) {
                continue;
            }
            Object instance = modelClass.getDeclaredConstructor().newInstance();
            modelClass.getMethod("setDescription", String.class).invoke(instance, description);
            return instance;
        }
        throw new AssertionError("No FHIR StructureDefinition model class found on the classpath");
    }

    /**
     * Builds the constructor arguments: the structure definition plus mocks/defaults for the remaining parameters.
     */
    private static Object[] argumentsFor(Constructor<?> constructor, int modelIndex, Object structureDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i == modelIndex) {
                arguments[i] = structureDefinition;
            } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else if (parameterTypes[i] == boolean.class) {
                arguments[i] = Boolean.FALSE;
            } else if (parameterTypes[i] == int.class) {
                arguments[i] = Integer.valueOf(0);
            } else if (parameterTypes[i] == long.class) {
                arguments[i] = Long.valueOf(0L);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }
}
