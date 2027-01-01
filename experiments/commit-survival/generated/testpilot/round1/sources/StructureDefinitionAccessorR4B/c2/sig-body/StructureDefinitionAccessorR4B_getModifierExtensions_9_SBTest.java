// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.IExtension;
import org.hl7.fhir.r4b.model.StructureDefinition;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class StructureDefinitionAccessorR4B_getModifierExtensions_9_SBTest {

    @Test
    public void testGetModifierExtensions() throws Exception {
        // given
        final IExtension firstModifierExtension = Mockito.mock(IExtension.class);
        final IExtension secondModifierExtension = Mockito.mock(IExtension.class);

        final StructureDefinition structureDefinition = Mockito.mock(StructureDefinition.class);
        Mockito.when(structureDefinition.getModifierExtension())
                .thenReturn(Arrays.asList(firstModifierExtension, secondModifierExtension));

        final IExtensionAccessor firstExtensionAccessor = Mockito.mock(IExtensionAccessor.class);
        final IExtensionAccessor secondExtensionAccessor = Mockito.mock(IExtensionAccessor.class);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstModifierExtension, IExtensionAccessor.class))
                .thenReturn(firstExtensionAccessor);
        Mockito.when(cache.getAccessor(secondModifierExtension, IExtensionAccessor.class))
                .thenReturn(secondExtensionAccessor);

        final StructureDefinitionAccessorR4B accessor = createAccessor(cache, structureDefinition);

        // when
        final List<IExtensionAccessor> modifierExtensions = accessor.getModifierExtensions();

        // then every modifier extension is mapped through the cache - in the original order
        assertNotNull(modifierExtensions);
        assertThat(modifierExtensions, Matchers.contains(firstExtensionAccessor, secondExtensionAccessor));
        Mockito.verify(cache).getAccessor(firstModifierExtension, IExtensionAccessor.class);
        Mockito.verify(cache).getAccessor(secondModifierExtension, IExtensionAccessor.class);

        // and a definition without any modifier extension results in an empty list
        final StructureDefinition withoutModifierExtensions = Mockito.mock(StructureDefinition.class);
        Mockito.when(withoutModifierExtensions.getModifierExtension())
                .thenReturn(Collections.<IExtension>emptyList());

        final List<IExtensionAccessor> emptyResult =
                createAccessor(cache, withoutModifierExtensions).getModifierExtensions();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }

    /**
     * Creates the accessor under test by using the constructor that accepts the cache and the
     * {@link StructureDefinition} (in whatever order they are declared).
     */
    private static StructureDefinitionAccessorR4B createAccessor(final IAccessorCache cache,
                                                                 final StructureDefinition structureDefinition) throws Exception {
        for (final Constructor<?> constructor : StructureDefinitionAccessorR4B.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isAssignableFrom(IAccessorCache.class)) {
                    arguments[i] = cache;
                } else if (parameterTypes[i].isAssignableFrom(StructureDefinition.class)) {
                    arguments[i] = structureDefinition;
                } else {
                    arguments[i] = null;
                }
            }
            try {
                constructor.setAccessible(true);
                return (StructureDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        return createAccessorByFieldInjection(cache, structureDefinition);
    }

    /**
     * Fallback: instantiate the accessor without invoking a constructor and inject the
     * collaborators into the corresponding fields.
     */
    private static StructureDefinitionAccessorR4B createAccessorByFieldInjection(final IAccessorCache cache,
                                                                                 final StructureDefinition structureDefinition) throws Exception {
        final StructureDefinitionAccessorR4B accessor =
                Mockito.mock(StructureDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        for (Class<?> type = StructureDefinitionAccessorR4B.class;
             type != null && !Object.class.equals(type);
             type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                field.setAccessible(true);
                if (field.getType().isAssignableFrom(IAccessorCache.class)) {
                    field.set(accessor, cache);
                } else if (field.getType().isAssignableFrom(StructureDefinition.class)) {
                    field.set(accessor, structureDefinition);
                }
            }
        }
        return accessor;
    }
}
