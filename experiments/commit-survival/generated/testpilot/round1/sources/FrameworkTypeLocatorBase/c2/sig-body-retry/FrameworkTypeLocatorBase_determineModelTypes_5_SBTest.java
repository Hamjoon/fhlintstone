// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link FrameworkTypeLocatorBase#determineModelTypes(IElementDefinitionAccessor, java.util.function.Function)}.
 */
public class FrameworkTypeLocatorBase_determineModelTypes_5_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // --- given ------------------------------------------------------------------------
        // An element definition that carries no type information whatsoever. Quoting the FHIR
        // specification, "the type of the element can be left blank in a differential constraint,
        // in which case the type is inherited from the resource" - so the locator must not invent
        // anything, it simply has to report that it could not determine any model type and let the
        // caller fall back to the type of the surrounding resource.
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(element.getId()).thenReturn(Optional.empty());

        // "This element has no type information" has to be expressed by an *empty* collection - and
        // that has to be stated explicitly here. Mockito's default answer can only materialise the
        // JDK collection implementations it knows about (ArrayList, HashSet, HashMap, ...); for a
        // method whose declared return type is a Guava type such as ImmutableList it therefore
        // hands back null instead of an empty collection. Leaving getType() un-stubbed thus did not
        // mean "no types" but "null", which made the code under test fail with
        // "Cannot invoke ImmutableList.isEmpty() because types is null".
        Mockito.when(element.getType()).thenReturn(ImmutableList.<String>of());

        // FrameworkTypeLocatorBase is instantiated through Mockito so that we do not have to know
        // about (possibly abstract) collaborators of its constructor - the method under test is
        // executed with its real implementation.
        final FrameworkTypeLocatorBase typeLocator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);
        initializeLoggerIfNecessary(typeLocator);

        final AtomicInteger preferredTypeMapperCalls = new AtomicInteger(0);

        // --- when -------------------------------------------------------------------------
        final var mappedTypes = typeLocator.determineModelTypes(element, uri -> {
            preferredTypeMapperCalls.incrementAndGet();
            return Optional.empty();
        });

        // --- then -------------------------------------------------------------------------
        assertNotNull("determineModelTypes(...) must never return null", mappedTypes);
        assertTrue("An element without any type information must not be mapped to a model type, but got: "
                        + mappedTypes,
                mappedTypes.isEmpty());
        assertEquals("The preferred type mapper must not be consulted for an element without types",
                0, preferredTypeMapperCalls.get());
    }

    /**
     * The class under test logs through a {@code logger} field. Because the instance is created by
     * Mockito (i.e. without running the class' own constructor/field initializers) that field may
     * still be {@code null}, which would blow up on the very first {@code logger.entry(...)} call.
     * Therefore we initialize a non-static logger field if - and only if - it is still unset.
     */
    private static void initializeLoggerIfNecessary(final Object target) throws Exception {
        for (Class<?> clazz = target.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            final Field field;
            try {
                field = clazz.getDeclaredField("logger");
            } catch (final NoSuchFieldException e) {
                continue; // the field is declared further up the hierarchy (or does not exist)
            }
            if (Modifier.isStatic(field.getModifiers()) || !Logger.class.isAssignableFrom(field.getType())) {
                return; // statically initialized (or not an slf4j logger) - nothing to do here
            }
            field.setAccessible(true);
            if (field.get(target) == null) {
                field.set(target, LoggerFactory.getLogger(clazz));
            }
            return;
        }
    }
}
