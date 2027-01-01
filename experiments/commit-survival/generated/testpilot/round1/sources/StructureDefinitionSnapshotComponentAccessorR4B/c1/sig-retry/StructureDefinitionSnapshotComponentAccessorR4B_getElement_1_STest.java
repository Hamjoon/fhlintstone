// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionSnapshotComponentAccessorR4B_getElement_1_STest {

    @Test
    public void testGetElement() throws Exception {
        // The accessor only needs the cache for (re-)using already created accessors,
        // therefore a plain mock is sufficient for this unit test.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The wrapped component type is resolved from the accessor's constructor, so that
        // this test does not depend on the (possibly relocated) component class name.
        Class<?> componentType = resolveComponentType();
        assertNotNull("unable to determine the wrapped component type", componentType);

        // Build the wrapped snapshot component with two element definitions.
        Object component = createComponent(componentType);
        assertNotNull("unable to instantiate " + componentType.getName(), component);
        setIdQuietly(component);

        int added = addElementDefinitions(component);

        StructureDefinitionSnapshotComponentAccessorR4B accessor = null; // only used for documentation
        Object accessorInstance = createAccessor(cache, component);
        assertNotNull("unable to create the accessor", accessorInstance);

        Object elements = invokeGetElement(accessorInstance);

        // The accessor must always deliver a (possibly empty) list ...
        assertThat("getElement() must not return null", elements, Matchers.notNullValue());
        assertTrue("getElement() must return a list", elements instanceof List);

        @SuppressWarnings("unchecked")
        List<IElementDefinitionAccessor> accessors = (List<IElementDefinitionAccessor>) elements;

        // ... and it must expose one accessor for every element definition of the component.
        assertThat("one accessor per element definition", accessors, Matchers.hasSize(added));

        int mirrored = countElements(component);
        if (mirrored >= 0) {
            assertThat("the list must mirror the wrapped component", accessors, Matchers.hasSize(mirrored));
        }
    }

    private static Class<?> resolveComponentType() {
        for (Constructor<?> constructor
                : StructureDefinitionSnapshotComponentAccessorR4B.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (!IAccessorCache.class.isAssignableFrom(parameterType)) {
                    return parameterType;
                }
            }
        }
        return null;
    }

    private static Object createComponent(Class<?> componentType) {
        try {
            Constructor<?> constructor = componentType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception instantiationProblem) {
            try {
                return Mockito.mock(componentType);
            } catch (Exception mockingProblem) {
                return null;
            }
        }
    }

    private static void setIdQuietly(Object component) {
        try {
            Method method = component.getClass().getMethod("setId", String.class);
            method.invoke(component, "StructureDefinition");
        } catch (Exception ignored) {
            // setting an id is optional for this test
        }
    }

    private static int addElementDefinitions(Object component) {
        Method addMethod = findAddMethod(component.getClass());
        if (addMethod == null) {
            return addViaSetter(component);
        }

        int added = 0;
        for (int index = 0; index < 2; index++) {
            ElementDefinition definition = new ElementDefinition();
            definition.setId("StructureDefinition.element" + index);
            try {
                addMethod.setAccessible(true);
                addMethod.invoke(component, definition);
                added++;
            } catch (Exception ignored) {
                break;
            }
        }
        return added;
    }

    private static Method findAddMethod(Class<?> componentType) {
        Method fallback = null;
        for (String name : new String[]{"addElement", "add", "addSnapshotElement", "addElementDefinition"}) {
            try {
                return componentType.getMethod(name, ElementDefinition.class);
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
            try {
                Method candidate = componentType.getMethod(name, Object.class);
                if (fallback == null) {
                    fallback = candidate;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
        }
        if (fallback != null) {
            return fallback;
        }
        for (Method method : componentType.getMethods()) {
            if (method.getName().startsWith("add")
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(ElementDefinition.class)) {
                return method;
            }
        }
        return null;
    }

    private static int addViaSetter(Object component) {
        List<ElementDefinition> definitions = new ArrayList<ElementDefinition>();
        definitions.add(new ElementDefinition().setId("StructureDefinition.element0"));
        definitions.add(new ElementDefinition().setId("StructureDefinition.element1"));

        for (String name : new String[]{"setElement", "setElements", "setSnapshot", "setValue"}) {
            for (Class<?> parameterType : new Class<?>[]{Collection.class, List.class}) {
                try {
                    Method method = component.getClass().getMethod(name, parameterType);
                    method.invoke(component, definitions);
                    return definitions.size();
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }
        }
        return 0;
    }

    private static Object createAccessor(IAccessorCache cache, Object component) throws Exception {
        for (Constructor<?> constructor
                : StructureDefinitionSnapshotComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int index = 0; index < parameterTypes.length; index++) {
                if (IAccessorCache.class.isAssignableFrom(parameterTypes[index])) {
                    arguments[index] = cache;
                } else if (parameterTypes[index].isInstance(component)) {
                    arguments[index] = component;
                } else {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            }
        }
        throw new IllegalStateException("No suitable constructor found for "
                + StructureDefinitionSnapshotComponentAccessorR4B.class.getName());
    }

    private static Object invokeGetElement(Object accessor) throws Exception {
        Method method = accessor.getClass().getMethod("getElement");
        method.setAccessible(true);
        return method.invoke(accessor);
    }

    private static int countElements(Object component) {
        if (component instanceof Collection) {
            return ((Collection<?>) component).size();
        }
        for (String name : new String[]{"getElement", "getElements", "getSnapshot", "getValue"}) {
            try {
                Method method = component.getClass().getMethod(name);
                Object result = method.invoke(component);
                if (result instanceof Collection) {
                    return ((Collection<?>) result).size();
                }
            } catch (Exception ignored) {
                // not readable - ignore
            }
        }
        return -1;
    }
}
