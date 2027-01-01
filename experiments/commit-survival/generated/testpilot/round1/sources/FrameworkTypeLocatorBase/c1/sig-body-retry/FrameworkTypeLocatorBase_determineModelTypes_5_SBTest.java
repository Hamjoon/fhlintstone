// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class FrameworkTypeLocatorBase_determineModelTypes_5_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // FrameworkTypeLocatorBase is an abstract base class - create a mock that delegates
        // to the real implementation so that determineModelTypes(...) is actually executed.
        final FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // An element definition that carries no type information at all. According to the
        // quoted FHIR specification the type of an element may be left blank (e.g. in a
        // differential constraint), in which case the locator cannot contribute any mapped
        // types and simply returns an empty collection.
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.doReturn(Optional.empty()).when(element).getId();

        // NOTE: getType() does not return a plain java.util.List but an immutable list type,
        // therefore a java.util.Collections.emptyList() cannot be handed back to Mockito
        // (WrongTypeOfReturnValue). The empty instance is therefore created from the declared
        // return type of getType() itself, which keeps this test independent of the concrete
        // immutable list implementation that happens to be used.
        final Class<?> typeReturnType =
                IElementDefinitionAccessor.class.getMethod("getType").getReturnType();
        Mockito.doReturn(emptyCollectionOf(typeReturnType)).when(element).getType();

        // The preferred type mapper is irrelevant here - it is never consulted because the
        // element has no types to resolve. The lambda is passed untyped so that no external
        // type names have to be referenced.
        final var result = locator.determineModelTypes(element, uri -> Optional.empty());

        assertNotNull("determineModelTypes must never return null", result);
        assertTrue("An element without type information must yield no mapped types", result.isEmpty());
        assertEquals("An element without type information must yield no mapped types", 0, result.size());

        // Sanity check: the element really was inspected for its types.
        Mockito.verify(element, Mockito.atLeastOnce()).getType();
    }

    /**
     * Creates an empty instance of the given (immutable) collection type by trying the usual
     * factory methods and constructors. Falls back to an unmodifiable empty list if nothing
     * matching can be found.
     */
    private static Object emptyCollectionOf(Class<?> type) throws Exception {
        if (type == null || Object.class.equals(type)) {
            return Collections.emptyList();
        }

        // static factories such as ImmutableList.of(), ImmutableList.emptyList(), List.of(), ...
        for (String factoryMethodName : new String[] {"of", "emptyList", "empty"}) {
            final Object created = invokeStaticNoArgFactory(type, factoryMethodName);
            if (created != null) {
                return created;
            }
        }

        // static copy factory such as ImmutableList.copyOf(Collection)
        try {
            final Method copyOf = type.getMethod("copyOf", Collection.class);
            if (Modifier.isStatic(copyOf.getModifiers())
                    && type.isAssignableFrom(copyOf.getReturnType())) {
                return copyOf.invoke(null, Collections.emptyList());
            }
        } catch (ReflectiveOperationException ignored) {
            // try the next candidate
        }

        // constructor taking a java.util.Collection
        try {
            final Constructor<?> constructor = type.getConstructor(Collection.class);
            return constructor.newInstance(Collections.emptyList());
        } catch (ReflectiveOperationException ignored) {
            // try the next candidate
        }

        return Collections.emptyList();
    }

    private static Object invokeStaticNoArgFactory(Class<?> type, String methodName) {
        try {
            final Method factory = type.getMethod(methodName);
            if (Modifier.isStatic(factory.getModifiers())
                    && type.isAssignableFrom(factory.getReturnType())) {
                return factory.invoke(null);
            }
        } catch (ReflectiveOperationException ignored) {
            // try the next candidate
        }
        return null;
    }
}
