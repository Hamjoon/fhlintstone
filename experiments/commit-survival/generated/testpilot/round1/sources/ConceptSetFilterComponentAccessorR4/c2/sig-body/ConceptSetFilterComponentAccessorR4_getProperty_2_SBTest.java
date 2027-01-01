// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

/**
 * Verifies {@link ConceptSetFilterComponentAccessorR4#getProperty()}:
 * <ul>
 *     <li>filter.hasProperty() == true  =&gt; Optional.of(filter.getProperty())</li>
 *     <li>filter.hasProperty() == false =&gt; Optional.empty()</li>
 * </ul>
 */
public class ConceptSetFilterComponentAccessorR4_getProperty_2_SBTest {

    private static final String FILTER_PROPERTY =
            "http://fhlintstone.de/fhir/ConceptMap/concept-set-filter#property";

    @Test
    public void testGetProperty() throws Exception {
        ConceptSetFilterComponentAccessorR4 accessor = newAccessor();
        Object filter = resolveFilterComponent(accessor);
        assertNotNull("The accessor must keep a reference to the concept set filter component", filter);

        // 1) the filter carries a property -> the property is wrapped into an Optional
        stubCall(filter, "hasProperty", true);
        stubCall(filter, "getProperty", FILTER_PROPERTY);

        Optional<String> property = accessor.getProperty();

        assertNotNull("getProperty() must never return null", property);
        assertTrue("A filter that has a property must return a present Optional", property.isPresent());
        assertEquals("getProperty() must delegate to the filter component", FILTER_PROPERTY, property.get());

        // 2) the filter carries no property -> an empty Optional is returned
        stubCall(filter, "hasProperty", false);

        Optional<String> withoutProperty = accessor.getProperty();

        assertNotNull("getProperty() must never return null", withoutProperty);
        assertFalse("A filter without a property must return an empty Optional",
                withoutProperty.isPresent());
    }

    /**
     * Builds the accessor under test. Every constructor argument is replaced by a mock, so the
     * concrete type of the wrapped filter component does not have to be known by this test.
     */
    private static ConceptSetFilterComponentAccessorR4 newAccessor() {
        for (Constructor<?> constructor : ConceptSetFilterComponentAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean mockable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isPrimitive()) {
                    mockable = false;
                    break;
                }
                arguments[i] = Mockito.mock(parameterTypes[i]);
            }
            if (!mockable) {
                continue;
            }
            try {
                return (ConceptSetFilterComponentAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException ignored) {
                // try the next declared constructor
            }
        }
        // Fallback: create the instance without executing any constructor at all.
        return Mockito.mock(ConceptSetFilterComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
    }

    /** Returns the (mocked) filter component that is held by the accessor, injecting one if necessary. */
    private static Object resolveFilterComponent(Object accessor) throws Exception {
        Field field = findFilterField(accessor);
        if (field == null || field.getType().isPrimitive()) {
            return null;
        }
        field.setAccessible(true);
        Object filter = field.get(accessor);
        if (filter == null) {
            filter = Mockito.mock(field.getType());
            field.set(accessor, filter);
        }
        return filter;
    }

    /** Looks for the field holding the filter component ("filter"), falling back to the first object field. */
    private static Field findFilterField(Object accessor) {
        Field fallback = null;
        for (Class<?> type = accessor.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getName().toLowerCase().contains("filter")) {
                    return field;
                }
                if (fallback == null && !isSimpleValue(field.getType())) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static boolean isSimpleValue(Class<?> type) {
        return type.isPrimitive()
                || type.isArray()
                || Number.class.isAssignableFrom(type)
                || CharSequence.class.isAssignableFrom(type)
                || Boolean.class.equals(type)
                || type.isEnum();
    }

    /** Stubs a no-argument method of the given mock, e.g. filter.hasProperty() or filter.getProperty(). */
    private static void stubCall(Object mock, String methodName, Object returnValue) throws Exception {
        Mockito.doReturn(returnValue).when(mock);
        Method method = findNoArgMethod(mock.getClass(), methodName);
        method.invoke(mock);
    }

    private static Method findNoArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // keep searching in the super classes
            }
        }
        throw new NoSuchMethodException(name + "() is not declared on " + type.getName());
    }
}
