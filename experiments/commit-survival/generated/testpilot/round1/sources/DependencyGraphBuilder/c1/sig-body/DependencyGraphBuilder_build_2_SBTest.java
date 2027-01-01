// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link DependencyGraphBuilder#build()}.
 *
 * <p>{@code build()} only hands the collected resource nodes over to the internal builder, so a
 * freshly created builder (without any resource nodes) has to deliver a usable, non null
 * dependency graph instead of failing.</p>
 */
public class DependencyGraphBuilder_build_2_SBTest {

    @Test
    public void testBuild() throws Exception {
        // given - a builder whose collaborators are replaced by test doubles
        DependencyGraphBuilder builder = newBuilderWithMockedCollaborators();

        // when - the dependency graph is built
        IDependencyGraph graph = builder.build();

        // then - a graph is returned (an empty one, but never null)
        assertNotNull("DependencyGraphBuilder#build() returned null.", graph);
        assertThat("DependencyGraphBuilder#build() must return a dependency graph.",
                graph, notNullValue());
    }

    /**
     * Creates a {@link DependencyGraphBuilder} instance, supplying every constructor argument with a
     * Mockito test double (or a sensible default value for primitives/enums/arrays). The simplest
     * available constructor is preferred, the remaining ones are used as fallback.
     */
    private static DependencyGraphBuilder newBuilderWithMockedCollaborators() throws Exception {
        final List<Constructor<?>> constructors = new ArrayList<>(
                Arrays.asList(DependencyGraphBuilder.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        Exception lastFailure = null;
        for (final Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = collaborator(parameterTypes[i]);
                }
                return (DependencyGraphBuilder) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                lastFailure = e;
            }
        }
        throw new IllegalStateException(
                "Unable to instantiate " + DependencyGraphBuilder.class.getName(), lastFailure);
    }

    private static Object collaborator(final Class<?> type) {
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return (constants == null || constants.length == 0) ? null : constants[0];
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isPrimitive()) {
            if (boolean.class.equals(type)) {
                return Boolean.FALSE;
            }
            if (byte.class.equals(type)) {
                return Byte.valueOf((byte) 0);
            }
            if (short.class.equals(type)) {
                return Short.valueOf((short) 0);
            }
            if (char.class.equals(type)) {
                return Character.valueOf((char) 0);
            }
            if (int.class.equals(type)) {
                return Integer.valueOf(0);
            }
            if (long.class.equals(type)) {
                return Long.valueOf(0L);
            }
            if (float.class.equals(type)) {
                return Float.valueOf(0f);
            }
            return Double.valueOf(0d);
        }
        if (String.class.equals(type)) {
            return "";
        }
        return Mockito.mock(type);
    }
}
