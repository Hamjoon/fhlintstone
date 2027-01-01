// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@code de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4#getElement()}.
 *
 * <p>The snapshot/element types of the FHIR model are resolved reflectively so that the test does not
 * depend on the exact names of the nested model classes (they differ between the model flavours).</p>
 */
public class StructureDefinitionSnapshotComponentAccessorR4_getElement_1_STest {

    @Test
    public void testGetElement() throws Exception {
        // given - a snapshot component that holds two element definitions
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("TestProfile");
        structureDefinition.setUrl("http://example.org/StructureDefinition/test-profile");
        structureDefinition.setType("Patient");

        Object snapshotComponent = resolveSnapshotComponent(structureDefinition);
        assertNotNull("the snapshot component of the model could not be resolved", snapshotComponent);

        Object rawElements = invoke(snapshotComponent, "getElement");
        assertTrue("the snapshot component must expose its elements as a list", rawElements instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> snapshotElements = (List<Object>) rawElements;

        appendElementDefinitions(snapshotComponent, snapshotElements);
        assignSnapshot(structureDefinition, snapshotComponent);

        // the cache is only used to hand out the child accessors - deep stubs keep it usable
        IAccessorCache accessorCache = mock(IAccessorCache.class, RETURNS_DEEP_STUBS);

        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                createAccessor(structureDefinition, snapshotComponent, accessorCache);

        // when
        Object result = accessor.getElement();

        // then
        assertNotNull("getElement() must not return null", result);
        assertTrue("getElement() must return a list of element accessors", result instanceof List);

        List<?> elements = (List<?>) result;
        assertEquals("every snapshot element has to be exposed",
                snapshotElements.size(), elements.size());
        for (Object element : elements) {
            assertNotNull("no null element accessors are expected", element);
        }
    }

    // ------------------------------------------------------------------
    // model helpers (name independent)
    // ------------------------------------------------------------------

    private static Object resolveSnapshotComponent(StructureDefinition structureDefinition) {
        Object snapshot = invoke(structureDefinition, "getSnapshot");
        if (snapshot != null) {
            return snapshot;
        }
        for (Class<?> candidate : nestedCandidates("snapshot")) {
            Object instance = newInstance(candidate);
            if (instance != null) {
                return instance;
            }
        }
        return null;
    }

    private static void appendElementDefinitions(Object snapshotComponent, List<Object> elements) {
        Class<?> elementType = resolveElementType(snapshotComponent);
        if (elementType == null) {
            return;
        }
        String[][] definitions = {
                {"Element", "Element"},
                {"Element.id", "Element.id"}
        };
        for (String[] definition : definitions) {
            Object element = newInstance(elementType);
            if (element == null) {
                return;
            }
            invoke(element, "setId", definition[0]);
            invoke(element, "setPath", definition[1]);
            try {
                elements.add(element);
            } catch (RuntimeException ignored) {
                // the resolved type does not fit the list - keep the snapshot as it is
                return;
            }
        }
    }

    private static Class<?> resolveElementType(Object snapshotComponent) {
        for (Method method : snapshotComponent.getClass().getMethods()) {
            if (!"getElement".equals(method.getName()) || method.getParameterTypes().length != 0) {
                continue;
            }
            Type returnType = method.getGenericReturnType();
            if (returnType instanceof ParameterizedType) {
                Type argument = ((ParameterizedType) returnType).getActualTypeArguments()[0];
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
        }
        for (Class<?> candidate : nestedCandidates("element")) {
            String simpleName = candidate.getSimpleName().toLowerCase();
            if (!simpleName.contains("snapshot") && !simpleName.contains("differential")) {
                return candidate;
            }
        }
        return null;
    }

    private static void assignSnapshot(StructureDefinition structureDefinition, Object snapshotComponent) {
        for (Method method : structureDefinition.getClass().getMethods()) {
            if ("setSnapshot".equals(method.getName())
                    && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0].isInstance(snapshotComponent)) {
                try {
                    method.invoke(structureDefinition, snapshotComponent);
                } catch (Exception ignored) {
                    // the snapshot is already reachable through the resource
                }
                return;
            }
        }
    }

    private static List<Class<?>> nestedCandidates(String fragment) {
        List<Class<?>> candidates = new ArrayList<Class<?>>();
        for (Class<?> nested : StructureDefinition.class.getDeclaredClasses()) {
            if (nested.getSimpleName().toLowerCase().contains(fragment)
                    && !Modifier.isAbstract(nested.getModifiers())) {
                candidates.add(nested);
            }
        }
        return candidates;
    }

    private static Object newInstance(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    private static Object invoke(Object target, String methodName, Object... arguments) {
        if (target == null) {
            return null;
        }
        Method method = findMethod(target.getClass(), methodName, arguments.length);
        if (method == null) {
            return null;
        }
        try {
            method.setAccessible(true);
            return method.invoke(target, arguments);
        } catch (Exception e) {
            return null;
        }
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                return method;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // instantiation of the class under test
    // ------------------------------------------------------------------

    /**
     * Builds the accessor under test from the given collaborators, no matter which
     * combination/order of them its constructor expects.
     */
    private static StructureDefinitionSnapshotComponentAccessorR4 createAccessor(Object... candidates) throws Exception {
        Constructor<?> best = null;
        Object[] bestArguments = null;

        for (Constructor<?> constructor : StructureDefinitionSnapshotComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                Object candidate = null;
                for (Object option : candidates) {
                    if (option != null && parameterTypes[i].isInstance(option)) {
                        candidate = option;
                        break;
                    }
                }
                if (candidate == null) {
                    resolvable = false;
                } else {
                    arguments[i] = candidate;
                }
            }
            if (resolvable && (best == null || parameterTypes.length > best.getParameterTypes().length)) {
                best = constructor;
                bestArguments = arguments;
            }
        }

        if (best == null) {
            throw new IllegalStateException("Unable to instantiate "
                    + StructureDefinitionSnapshotComponentAccessorR4.class.getName());
        }

        best.setAccessible(true);
        return (StructureDefinitionSnapshotComponentAccessorR4) best.newInstance(bestArguments);
    }
}
