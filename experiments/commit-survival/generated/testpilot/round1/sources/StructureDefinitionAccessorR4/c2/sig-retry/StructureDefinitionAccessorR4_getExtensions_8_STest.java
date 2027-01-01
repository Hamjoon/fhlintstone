// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getExtensions()
public class StructureDefinitionAccessorR4_getExtensions_8_STest {

    /**
     * Creates the accessor under test.
     * <p>
     * The accessor is built through its two argument constructor. The order of the
     * parameters (resource first or cache first) is resolved dynamically, so the test
     * does not depend on the exact declaration order of the constructor parameters.
     */
    private static StructureDefinitionAccessorR4 newAccessor(final StructureDefinition structureDefinition,
                                                             final IAccessorCache cache) {
        for (Constructor<?> constructor : StructureDefinitionAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 2) {
                continue;
            }

            final boolean resourceFirst = parameterTypes[0].isInstance(structureDefinition)
                    && parameterTypes[1].isInstance(cache);
            final boolean cacheFirst = !resourceFirst
                    && parameterTypes[0].isInstance(cache)
                    && parameterTypes[1].isInstance(structureDefinition);

            if (!resourceFirst && !cacheFirst) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                final Object[] arguments = resourceFirst
                        ? new Object[]{structureDefinition, cache}
                        : new Object[]{cache, structureDefinition};
                return (StructureDefinitionAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                throw new AssertionError("Could not instantiate StructureDefinitionAccessorR4", e);
            }
        }
        throw new AssertionError("StructureDefinitionAccessorR4 provides no (resource, cache) constructor");
    }

    @Test
    public void testGetExtensions() {
        // Cache used by the accessor - mocked so that no external state is required.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_SMART_NULLS);

        // A StructureDefinition carrying exactly one extension.
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(
                new Extension("http://example.org/fhir/StructureDefinition/test-extension"));

        StructureDefinitionAccessorR4 accessor = newAccessor(structureDefinition, cache);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // The accessor must never hand out a null container ...
        assertThat(extensions, Matchers.notNullValue());

        // ... and it must expose one accessor per extension of the underlying resource.
        assertThat(extensions, Matchers.hasSize(1));
        assertThat(extensions, Matchers.hasSize(structureDefinition.getExtension().size()));

        // Calling the accessor again must deliver the same result (no side effects).
        ImmutableList<IExtensionAccessor> extensionsOnSecondCall = accessor.getExtensions();
        assertThat(extensionsOnSecondCall, Matchers.notNullValue());
        assertThat(extensionsOnSecondCall, Matchers.hasSize(extensions.size()));

        // The underlying resource must stay untouched.
        assertThat(structureDefinition.getExtension(), Matchers.hasSize(1));
    }
}
