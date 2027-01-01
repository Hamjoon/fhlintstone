// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4b.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getBaseDefinition()
// @Override
//     public Optional<String> getBaseDefinition() {
//         if (this.structureDefinition.hasBaseDefinition()) {
//             return Optional.of(this.structureDefinition.getBaseDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class StructureDefinitionAccessorR4B_getBaseDefinition_5_SBTest {

    private static final String BASE_DEFINITION = "de.ihe.example.basestructure";

    @Test
    public void testGetBaseDefinition() throws Exception {
        // given: a structure definition that carries a base definition
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setBaseDefinition(BASE_DEFINITION);

        StructureDefinitionAccessorR4B accessor = createAccessor(structureDefinition);

        // when
        Optional<String> baseDefinition = accessor.getBaseDefinition();

        // then: the base definition is wrapped into an optional
        assertTrue("The base definition must be reported as present.", baseDefinition.isPresent());
        assertThat(baseDefinition.get(), Matchers.equalTo(BASE_DEFINITION));

        // and: a structure definition without a base definition yields an empty optional
        StructureDefinitionAccessorR4B accessorWithoutBase = createAccessor(new StructureDefinition());
        Optional<String> missingBaseDefinition = accessorWithoutBase.getBaseDefinition();

        assertFalse("A missing base definition must yield an empty optional.", missingBaseDefinition.isPresent());
    }

    /**
     * Creates an accessor bound to the given structure definition. The creation is done reflectively so that
     * the test does not depend on the exact constructor signature of the accessor (resource only, resource plus
     * {@link IAccessorCache}, ...).
     */
    private static StructureDefinitionAccessorR4B createAccessor(StructureDefinition structureDefinition) throws Exception {
        Constructor<?>[] constructors = StructureDefinitionAccessorR4B.class.getDeclaredConstructors();

        // first pass: prefer a constructor that accepts the structure definition itself
        for (Constructor<?> constructor : constructors) {
            if (takesStructureDefinition(constructor)) {
                StructureDefinitionAccessorR4B accessor = instantiate(constructor, structureDefinition);
                if (accessor != null) {
                    return accessor;
                }
            }
        }

        // second pass: any constructor we are able to call
        for (Constructor<?> constructor : constructors) {
            StructureDefinitionAccessorR4B accessor = instantiate(constructor, structureDefinition);
            if (accessor != null) {
                return accessor;
            }
        }

        // last resort: create the instance without running a constructor and fill the state manually
        StructureDefinitionAccessorR4B accessor =
                Mockito.mock(StructureDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        injectStructureDefinition(accessor, structureDefinition);
        return accessor;
    }

    private static boolean takesStructureDefinition(Constructor<?> constructor) {
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (parameterType.isAssignableFrom(StructureDefinition.class)) {
                return true;
            }
        }
        return false;
    }

    private static StructureDefinitionAccessorR4B instantiate(Constructor<?> constructor,
                                                              StructureDefinition structureDefinition) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isAssignableFrom(StructureDefinition.class)) {
                arguments[i] = structureDefinition;
            } else if (parameterTypes[i].isAssignableFrom(IAccessorCache.class)) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else {
                return null; // unsupported parameter type -> skip this constructor
            }
        }

        try {
            constructor.setAccessible(true);
            StructureDefinitionAccessorR4B accessor =
                    (StructureDefinitionAccessorR4B) constructor.newInstance(arguments);
            injectStructureDefinition(accessor, structureDefinition);
            return accessor;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static void injectStructureDefinition(StructureDefinitionAccessorR4B accessor,
                                                  StructureDefinition structureDefinition) {
        for (Class<?> type = accessor.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                try {
                    if (Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    if (!field.getType().isAssignableFrom(StructureDefinition.class)) {
                        continue;
                    }
                    field.setAccessible(true);
                    field.set(accessor, structureDefinition);
                    return;
                } catch (IllegalAccessException | RuntimeException e) {
                    // try the next candidate field
                }
            }
        }
    }
}
