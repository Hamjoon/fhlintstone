// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link TopLevelClass#addNestedClass(INestedClass)}.
 *
 * <p>{@code TopLevelClass} does not provide a no-args constructor (it requires a
 * {@code TopLevelClassBuilder}), therefore the instance used by this test is created
 * reflectively. Several strategies are tried until one delivers a fully initialised
 * instance whose nested class list works.</p>
 */
public class TopLevelClass_addNestedClass_2_SBDTest {

    private static final String NESTED_CLASS_LIST = "nestedClassList";

    @Test
    public void testAddNestedClass() throws Exception {
        final TopLevelClass target = createTarget();
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);

        target.addNestedClass(nestedClass);

        // Read the internal collection that holds the nested classes.
        final Field field = TopLevelClass.class.getDeclaredField(NESTED_CLASS_LIST);
        field.setAccessible(true);
        final Object storedValue = field.get(target);

        assertNotNull("The nested class list must be initialised", storedValue);
        assertTrue("The nested class list must be a List", storedValue instanceof List);

        @SuppressWarnings("unchecked")
        final List<INestedClass> nestedClasses = (List<INestedClass>) storedValue;

        assertThat(nestedClasses, Matchers.<INestedClass>contains(nestedClass));
        assertEquals(1, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));

        // Adding a second nested class appends it behind the first one.
        final INestedClass secondNestedClass = Mockito.mock(INestedClass.class);
        target.addNestedClass(secondNestedClass);

        assertThat(nestedClasses, Matchers.contains(nestedClass, secondNestedClass));
        assertEquals(2, nestedClasses.size());
    }

    // ------------------------------------------------------------------
    // instance creation helpers
    // ------------------------------------------------------------------

    private interface InstanceFactory {
        TopLevelClass create();
    }

    private static TopLevelClass createTarget() throws Exception {
        final InstanceFactory[] factories = new InstanceFactory[]{
                new InstanceFactory() {
                    @Override
                    public TopLevelClass create() {
                        return viaNoArgsConstructor();
                    }
                },
                new InstanceFactory() {
                    @Override
                    public TopLevelClass create() {
                        return viaStaticFactoryMethod();
                    }
                },
                new InstanceFactory() {
                    @Override
                    public TopLevelClass create() {
                        return viaBuilderOfConstructorParameter();
                    }
                },
                new InstanceFactory() {
                    @Override
                    public TopLevelClass create() {
                        return viaMockedBuilder();
                    }
                },
                new InstanceFactory() {
                    @Override
                    public TopLevelClass create() {
                        return viaBypassedConstructor();
                    }
                }
        };

        for (final InstanceFactory factory : factories) {
            final TopLevelClass candidate = factory.create();
            if (isUsable(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException("Could not create an initialisable TopLevelClass instance.");
    }

    private static TopLevelClass viaNoArgsConstructor() {
        try {
            final Constructor<TopLevelClass> constructor = TopLevelClass.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static TopLevelClass viaStaticFactoryMethod() {
        for (final Method method : TopLevelClass.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 0) {
                continue;
            }
            final String name = method.getName().toLowerCase();
            if (!name.contains("builder") && !name.contains("factory") && !name.startsWith("create")) {
                continue;
            }
            try {
                method.setAccessible(true);
                final TopLevelClass instance = materialise(method.invoke(null));
                if (instance != null) {
                    return instance;
                }
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static TopLevelClass viaBuilderOfConstructorParameter() {
        for (final Constructor<?> constructor : TopLevelClass.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 1) {
                continue;
            }
            final Class<?> builderType = concreteBuilderType(parameterTypes[0]);
            if (builderType == null) {
                continue;
            }
            try {
                final Constructor<?> builderConstructor = builderType.getDeclaredConstructor();
                builderConstructor.setAccessible(true);
                final TopLevelClass instance = materialise(builderConstructor.newInstance());
                if (instance != null) {
                    return instance;
                }
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static TopLevelClass viaMockedBuilder() {
        for (final Constructor<?> constructor : TopLevelClass.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length != 1) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                final Object builder = Mockito.mock(parameterTypes[0]);
                return (TopLevelClass) constructor.newInstance(builder);
            } catch (final Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static TopLevelClass viaBypassedConstructor() {
        try {
            final TopLevelClass target = Mockito.mock(TopLevelClass.class, Mockito.CALLS_REAL_METHODS);
            final Field field = TopLevelClass.class.getDeclaredField(NESTED_CLASS_LIST);
            field.setAccessible(true);
            field.set(target, new ArrayList<INestedClass>());
            return target;
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private static Class<?> concreteBuilderType(final Class<?> builderType) {
        if (!builderType.isInterface() && !Modifier.isAbstract(builderType.getModifiers())) {
            return builderType;
        }
        for (final Class<?> nestedClass : TopLevelClass.class.getDeclaredClasses()) {
            if (builderType.isAssignableFrom(nestedClass) && !nestedClass.isInterface()
                    && !Modifier.isAbstract(nestedClass.getModifiers())) {
                return nestedClass;
            }
        }
        return null;
    }

    private static TopLevelClass materialise(final Object candidate) {
        if (candidate instanceof TopLevelClass) {
            return (TopLevelClass) candidate;
        }
        if (candidate == null) {
            return null;
        }

        Method buildMethod = null;
        for (final Method method : candidate.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0
                    || !TopLevelClass.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            if ("build".equalsIgnoreCase(method.getName())) {
                buildMethod = method;
                break;
            }
            if (buildMethod == null) {
                buildMethod = method;
            }
        }
        if (buildMethod == null) {
            return null;
        }

        try {
            buildMethod.setAccessible(true);
            final Object result = buildMethod.invoke(candidate);
            return result instanceof TopLevelClass ? (TopLevelClass) result : null;
        } catch (final Throwable ignored) {
            return null;
        }
    }

    /**
     * Checks that the nested class list of the given instance is initialised and usable.
     * The probe element is removed afterwards so that the instance stays pristine.
     */
    private static boolean isUsable(final TopLevelClass candidate) {
        if (candidate == null) {
            return false;
        }
        try {
            final INestedClass probe = Mockito.mock(INestedClass.class);
            candidate.addNestedClass(probe);

            final Field field = TopLevelClass.class.getDeclaredField(NESTED_CLASS_LIST);
            field.setAccessible(true);
            final Object value = field.get(candidate);
            if (!(value instanceof List)) {
                return false;
            }

            @SuppressWarnings("unchecked")
            final List<Object> nestedClasses = (List<Object>) value;
            if (!nestedClasses.contains(probe)) {
                return false;
            }

            nestedClasses.remove(probe);
            return nestedClasses.isEmpty();
        } catch (final Throwable ignored) {
            return false;
        }
    }
}
