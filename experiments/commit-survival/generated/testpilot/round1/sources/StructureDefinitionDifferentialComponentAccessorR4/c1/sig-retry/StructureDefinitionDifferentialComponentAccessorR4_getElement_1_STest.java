// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4
// public ImmutableList<IElementDefinitionAccessor> getElement()
public class StructureDefinitionDifferentialComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() throws Exception {
        // given a StructureDefinition whose differential carries two element definitions
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("StructureDefinition/accessor-test");
        structureDefinition.setName("AccessorTest");
        structureDefinition.setType("Patient");
        structureDefinition.setAbstract(false);
        structureDefinition.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/Resource");

        // the concrete differential component type is taken from the accessor under test,
        // so the test does not depend on the (internally named) component class
        Constructor<?> accessorConstructor = findAccessorConstructor();
        Class<?> differentialType = differentialTypeOf(accessorConstructor);

        Object differential = createDifferential(structureDefinition, differentialType);
        addElement(differential, newElement("ElementDefinition-0", "AccessionNumber"));
        addElement(differential, newElement("ElementDefinition-1", "AccessionNumber.comment"));
        attachDifferential(structureDefinition, differentialType, differential);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                (StructureDefinitionDifferentialComponentAccessorR4)
                        instantiate(accessorConstructor, differential, cache);

        // when
        @SuppressWarnings("unchecked")
        List<IElementDefinitionAccessor> elements =
                (List<IElementDefinitionAccessor>) accessor.getElement();

        // then one accessor is delivered for every element of the differential, in order
        assertNotNull("getElement() must not return null", elements);
        assertThat("one accessor per differential element", elements, Matchers.hasSize(2));
        assertThat("first element accessor is created", elements.get(0), Matchers.notNullValue());
        assertThat("second element accessor is created", elements.get(1), Matchers.notNullValue());
        assertThat("the accessors are distinct instances",
                elements.get(0), Matchers.not(Matchers.<IElementDefinitionAccessor>sameInstance(elements.get(1))));

        // the result is an immutable list, therefore it cannot be modified
        try {
            elements.add(Mockito.mock(IElementDefinitionAccessor.class));
            fail("getElement() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected: the immutable list rejects modification
        }

        // repeated invocations keep delivering the same content
        assertThat("getElement() is repeatable", accessor.getElement(), Matchers.hasSize(2));
    }

    private static ElementDefinition newElement(String id, String path) {
        ElementDefinition element = new ElementDefinition();
        element.setId(id);
        element.setPath(path);
        return element;
    }

    private static Constructor<?> findAccessorConstructor() {
        for (Constructor<?> candidate : StructureDefinitionDifferentialComponentAccessorR4.class.getDeclaredConstructors()) {
            boolean hasCache = false;
            boolean hasComponent = false;
            for (Class<?> parameter : candidate.getParameterTypes()) {
                if (parameter == IAccessorCache.class) {
                    hasCache = true;
                } else if (!parameter.isPrimitive()) {
                    hasComponent = true;
                }
            }
            if (hasCache && hasComponent) {
                return candidate;
            }
        }
        fail("no (differential component, cache) constructor found");
        return null;
    }

    private static Class<?> differentialTypeOf(Constructor<?> constructor) {
        for (Class<?> parameter : constructor.getParameterTypes()) {
            if (parameter != IAccessorCache.class && !parameter.isPrimitive()) {
                return parameter;
            }
        }
        throw new IllegalStateException("no differential component parameter found");
    }

    private static Object createDifferential(StructureDefinition structureDefinition, Class<?> differentialType) throws Exception {
        try {
            Object existing = structureDefinition.getClass().getMethod("getDifferential").invoke(structureDefinition);
            if (differentialType.isInstance(existing)) {
                return existing;
            }
        } catch (Exception ignored) {
            // no differential available yet, one is created below
        }

        try {
            Constructor<?> constructor = differentialType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException ignored) {
            // fall back to the remaining constructors
        }

        for (Constructor<?> constructor : differentialType.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameters = constructor.getParameterTypes();
            Object[] arguments = new Object[parameters.length];
            for (int i = 0; i < parameters.length; i++) {
                arguments[i] = defaultValue(parameters[i]);
            }
            try {
                return constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next constructor
            }
        }
        fail("unable to create an instance of " + differentialType.getName());
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return Boolean.FALSE;
        if (type == char.class) return (char) 0;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        return (double) 0;
    }

    private static void addElement(Object differential, ElementDefinition element) throws Exception {
        Method adder = findAdder(differential.getClass());
        if (adder != null) {
            adder.invoke(differential, element);
            return;
        }
        List<Object> list = elementList(differential);
        assertNotNull("the differential component must expose its elements", list);
        list.add(element);
    }

    private static Method findAdder(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1) {
                continue;
            }
            if (!parameters[0].isAssignableFrom(ElementDefinition.class)) {
                continue;
            }
            if (!method.getName().toLowerCase().startsWith("add")) {
                continue;
            }
            return method;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> elementList(Object differential) throws Exception {
        for (Method method : differential.getClass().getMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!List.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            Object value = method.invoke(differential);
            if (value instanceof List) {
                return (List<Object>) value;
            }
        }
        return null;
    }

    private static void attachDifferential(StructureDefinition structureDefinition, Class<?> differentialType, Object differential) {
        for (Method method : structureDefinition.getClass().getMethods()) {
            if (!"setDifferential".equals(method.getName())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || !parameters[0].isInstance(differential)) {
                continue;
            }
            try {
                method.invoke(structureDefinition, differential);
                return;
            } catch (Exception ignored) {
                // the differential is handed to the accessor directly anyway
            }
        }
    }

    private static Object instantiate(Constructor<?> constructor, Object differential, IAccessorCache cache) throws Exception {
        constructor.setAccessible(true);
        Class<?>[] parameters = constructor.getParameterTypes();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = (parameters[i] == IAccessorCache.class) ? cache : differential;
        }
        return constructor.newInstance(arguments);
    }
}
