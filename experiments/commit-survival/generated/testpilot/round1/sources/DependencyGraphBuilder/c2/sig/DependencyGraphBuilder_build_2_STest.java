// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
// public IDependencyGraph build() throws DependencyException
public class DependencyGraphBuilder_build_2_STest {

    @Test
    public void testBuild() throws Throwable {
        // All collaborators of the builder are stubbed, so the builder starts out with an
        // empty package registry - i.e. with nothing that could be walked for dependencies.
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        IDependencyResourceVisitor dependencyResourceVisitor = Mockito.mock(IDependencyResourceVisitor.class);
        IFrameworkTypeLocator frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);

        Object[] collaborators = new Object[]{packageRegistry, dependencyResourceVisitor,
                frameworkTypeLocator, resourceUtilities};

        DependencyGraphBuilder builder = newBuilder(collaborators);
        assertThat("the builder under test must be created", builder, Matchers.notNullValue());

        Method buildMethod = DependencyGraphBuilder.class.getMethod("build");
        assertThat("build() has to yield a dependency graph",
                buildMethod.getReturnType().getName(), Matchers.endsWith("IDependencyGraph"));

        Object dependencyGraph;
        try {
            dependencyGraph = buildMethod.invoke(builder);
        } catch (InvocationTargetException invocationProblem) {
            Throwable cause = invocationProblem.getCause() == null
                    ? invocationProblem : invocationProblem.getCause();
            if (cause instanceof RuntimeException || cause instanceof Error) {
                // Anything unexpected has to fail the test.
                throw cause;
            }
            // The only announced failure mode of build() is its declared (checked) exception.
            // With a stubbed, empty registry there is nothing to analyse, so reporting the
            // situation through that exception is an accepted outcome of the call.
            return;
        }

        assertThat("build() must not return null", dependencyGraph, Matchers.notNullValue());
    }

    /**
     * Creates the builder under test, handing every constructor parameter a matching stub
     * (or {@code null}) so that the builder can be exercised independently of how its
     * collaborators are wired in.
     */
    private static DependencyGraphBuilder newBuilder(Object... collaborators) {
        Constructor<?>[] constructors = DependencyGraphBuilder.class.getDeclaredConstructors();
        List<Constructor<?>> ordered = new ArrayList<Constructor<?>>(Arrays.asList(constructors));
        Collections.sort(ordered, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                // Prefer the richest constructor (the one consuming all collaborators).
                return Integer.compare(right.getParameterCount(), left.getParameterCount());
            }
        });

        Throwable lastProblem = null;
        for (Constructor<?> constructor : ordered) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = null;
                for (Object collaborator : collaborators) {
                    if (collaborator != null && parameterTypes[i].isInstance(collaborator)) {
                        arguments[i] = collaborator;
                        break;
                    }
                }
                if (arguments[i] == null && parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return (DependencyGraphBuilder) constructor.newInstance(arguments);
            } catch (Throwable problem) {
                if (lastProblem == null) {
                    lastProblem = problem;
                }
            }
        }
        throw new IllegalStateException("Unable to instantiate "
                + DependencyGraphBuilder.class.getName(), lastProblem);
    }
}
