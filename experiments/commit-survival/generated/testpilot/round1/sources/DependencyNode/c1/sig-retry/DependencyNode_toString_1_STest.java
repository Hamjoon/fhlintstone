// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyNode;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.fhir.dependencies.DependencyNode
// public String toString()
public class DependencyNode_toString_1_STest {

    private static final URI SAMPLE_URI = URI.create("http://testpilot.example.org/fhir/Patient/1");

    @Test
    public void testToString() throws Exception {
        // Build a node for a known FHIR resource type.
        FhirResourceType[] values = FhirResourceType.values();
        assertTrue("FhirResourceType must declare at least one constant", values.length > 0);
        FhirResourceType resourceType = values[0];

        DependencyNode node = createNode(resourceType);
        assertNotNull("createNode(...) must deliver a node", node);

        // The string representation must never be null ...
        String result = node.toString();
        assertThat(result, Matchers.notNullValue());

        // ... it must not be empty ...
        assertThat(result, Matchers.not(Matchers.emptyString()));

        // ... and it has to refer to the resource type the node was created for.
        String needle = resourceType.toString().toLowerCase(Locale.ROOT);
        assertThat(result.toLowerCase(Locale.ROOT), Matchers.containsString(needle));

        // toString() must be stable, i.e. repeated calls deliver the same result.
        assertThat(node.toString(), Matchers.equalTo(result));
    }

    /**
     * Creates a {@link DependencyNode} for the given resource type.
     * <p>
     * The constructor of {@code DependencyNode} expects several arguments
     * (a {@link URI}, an {@link Optional} holding the base resource, an
     * {@link Optional} holding the {@link FhirResourceType} and an
     * {@link Optional} holding a type name).  In order to stay independent of
     * the concrete argument types the node is instantiated reflectively, filling
     * every {@code Optional<FhirResourceType>} slot with the tested resource
     * type and the remaining slots with sensible default values.
     */
    private static DependencyNode createNode(FhirResourceType resourceType) throws Exception {
        Constructor<?>[] constructors = DependencyNode.class.getConstructors();
        assertTrue("DependencyNode must expose at least one public constructor",
                constructors.length > 0);

        List<Constructor<?>> ordered = new ArrayList<Constructor<?>>();
        Constructor<?> preferred = null;
        for (Constructor<?> candidate : constructors) {
            if (candidate.getParameterCount() == 4) {
                preferred = candidate;
            }
        }
        if (preferred != null) {
            ordered.add(preferred);
        }
        for (Constructor<?> candidate : constructors) {
            if (candidate != preferred) {
                ordered.add(candidate);
            }
        }

        Exception lastError = null;
        for (Constructor<?> candidate : ordered) {
            try {
                candidate.setAccessible(true);
                Object instance = candidate.newInstance(buildArguments(candidate, resourceType));
                if (instance instanceof DependencyNode) {
                    return (DependencyNode) instance;
                }
            } catch (InvocationTargetException ex) {
                Throwable cause = ex.getCause();
                if (cause instanceof Exception) {
                    lastError = (Exception) cause;
                } else {
                    lastError = new Exception(cause);
                }
            } catch (RuntimeException ex) {
                lastError = ex;
            } catch (ClassCastException ex) {
                lastError = ex;
            }
        }

        throw new AssertionError("Unable to instantiate a DependencyNode for " + resourceType,
                lastError);
    }

    private static Object[] buildArguments(Constructor<?> constructor, FhirResourceType resourceType) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Type[] genericTypes = constructor.getGenericParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        int optionalSlot = -1;
        boolean resourceTypeSlotFound = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> type = parameterTypes[i];

            if (type == URI.class) {
                arguments[i] = SAMPLE_URI;
            } else if (type == Optional.class) {
                arguments[i] = Optional.empty();
                if (optionalSlot == -1) {
                    optionalSlot = i;
                }
            } else if (type == String.class) {
                arguments[i] = "";
            } else {
                arguments[i] = defaultValue(type);
            }

            if (genericTypes[i] instanceof ParameterizedType) {
                ParameterizedType parameterized = (ParameterizedType) genericTypes[i];
                Type[] actual = parameterized.getActualTypeArguments();
                if (parameterized.getRawType() == Optional.class
                        && actual.length == 1
                        && actual[0] == FhirResourceType.class) {
                    arguments[i] = Optional.of(resourceType);
                    resourceTypeSlotFound = true;
                }
            }
        }

        // Fall back: if the generic information is not available but there is
        // exactly one Optional parameter, use it for the resource type.
        if (!resourceTypeSlotFound && optionalSlot >= 0) {
            boolean onlyOneOptional = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i != optionalSlot && parameterTypes[i] == Optional.class) {
                    onlyOneOptional = false;
                    break;
                }
            }
            if (onlyOneOptional) {
                arguments[optionalSlot] = Optional.of(resourceType);
            }
        }

        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }
}
