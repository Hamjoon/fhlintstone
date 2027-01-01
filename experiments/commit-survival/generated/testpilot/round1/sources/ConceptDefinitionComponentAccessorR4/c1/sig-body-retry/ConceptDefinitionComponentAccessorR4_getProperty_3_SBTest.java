// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
public class ConceptDefinitionComponentAccessorR4_getProperty_3_SBTest {

    /**
     * The FHIR model types are not resolvable from this test compilation, therefore the wrapped
     * concept is discovered through the accessor itself: the implementation reads {@code this.concept}.
     */
    private static boolean hasNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static Field findConceptField() {
        for (Class<?> current = ConceptDefinitionComponentAccessorR4.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if ("concept".equals(field.getName()) && !Modifier.isStatic(field.getModifiers())) {
                    return field;
                }
            }
        }
        for (Class<?> current = ConceptDefinitionComponentAccessorR4.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && !field.getType().isPrimitive()
                        && hasNoArgMethod(field.getType(), "getProperty")) {
                    return field;
                }
            }
        }
        return null;
    }

    /** Builds a stand-in concept whose {@code getProperty()} yields the requested number of components. */
    private static Object mockConcept(Field conceptField, int numberOfComponents) throws Exception {
        Class<?> conceptType = conceptField.getType();
        Object concept = Mockito.mock(conceptType);

        List<Object> components = new ArrayList<>();
        for (int i = 0; i < numberOfComponents; i++) {
            components.add(new Object());
        }

        Method getProperty = conceptType.getMethod("getProperty");
        Mockito.when(getProperty.invoke(concept)).thenReturn(components);
        return concept;
    }

    /** Creates the accessor under test, wired to the given concept. */
    private static ConceptDefinitionComponentAccessorR4 accessorFor(Object concept, Field conceptField)
            throws Exception {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInstance(concept)) {
                Object instance = constructor.newInstance(concept);
                try {
                    return Mockito.spy((ConceptDefinitionComponentAccessorR4) instance);
                } catch (RuntimeException spyProblem) {
                    // fall back to the mock based variant below
                }
            }
        }

        ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        conceptField.setAccessible(true);
        conceptField.set(accessor, concept);
        return accessor;
    }

    @Test
    public void testGetProperty() throws Exception {
        // --- locate the wrapped concept of the accessor ------------------------
        Field conceptField = findConceptField();
        assertNotNull("the accessor under test must wrap a concept", conceptField);

        // --- the cache hands out one shared property accessor ------------------
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IConceptPropertyComponentAccessor cachedAccessor =
                Mockito.mock(IConceptPropertyComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.any(),
                        Mockito.eq(IConceptPropertyComponentAccessor.class)))
                .thenReturn(cachedAccessor);

        // --- accessor under test -----------------------------------------------
        ConceptDefinitionComponentAccessorR4 accessor =
                accessorFor(mockConcept(conceptField, 2), conceptField);
        Mockito.doReturn(cache).when(accessor).getCache();

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        // --- every property component is mapped through the cache --------------
        assertNotNull("getProperty() must never return null", result);
        assertThat("one accessor per property component", result, hasSize(2));
        assertThat(result.get(0), sameInstance(cachedAccessor));
        assertThat(result.get(1), sameInstance(cachedAccessor));

        // --- the cache is consulted once per component -------------------------
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));

        // --- a concept without properties yields an empty list -----------------
        ConceptDefinitionComponentAccessorR4 emptyAccessor =
                accessorFor(mockConcept(conceptField, 0), conceptField);
        Mockito.doReturn(cache).when(emptyAccessor).getCache();

        ImmutableList<IConceptPropertyComponentAccessor> emptyResult = emptyAccessor.getProperty();

        assertNotNull("getProperty() must never return null", emptyResult);
        assertThat(emptyResult, empty());

        // --- no additional cache lookups happened for the empty concept --------
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IConceptPropertyComponentAccessor.class));
    }
}
