// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4B_getFilter_2_SBTest {

    /**
     * Candidate fully qualified names of the FHIR {@code ConceptSet} model class.
     * The model package depends on the FHIR version used by the project (R4B, R4, R5, ...),
     * therefore the model types are resolved reflectively instead of being imported directly.
     */
    private static final String[] CONCEPT_SET_CLASS_NAMES = {
            "org.hl7.fhir.r4b.model.ConceptSet",
            "org.hl7.fhir.r4.model.ConceptSet",
            "org.hl7.fhir.r5.model.ConceptSet",
            "org.hl7.fhir.dstu3.model.ConceptSet",
            "org.hl7.fhir.dstu2016may.model.ConceptSet",
            "org.hl7.fhir.dstu2.model.ConceptSet"
    };

    @Test
    public void testGetFilter() throws Exception {
        // given ------------------------------------------------------------------
        Class<?> componentType = nestedModelType("ConceptSetComponent");
        Class<?> filterType = nestedModelType("ConceptSetFilter");

        Object firstFilter = newFilter(filterType, "code-one", null);
        Object secondFilter = newFilter(filterType, null, "system-two");

        Object component = Mockito.mock(componentType);
        Method getFilterMethod = componentType.getMethod("getFilter");
        Mockito.when(getFilterMethod.invoke(component)).thenReturn(Arrays.asList(firstFilter, secondFilter));

        IConceptSetFilterComponentAccessor firstAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        IConceptSetFilterComponentAccessor secondAccessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Method getAccessorMethod = accessorLookupMethod();
        stubAccessor(cache, getAccessorMethod, firstFilter, firstAccessor);
        stubAccessor(cache, getAccessorMethod, secondFilter, secondAccessor);

        ConceptSetComponentAccessorR4B accessor = newAccessor(component, cache);

        // when -----------------------------------------------------------------
        List<IConceptSetFilterComponentAccessor> filter = readFilter(accessor);

        // then -----------------------------------------------------------------
        assertThat("getFilter() must never return null", filter, Matchers.notNullValue());
        assertThat("every filter of the component must be mapped", filter, Matchers.hasSize(2));
        assertThat("the filters must be mapped in their original order",
                filter, Matchers.contains(firstAccessor, secondAccessor));
        assertSame(firstAccessor, filter.get(0));
        assertSame(secondAccessor, filter.get(1));

        verifyAccessorLookup(cache, getAccessorMethod, firstFilter);
        verifyAccessorLookup(cache, getAccessorMethod, secondFilter);
        Mockito.verifyNoMoreInteractions(cache);

        // and: a component without filters yields an empty (but never null) list
        Object emptyComponent = Mockito.mock(componentType);
        Mockito.when(getFilterMethod.invoke(emptyComponent)).thenReturn(Collections.emptyList());
        IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);

        List<IConceptSetFilterComponentAccessor> emptyFilter = readFilter(newAccessor(emptyComponent, emptyCache));

        assertThat("an empty filter list must be mapped to an empty list", emptyFilter, Matchers.empty());
        Mockito.verifyNoMoreInteractions(emptyCache);
    }

    // ------------------------------------------------------------------------
    // model helpers (resolve the FHIR model types without a compile time import)
    // ------------------------------------------------------------------------

    private static Class<?> conceptSetType() {
        for (String name : CONCEPT_SET_CLASS_NAMES) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("None of the known FHIR ConceptSet model classes is on the class path.");
    }

    private static Class<?> nestedModelType(String simpleName) {
        Class<?> conceptSet = conceptSetType();
        for (Class<?> nested : conceptSet.getDeclaredClasses()) {
            if (simpleName.equals(nested.getSimpleName())) {
                return nested;
            }
        }
        throw new IllegalStateException("Nested type '" + simpleName + "' not found in " + conceptSet.getName());
    }

    private static Object newFilter(Class<?> filterType, String code, String system) throws Exception {
        Constructor<?> constructor = filterType.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object filter = constructor.newInstance();
        if (code != null) {
            filterType.getMethod("setCode", String.class).invoke(filter, code);
        }
        if (system != null) {
            filterType.getMethod("setSystem", String.class).invoke(filter, system);
        }
        return filter;
    }

    @SuppressWarnings("unchecked")
    private static List<IConceptSetFilterComponentAccessor> readFilter(ConceptSetComponentAccessorR4B accessor) {
        return (List<IConceptSetFilterComponentAccessor>) (List<?>) accessor.getFilter();
    }

    // ------------------------------------------------------------------------
    // accessor cache helpers
    // ------------------------------------------------------------------------

    private static Method accessorLookupMethod() {
        Method fallback = null;
        for (Method method : IAccessorCache.class.getMethods()) {
            if (!"getAccessor".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (Class.class.equals(parameterTypes[1]) && !parameterTypes[0].isPrimitive()) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("IAccessorCache#getAccessor(..) not found.");
    }

    private static void stubAccessor(IAccessorCache cache, Method getAccessor, Object model,
            IConceptSetFilterComponentAccessor accessor) {
        Mockito.when(invokeGetAccessor(cache, getAccessor, model)).thenReturn(accessor);
    }

    private static void verifyAccessorLookup(IAccessorCache cache, Method getAccessor, Object model) {
        IAccessorCache verifier = Mockito.verify(cache, Mockito.times(1));
        try {
            getAccessor.invoke(verifier, model, IConceptSetFilterComponentAccessor.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not verify " + getAccessor + " on the accessor cache.", e);
        }
    }

    private static Object invokeGetAccessor(IAccessorCache cache, Method getAccessor, Object model) {
        try {
            return getAccessor.invoke(cache, model, IConceptSetFilterComponentAccessor.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not invoke " + getAccessor + " on the accessor cache.", e);
        }
    }

    // ------------------------------------------------------------------------
    // instantiation helpers
    // ------------------------------------------------------------------------

    /**
     * Builds the accessor under test with the given component and accessor cache.
     */
    private static ConceptSetComponentAccessorR4B newAccessor(Object component, IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            int cacheIndex = -1;
            int componentIndex = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (cacheIndex < 0 && IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    cacheIndex = i;
                } else if (componentIndex < 0 && parameterTypes[i].isInstance(component)) {
                    componentIndex = i;
                }
            }
            if (cacheIndex < 0 || componentIndex < 0) {
                continue;
            }

            Object[] arguments = new Object[parameterTypes.length];
            arguments[cacheIndex] = cache;
            arguments[componentIndex] = component;
            try {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // fall through to the reflective fallback below
            }
        }

        // Fallback: create the instance without a constructor call and inject the collaborators.
        ConceptSetComponentAccessorR4B accessor =
                Mockito.mock(ConceptSetComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        injectCollaborators(accessor, component, cache);
        return accessor;
    }

    private static void injectCollaborators(Object target, Object component, IAccessorCache cache) throws Exception {
        boolean cacheInjected = false;
        boolean componentInjected = false;
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                if (!cacheInjected && IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.set(target, cache);
                    cacheInjected = true;
                } else if (!componentInjected && !IAccessorCache.class.isAssignableFrom(field.getType())
                        && field.getType().isInstance(component)
                        && field.getName().toLowerCase().contains("component")) {
                    field.set(target, component);
                    componentInjected = true;
                }
            }
        }
    }
}
