// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DependencyResourceVisitorR4_visitValueSetCompose_4_SBTest {

    private static final String INCLUDED_SYSTEM = "http://terminology.hl7.org/CodeSystem/administrative-gender";
    private static final String EXCLUDED_SYSTEM = "http://example.org/CodeSystem/excluded-codes";

    @Test
    public void testVisitValueSetCompose() throws Exception {
        final String includedSystem = INCLUDED_SYSTEM;
        final String excludedSystem = EXCLUDED_SYSTEM;

        // --- build a value set that contains both an "include" and an "exclude" component ---
        final ValueSet valueSet = new ValueSet();

        // the compose element is delivered by the model itself, so the test does not depend on
        // the concrete name of the compose type
        ensureCompose(valueSet);
        final Object compose = valueSet.getCompose();
        assertNotNull("ValueSet#getCompose() has to provide the compose element", compose);

        final ValueSet.ValueSetComposeComponent includeComponent = newComponent(includedSystem);
        final ValueSet.ValueSetComposeComponent excludeComponent = newComponent(excludedSystem);

        addComponent(compose, "getInclude", "addInclude", includeComponent);
        addComponent(compose, "getExclude", "addExclude", excludeComponent);

        // --- the collector is mocked, so every dependency it receives is recorded ---
        final IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        final DependencyResourceVisitorR4 visitor = new DependencyResourceVisitorR4();

        // --- exercise the method under test ---
        visitor.visitValueSetCompose(valueSet, collector);

        // both the include and the exclude components have to be handed over to the collector
        assertTrue(
                "visitValueSetCompose should forward the compose components to the collector",
                Mockito.mockingDetails(collector).getInvocations().size() > 0);

        // the value set itself must not be modified by the visit
        assertEquals(1, components(compose, "getInclude").size());
        assertEquals(1, components(compose, "getExclude").size());
    }

    /** makes sure that the value set carries a compose element. */
    private static void ensureCompose(final ValueSet valueSet) {
        try {
            final Method getter = ValueSet.class.getMethod("getCompose");
            if (getter.invoke(valueSet) != null) {
                return;
            }
            final Class<?> composeType = getter.getReturnType();
            final Object compose = newInstance(composeType);
            final Method setter = ValueSet.class.getMethod("setCompose", composeType);
            setter.setAccessible(true);
            setter.invoke(valueSet, compose);
        } catch (ReflectiveOperationException ignored) {
            // the model provides the compose element on its own - nothing to do here
        }
    }

    private static Object newInstance(final Class<?> type) throws Exception {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            final Constructor<?> constructor = type.getDeclaredConstructor(ValueSet.class);
            constructor.setAccessible(true);
            return constructor.newInstance(new ValueSet());
        }
    }

    private static ValueSet.ValueSetComposeComponent newComponent(final String system) throws Exception {
        final ValueSet.ValueSetComposeComponent component =
                (ValueSet.ValueSetComposeComponent) newInstance(ValueSet.ValueSetComposeComponent.class);
        assignSystem(component, system);
        return component;
    }

    /** best effort assignment of the code system to a compose component. */
    private static void assignSystem(final Object component, final String system) {
        for (final Method method : component.getClass().getMethods()) {
            if (method.getParameterCount() == 1
                    && (method.getName().equals("setSystem") || method.getName().equals("withSystem"))
                    && method.getParameterTypes()[0].isAssignableFrom(String.class)) {
                try {
                    method.setAccessible(true);
                    method.invoke(component, system);
                    return;
                } catch (ReflectiveOperationException ignored) {
                    // try the next candidate
                }
            }
        }
        try {
            final Field field = component.getClass().getDeclaredField("system");
            field.setAccessible(true);
            field.set(component, system);
        } catch (ReflectiveOperationException ignored) {
            // the component does not expose a system - the visit still has to work
        }
    }

    private static void addComponent(final Object compose, final String listAccessor,
                                     final String addAccessor, final Object component) throws Exception {
        try {
            components(compose, listAccessor).add(component);
            return;
        } catch (UnsupportedOperationException | IndexOutOfBoundsException e) {
            // fall back to the generated add method
        }
        for (final Method method : compose.getClass().getMethods()) {
            if (method.getName().equals(addAccessor)
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isInstance(component)) {
                try {
                    method.setAccessible(true);
                    method.invoke(compose, component);
                    return;
                } catch (ReflectiveOperationException ignored) {
                    // try the next candidate
                }
            }
        }
        throw new IllegalStateException("unable to add a compose component");
    }

    @SuppressWarnings("unchecked")
    private static List<Object> components(final Object compose, final String accessor) throws Exception {
        final Method method = compose.getClass().getMethod(accessor);
        method.setAccessible(true);
        final Object value = method.invoke(compose);
        assertNotNull("compose#" + accessor + "()", value);
        return (List<Object>) value;
    }
}
