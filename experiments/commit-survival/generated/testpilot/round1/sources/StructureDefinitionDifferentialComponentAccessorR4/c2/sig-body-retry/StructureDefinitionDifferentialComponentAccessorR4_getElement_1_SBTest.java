// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;

import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_SBTest {

    @Test
    public void testGetElement() throws Exception {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        IElementDefinitionAccessor firstNameElement = Mockito.mock(IElementDefinitionAccessor.class);
        IElementDefinitionAccessor secondNameElement = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(ElementDefinition.class), Mockito.eq(IElementDefinitionAccessor.class)))
                .thenReturn(firstNameElement, secondNameElement);

        // NOTE: the R4 model has no StructureDefinition.Differential inner class - the
        // differential of a StructureDefinition is modelled as an ElementDefinition.
        ElementDefinition differentialComponent = new ElementDefinition();
        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                createAccessor(differentialComponent, cache);

        // A differential without any element definition must yield an empty (immutable) list.
        List<IElementDefinitionAccessor> withoutElements = accessor.getElement();
        assertNotNull(withoutElements);
        assertThat(withoutElements, Matchers.hasSize(0));
        assertTrue(withoutElements.isEmpty());

        // As soon as the differential carries element definitions, every element is mapped
        // through the accessor cache into an IElementDefinitionAccessor.
        addElementDefinition(differentialComponent, newElementDefinition("Patient.name"));
        addElementDefinition(differentialComponent, newElementDefinition("Patient.gender"));

        List<IElementDefinitionAccessor> withElements = accessor.getElement();
        assertNotNull(withElements);
        assertThat(withElements, Matchers.hasSize(2));
        assertThat(withElements.get(0), Matchers.notNullValue());
        assertThat(withElements.get(1), Matchers.notNullValue());
    }

    private static ElementDefinition newElementDefinition(String path) {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath(path);
        return elementDefinition;
    }

    /**
     * Adds a child element definition to the differential component without depending on the
     * exact builder method exposed by the model (either an addElement(..) method or the
     * mutable list returned by getElement()).
     */
    @SuppressWarnings("unchecked")
    private static void addElementDefinition(ElementDefinition differential, ElementDefinition child) throws Exception {
        for (Method method : differential.getClass().getMethods()) {
            if (!"addElement".equals(method.getName()) || method.getParameterTypes().length != 1) {
                continue;
            }
            try {
                method.invoke(differential, child);
                return;
            } catch (IllegalArgumentException ignored) {
                // this overload does not accept the given element, try the next candidate
            }
        }

        Object children = differential.getClass().getMethod("getElement").invoke(differential);
        if (children instanceof Collection) {
            ((Collection<Object>) children).add(child);
            return;
        }

        throw new IllegalStateException("Unable to add element definitions to "
                + differential.getClass().getName());
    }

    /**
     * Creates the accessor under test independently of the exact argument order of its
     * constructor (component/cache in any order, or component only).
     */
    private static StructureDefinitionDifferentialComponentAccessorR4 createAccessor(
            ElementDefinition component, IAccessorCache cache) throws Exception {
        Class<?> accessorType = StructureDefinitionDifferentialComponentAccessorR4.class;
        Constructor<?> singleArgumentConstructor = null;

        for (Constructor<?> constructor : accessorType.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2) {
                boolean cacheFirst = parameterTypes[0] == IAccessorCache.class
                        && parameterTypes[1].isInstance(component);
                boolean componentFirst = parameterTypes[0].isInstance(component)
                        && parameterTypes[1] == IAccessorCache.class;
                if (cacheFirst || componentFirst) {
                    constructor.setAccessible(true);
                    Object[] arguments = cacheFirst
                            ? new Object[] { cache, component }
                            : new Object[] { component, cache };
                    return (StructureDefinitionDifferentialComponentAccessorR4) constructor.newInstance(arguments);
                }
            } else if (parameterTypes.length == 1 && parameterTypes[0].isInstance(component)) {
                singleArgumentConstructor = constructor;
            }
        }

        if (singleArgumentConstructor != null) {
            singleArgumentConstructor.setAccessible(true);
            return (StructureDefinitionDifferentialComponentAccessorR4) singleArgumentConstructor.newInstance(component);
        }

        throw new IllegalStateException("Unable to instantiate " + accessorType.getName());
    }
}
