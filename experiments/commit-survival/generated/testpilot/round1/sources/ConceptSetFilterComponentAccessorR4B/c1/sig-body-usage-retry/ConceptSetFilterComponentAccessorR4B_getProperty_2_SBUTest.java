// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class ConceptSetFilterComponentAccessorR4B_getProperty_2_SBUTest {

    private static final String EXPECTED_PROPERTY = "path/to/concept";

    @Test
    public void testGetProperty() throws Exception {
        // the accessor delegates to the wrapped filter component stored in its "filter" field
        Class<?> filterType = resolveFilterType(ConceptSetFilterComponentAccessorR4B.class);
        assertNotNull("the accessor has to wrap a component offering hasProperty()/getProperty()", filterType);

        // behaviour of the wrapped component - controllable through the answer below
        final AtomicBoolean hasProperty = new AtomicBoolean(Boolean.TRUE);
        final AtomicReference<Object> propertyValue = new AtomicReference<Object>(EXPECTED_PROPERTY);

        Answer<Object> filterBehaviour = invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("hasProperty".equals(methodName)) {
                return hasProperty.get();
            }
            if ("getProperty".equals(methodName)) {
                return propertyValue.get();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        };

        Object filter = Mockito.mock(filterType, filterBehaviour);
        assertNotNull(filter);

        // --- case 1: the wrapped component carries a property -> the value is exposed ---
        ConceptSetFilterComponentAccessorR4B accessor = accessorWrapping(filter);
        assertNotNull(accessor);

        Optional<String> result = accessor.getProperty();
        assertNotNull("getProperty() must never return null", result);
        assertTrue("a present property must be reported", result.isPresent());
        assertThat(result.get(), Matchers.is(EXPECTED_PROPERTY));

        // --- case 2: the wrapped component has no property -> empty optional ---
        hasProperty.set(Boolean.FALSE);
        propertyValue.set(null);

        Optional<String> emptyResult = accessor.getProperty();
        assertNotNull("getProperty() must never return null", emptyResult);
        assertFalse("an absent property must lead to an empty optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Optional.<String>empty()));

        // --- case 3: no wrapped component at all ---
        // The accessor dereferences its wrapped component directly, so a missing component is
        // either reported as an empty Optional or surfaces as a NullPointerException.
        // In both cases the accessor must not invent a value.
        ConceptSetFilterComponentAccessorR4B bareAccessor = accessorWithoutComponent();
        try {
            Optional<String> withoutComponent = bareAccessor.getProperty();
            assertNotNull("getProperty() must never return null", withoutComponent);
            assertFalse("a missing component must not fabricate a value", withoutComponent.isPresent());
        } catch (NullPointerException missingComponent) {
            // documented behaviour of the current implementation:
            // the wrapped component is dereferenced without a null guard
        }
    }

    /**
     * Provides the wrapped component to the accessor - first by injecting it into the field
     * holding it, afterwards by using a matching constructor if one exists.
     */
    private static ConceptSetFilterComponentAccessorR4B accessorWrapping(Object filter) throws Exception {
        Field filterField = resolveFilterField(ConceptSetFilterComponentAccessorR4B.class);
        if (filterField != null) {
            try {
                filterField.setAccessible(true);
                ConceptSetFilterComponentAccessorR4B accessor =
                        Mockito.mock(ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
                filterField.set(accessor, filter);
                return accessor;
            } catch (RuntimeException | ReflectiveOperationException ignored) {
                // fall back to constructor injection below
            }
        }

        for (Constructor<?> constructor : ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInstance(filter)) {
                constructor.setAccessible(true);
                return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(filter);
            }
        }

        throw new IllegalStateException("unable to provide the wrapped component to the accessor");
    }

    /**
     * An accessor instance that holds no wrapped component at all.
     */
    private static ConceptSetFilterComponentAccessorR4B accessorWithoutComponent() {
        return Mockito.mock(ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Resolves the type of the field holding the wrapped filter component.
     */
    private static Class<?> resolveFilterType(Class<?> type) {
        Field field = resolveFilterField(type);
        return field == null ? null : field.getType();
    }

    /**
     * Locates the field holding the wrapped filter component (preferring the one named "filter").
     */
    private static Field resolveFilterField(Class<?> type) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if ("filter".equals(field.getName()) && isCandidate(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        current = type;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (isCandidate(field.getType())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * A candidate is a complex type offering the hasProperty()/getProperty() contract.
     */
    private static boolean isCandidate(Class<?> candidate) {
        if (candidate == null
                || candidate.isPrimitive()
                || candidate.isArray()
                || candidate.isEnum()
                || String.class.equals(candidate)
                || CharSequence.class.isAssignableFrom(candidate)
                || Number.class.isAssignableFrom(candidate)
                || Boolean.class.equals(candidate)
                || Character.class.equals(candidate)) {
            return false;
        }
        try {
            candidate.getMethod("hasProperty");
            candidate.getMethod("getProperty");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
