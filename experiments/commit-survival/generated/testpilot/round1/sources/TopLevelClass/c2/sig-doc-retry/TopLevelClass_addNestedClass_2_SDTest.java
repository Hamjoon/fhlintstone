package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// Use this package and copy the imports your test needs.
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TopLevelClass_addNestedClass_2_SDTest {

    @Test
    public void testAddNestedClass() {
        // given
        INestedClass nestedClass = Mockito.mock(INestedClass.class);
        TopLevelClass topLevelClass = newTopLevelClass("OuterClass");

        // sanity check: nothing has been added yet
        assertThat(topLevelClass.getNestedClasses(), Matchers.empty());

        // when
        topLevelClass.addNestedClass(nestedClass);

        // then
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasItem(nestedClass));
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasSize(1));
        assertSame(nestedClass, topLevelClass.getNestedClasses().get(0));
    }

    /**
     * The constructor of {@code TopLevelClass} does not accept a plain
     * {@code String} but a {@code TopLevelClassBuilder<?,?>}, therefore the
     * instance cannot be created with {@code new TopLevelClass("OuterClass")}.
     * The instance is created with the first strategy that works:
     * <ol>
     * <li>a no args constructor (if there is one),</li>
     * <li>the builder factory of the class ({@code builder()} + name + {@code build()}),</li>
     * <li>an instance created without running the constructor.</li>
     * </ol>
     */
    private static TopLevelClass newTopLevelClass(String name) {
        TopLevelClass instance = fromNoArgsConstructor();
        if (instance != null) {
            return instance;
        }
        instance = fromBuilder(name);
        if (instance != null) {
            return instance;
        }
        return withoutConstructor();
    }

    private static TopLevelClass fromNoArgsConstructor() {
        try {
            Constructor<TopLevelClass> constructor = TopLevelClass.class.getConstructor();
            return constructor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static TopLevelClass fromBuilder(String name) {
        try {
            Object builder = builderFactoryResult();
            if (builder == null) {
                return null;
            }
            Object configured = applyName(builder, name);
            Object built = invokeBuild(configured);
            return built instanceof TopLevelClass ? (TopLevelClass) built : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Object builderFactoryResult() throws ReflectiveOperationException {
        for (Method method : TopLevelClass.class.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0) {
                continue;
            }
            if (!method.getName().toLowerCase().contains("builder")) {
                continue;
            }
            Object result = method.invoke(null);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private static Object applyName(Object builder, String name) throws ReflectiveOperationException {
        Method setter = null;
        for (Method method : builder.getClass().getMethods()) {
            if (method.getParameterCount() != 1
                    || method.getParameterTypes()[0] != String.class
                    || Void.TYPE.equals(method.getReturnType())) {
                continue;
            }
            if (!method.getName().toLowerCase().contains("name")) {
                continue;
            }
            if (setter == null
                    || "name".equals(method.getName())
                    || method.getName().startsWith("with")) {
                setter = method;
            }
        }
        if (setter == null) {
            return builder;
        }
        Object result = setter.invoke(builder, name);
        return result == null ? builder : result;
    }

    private static Object invokeBuild(Object builder) throws ReflectiveOperationException {
        for (String methodName : new String[]{"build", "create"}) {
            try {
                Method method = builder.getClass().getMethod(methodName);
                return method.invoke(builder);
            } catch (NoSuchMethodException ignored) {
                // try the next candidate
            }
        }
        throw new NoSuchMethodException("build()");
    }

    private static TopLevelClass withoutConstructor() {
        TopLevelClass instance = Mockito.mock(TopLevelClass.class, Mockito.CALLS_REAL_METHODS);
        for (Field field : TopLevelClass.class.getDeclaredFields()) {
            if (!Iterable.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                if (field.get(instance) == null) {
                    field.set(instance, Set.class.isAssignableFrom(field.getType())
                            ? new HashSet<Object>()
                            : new ArrayList<Object>());
                }
            } catch (ReflectiveOperationException ignored) {
                // leave the field untouched
            }
        }
        return instance;
    }
}
