// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public void addNestedClass(INestedClass nestedClass)
// public void addNestedClass(INestedClass nestedClass) {
//         this.nestedClassList.add(nestedClass);
//     }
public class TopLevelClass_addNestedClass_2_SBTest {

    @Test
    public void testAddNestedClass() throws Exception {
        // TopLevelClass has no no-arg constructor (only a builder based one),
        // therefore the instance is created through the generated builder.
        final TopLevelClass topLevelClass = newTopLevelClass();
        final INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        final INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        // Access the internal collection that addNestedClass(...) writes into.
        final Field nestedClassListField = findNestedClassListField();
        assertThat(nestedClassListField, Matchers.notNullValue());
        nestedClassListField.setAccessible(true);
        final Object storedValue = nestedClassListField.get(topLevelClass);
        assertThat(storedValue, Matchers.instanceOf(Collection.class));

        @SuppressWarnings("unchecked")
        final Collection<Object> nestedClasses = (Collection<Object>) storedValue;

        // Nothing has been registered yet.
        assertThat(nestedClasses.size(), Matchers.is(0));

        // Adding a single nested class stores exactly that instance.
        topLevelClass.addNestedClass(firstNestedClass);
        assertThat(nestedClasses.size(), Matchers.is(1));
        assertThat(nestedClasses.contains(firstNestedClass), Matchers.is(true));
        assertSame(firstNestedClass, nestedClasses.iterator().next());

        // Adding a further nested class keeps the previous entry and appends the new one.
        topLevelClass.addNestedClass(secondNestedClass);
        assertThat(nestedClasses.size(), Matchers.is(2));
        assertThat(nestedClasses.contains(firstNestedClass), Matchers.is(true));
        assertThat(nestedClasses.contains(secondNestedClass), Matchers.is(true));

        // The stored elements are the very instances that were handed over.
        int index = 0;
        for (Object element : nestedClasses) {
            if (index == 0) {
                assertSame(firstNestedClass, element);
            } else {
                assertSame(secondNestedClass, element);
            }
            index++;
        }

        // None of the calls touch the mocked nested classes themselves.
        Mockito.verifyNoMoreInteractions(firstNestedClass, secondNestedClass);
    }

    // ------------------------------------------------------------------
    // helpers used to obtain an instance of the generated type
    // ------------------------------------------------------------------

    private static TopLevelClass newTopLevelClass() throws Exception {
        // 1) preferred: the generated builder entry point, e.g. TopLevelClass.builder().build()
        for (Method factory : staticFactoryMethods()) {
            final TopLevelClass instance = materialise(factory);
            if (instance != null) {
                return instance;
            }
        }

        // 2) instantiate a builder type directly and let it build the instance
        for (Class<?> builderType : builderTypes()) {
            final Object builder = instantiate(builderType);
            final TopLevelClass instance = builder == null ? null : asTopLevelClass(builder);
            if (instance != null) {
                return instance;
            }
        }

        // 3) call the builder based constructor with a freshly created builder
        for (Constructor<?> constructor : TopLevelClass.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() != 1) {
                continue;
            }
            final Object argument = instantiate(constructor.getParameterTypes()[0]);
            if (argument == null) {
                continue;
            }
            constructor.setAccessible(true);
            final Object instance = constructor.newInstance(argument);
            if (instance instanceof TopLevelClass) {
                return (TopLevelClass) instance;
            }
        }

        // 4) last resort: allocate without running a constructor and seed the collection
        return allocateWithoutConstructor();
    }

    private static Method[] staticFactoryMethods() {
        final List<Method> candidates = new ArrayList<Method>();
        for (Method method : TopLevelClass.class.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0) {
                continue;
            }
            final String name = method.getName();
            if ("builder".equals(name) || "create".equals(name) || "newInstance".equals(name)
                    || "of".equals(name) || "anew".equals(name) || "getDefault".equals(name)) {
                candidates.add(method);
            }
        }
        return candidates.toArray(new Method[candidates.size()]);
    }

    private static List<Class<?>> builderTypes() {
        final List<Class<?>> types = new ArrayList<Class<?>>();
        for (Class<?> nested : TopLevelClass.class.getDeclaredClasses()) {
            if (nested.getSimpleName().contains("Builder")) {
                types.add(nested);
            }
        }
        return types;
    }

    private static TopLevelClass materialise(Method factory) {
        try {
            factory.setAccessible(true);
            return asTopLevelClass(factory.invoke(null));
        } catch (ReflectiveOperationException e) {
            return null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static TopLevelClass asTopLevelClass(Object candidate) {
        if (candidate instanceof TopLevelClass) {
            return (TopLevelClass) candidate;
        }
        if (candidate == null) {
            return null;
        }
        final Method build = findNoArgMethod(candidate.getClass(), "build");
        if (build == null) {
            return null;
        }
        try {
            build.setAccessible(true);
            final Object built = build.invoke(candidate);
            return built instanceof TopLevelClass ? (TopLevelClass) built : null;
        } catch (ReflectiveOperationException e) {
            return null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return method;
            }
        }
        return null;
    }

    private static Object instantiate(Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static TopLevelClass allocateWithoutConstructor() throws Exception {
        final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        final Object unsafe = theUnsafe.get(null);
        final Method allocateInstance = unsafeClass.getDeclaredMethod("allocateInstance", Class.class);
        allocateInstance.setAccessible(true);
        final Object instance = allocateInstance.invoke(unsafe, TopLevelClass.class);

        final Field field = findNestedClassListField();
        if (field != null) {
            try {
                field.setAccessible(true);
                field.set(instance, newCollectionFor(field.getType()));
            } catch (IllegalAccessException e) {
                // nothing else can be done here
            }
        }
        return (TopLevelClass) instance;
    }

    private static Collection<?> newCollectionFor(Class<?> fieldType) {
        if (Set.class.isAssignableFrom(fieldType)) {
            return new LinkedHashSet<Object>();
        }
        return new ArrayList<Object>();
    }

    private static Field findNestedClassListField() {
        final Field named = findField(TopLevelClass.class, "nestedClassList");
        if (named != null) {
            return named;
        }
        for (Class<?> type = TopLevelClass.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field candidate : type.getDeclaredFields()) {
                if (!Modifier.isStatic(candidate.getModifiers())
                        && Collection.class.isAssignableFrom(candidate.getType())) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // keep looking in the super type
            }
        }
        return null;
    }
}
