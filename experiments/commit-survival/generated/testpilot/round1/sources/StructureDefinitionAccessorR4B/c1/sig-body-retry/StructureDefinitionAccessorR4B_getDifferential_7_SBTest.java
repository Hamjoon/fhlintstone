// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests {@link StructureDefinitionAccessorR4B#getDifferential()}.
 */
public class StructureDefinitionAccessorR4B_getDifferential_7_SBTest {

    @Test
    public void testGetDifferential() throws Exception {
        // ------------------------------------------------------------------
        // fixtures
        // ------------------------------------------------------------------
        StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IStructureDefinitionDifferentialComponentAccessor differentialAccessor =
                Mockito.mock(IStructureDefinitionDifferentialComponentAccessor.class);

        // The generated model does not expose a nested "DifferentialComponent" class, therefore the
        // concrete type of the differential is resolved reflectively from the model itself.
        Object differential = newDifferentialFixture();

        Mockito.doReturn(true).when(structureDefinition).hasDifferential();
        Mockito.doReturn(differential).when(structureDefinition).getDifferential();
        Mockito.doReturn(differentialAccessor).when(cache)
                .getAccessor(Mockito.any(), Mockito.eq(IStructureDefinitionDifferentialComponentAccessor.class));

        StructureDefinitionAccessorR4B accessor = newAccessor(structureDefinition, cache);

        // ------------------------------------------------------------------
        // the definition carries a differential -> the cached accessor is returned
        // ------------------------------------------------------------------
        Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();

        assertTrue("getDifferential() must return a value when the definition has a differential",
                result.isPresent());
        assertNotNull("the returned differential accessor must not be null", result.get());
        assertSame("the accessor of the differential component taken from the cache must be returned",
                differentialAccessor, result.get());

        // ------------------------------------------------------------------
        // no differential -> Optional.empty()
        // ------------------------------------------------------------------
        Mockito.doReturn(false).when(structureDefinition).hasDifferential();

        Optional<IStructureDefinitionDifferentialComponentAccessor> empty = accessor.getDifferential();

        assertFalse("getDifferential() must be empty when the definition has no differential",
                empty.isPresent());
    }

    /**
     * Creates a fixture object of exactly the type returned by
     * {@link StructureDefinition#getDifferential()} without hard coding that type.
     */
    private static Object newDifferentialFixture() {
        try {
            Method getter = StructureDefinition.class.getMethod("getDifferential");
            Class<?> differentialType = getter.getReturnType();
            return Mockito.mock(differentialType);
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Builds an accessor working on the given (mocked) structure definition and accessor cache.
     */
    private static StructureDefinitionAccessorR4B newAccessor(StructureDefinition structureDefinition,
                                                              IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(structureDefinition)
                    && parameterTypes[1].isInstance(cache)) {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR4B) constructor.newInstance(structureDefinition, cache);
            }
        }

        // no matching constructor: create the instance without running a constructor
        // and inject the mocked collaborators instead
        StructureDefinitionAccessorR4B accessor =
                Mockito.mock(StructureDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        setField(accessor, StructureDefinition.class, structureDefinition);
        setField(accessor, IAccessorCache.class, cache);
        return accessor;
    }

    /**
     * Sets the first non static field of the given type found in the class hierarchy.
     */
    private static void setField(Object target, Class<?> declaredType, Object value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (declaredType.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, value);
                    return;
                }
            }
        }
        throw new IllegalStateException("No field of type " + declaredType.getName()
                + " found in " + target.getClass().getName());
    }
}
