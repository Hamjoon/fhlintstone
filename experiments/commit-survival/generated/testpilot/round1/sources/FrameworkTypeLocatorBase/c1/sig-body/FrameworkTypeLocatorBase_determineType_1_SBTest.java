// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Optional;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase
// public Optional<TypeName> determineType(URI resourceURI)
public class FrameworkTypeLocatorBase_determineType_1_SBTest {

    /** Logical name of the structure/resource that is looked up in the context provider. */
    private static final String STRUCTURE_NAME = "SampleStructure";

    /** Fully qualified name that the element definition reports as its implementing class. */
    private static final String IMPLEMENTING_CLASS = "de.fhlintstone.accessors.model.SampleElement";

    @Test
    public void testDetermineType() throws Exception {
        // given ------------------------------------------------------------------
        final IElementDefinitionAccessor elementDefinition = mock(IElementDefinitionAccessor.class);
        when(elementDefinition.getImplementingClass()).thenReturn(IMPLEMENTING_CLASS);

        final IContextProvider contextProvider = mock(IContextProvider.class);
        when(contextProvider.getElementDefinition(STRUCTURE_NAME)).thenReturn(Optional.of(elementDefinition));

        final FrameworkTypeLocatorBase locator = newLocator(contextProvider);

        // when -------------------------------------------------------------------
        final Optional<?> determinedType =
                locator.determineType(URI.create(hl7StructureDefinitionPrefix() + STRUCTURE_NAME));

        // then -------------------------------------------------------------------
        assertThat("determineType must never return null", determinedType, is(notNullValue()));
        assertTrue("the implementing class of the element definition must be resolved",
                determinedType.isPresent());
        assertEquals(IMPLEMENTING_CLASS, determinedType.get().toString());

        Mockito.verify(contextProvider).getElementDefinition(STRUCTURE_NAME);
    }

    /**
     * Builds a locator instance for the given context provider. The concrete constructor
     * signature of the base class is resolved dynamically so that the test does not depend
     * on the visibility of the constructor.
     */
    private static FrameworkTypeLocatorBase newLocator(final IContextProvider contextProvider) throws Exception {
        for (final Constructor<?> constructor : FrameworkTypeLocatorBase.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && IContextProvider.class.isAssignableFrom(parameterTypes[0])) {
                constructor.setAccessible(true);
                return (FrameworkTypeLocatorBase) constructor.newInstance(contextProvider);
            }
        }

        final Constructor<?> defaultConstructor = FrameworkTypeLocatorBase.class.getDeclaredConstructor();
        defaultConstructor.setAccessible(true);
        final FrameworkTypeLocatorBase locator = (FrameworkTypeLocatorBase) defaultConstructor.newInstance();
        injectContextProvider(locator, contextProvider);
        return locator;
    }

    /** Sets the {@code contextProvider} field somewhere in the class hierarchy. */
    private static void injectContextProvider(final Object target, final IContextProvider contextProvider)
            throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField("contextProvider");
                field.setAccessible(true);
                field.set(target, contextProvider);
                return;
            } catch (final NoSuchFieldException ignored) {
                // continue with the next type of the hierarchy
            }
        }
        throw new IllegalStateException("No contextProvider field found in " + target.getClass());
    }

    /** Reads the HL7 structure definition prefix used by the locator. */
    private static String hl7StructureDefinitionPrefix() {
        for (Class<?> type = FrameworkTypeLocatorBase.class; type != null && type != Object.class;
                type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || !String.class.equals(field.getType())
                        || !field.getName().contains("STRUCTURE_DEFINITION")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object value = field.get(null);
                    if (value instanceof String) {
                        return (String) value;
                    }
                } catch (final IllegalAccessException ignored) {
                    // continue with the next candidate field
                }
            }
        }
        return "hl7-structure-definition:";
    }
}
