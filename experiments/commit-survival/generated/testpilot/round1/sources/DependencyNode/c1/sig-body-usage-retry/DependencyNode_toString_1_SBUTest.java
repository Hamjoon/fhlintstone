// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DependencyNode_toString_1_SBUTest {

    /**
     * Creates a {@link DependencyNode} for the given resource URI.
     * <p>
     * The constructor of the class under test expects
     * {@code (URI, Optional<IBaseResource>, Optional<FhirResourceType>, Optional<TypeName>)}.
     * The arguments are supplied reflectively so that this test does not need to know the
     * concrete model / framework types: the URI parameter receives the tested resource URI and
     * every {@code Optional} parameter receives an empty value.
     */
    private static DependencyNode createDependencyNode(final String resourceURI) throws Exception {
        final Constructor<?> constructor = widestConstructor(DependencyNode.class);
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            final Class<?> parameterType = parameterTypes[i];
            if (URI.class.equals(parameterType)) {
                arguments[i] = URI.create(resourceURI);
            } else if (Optional.class.equals(parameterType)) {
                arguments[i] = Optional.empty();
            } else {
                arguments[i] = null;
            }
        }

        return (DependencyNode) constructor.newInstance(arguments);
    }

    private static Constructor<?> widestConstructor(final Class<?> type) {
        Constructor<?> result = null;
        for (final Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (result == null || candidate.getParameterCount() > result.getParameterCount()) {
                result = candidate;
            }
        }
        assertNotNull("DependencyNode must declare at least one constructor", result);
        return result;
    }

    @Test
    public void testToString() throws Exception {
        final String resourceURI = "http://hl7.org/fhir/StructureDefinition/Patient";

        final DependencyNode dependencyNode = createDependencyNode(resourceURI);

        final String result = dependencyNode.toString();

        // the representation always starts with the class name and the resource URI
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.startsWith("DependencyNode [resourceURI=" + resourceURI));
        assertThat(result, Matchers.containsString(resourceURI));
        assertThat(result, Matchers.endsWith("]"));

        // the plain form without a framework type is exactly the short representation
        assertThat(result, Matchers.anyOf(
                Matchers.is("DependencyNode [resourceURI=" + resourceURI + "]"),
                Matchers.startsWith("DependencyNode [resourceURI=" + resourceURI + ", frameworkType")));
    }
}
