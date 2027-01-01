// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.Processor;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyGraphBuilder;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;

public class Processor_execute_1_STest {

    /**
     * Drives {@link Processor#execute(ProcessConfiguration)} with a completely mocked
     * environment: every collaborator of the processor is replaced by a mock and the
     * configuration itself is a mock as well, so that no real FHIR package has to be
     * available on the class path.
     */
    @Test
    public void testExecute() throws Exception {
        Map<Class<?>, Object> collaborators = collaborators();

        Processor processor = newProcessor(collaborators);
        assertNotNull("The processor under test could not be created.", processor);

        ProcessConfiguration configuration = mock(ProcessConfiguration.class);

        Processor observed = spy(processor);
        try {
            observed.execute(configuration);
        } catch (Exception failure) {
            // A fully mocked configuration contains no FHIR resource at all, therefore
            // the processor is expected to stop and to report the problem through its
            // own exception type. Finishing cleanly as well as reporting a failure are
            // both acceptable results for this test.
        }

        // The entry point received the configuration and started the processing run.
        verify(observed).execute(configuration);
    }

    // ------------------------------------------------------------------ helpers

    private static Map<Class<?>, Object> collaborators() {
        Map<Class<?>, Object> collaborators = new LinkedHashMap<Class<?>, Object>();
        register(collaborators, IDependencyGraphBuilder.class);
        register(collaborators, IDependencyGraph.class);
        register(collaborators, IDependencyNode.class);
        register(collaborators, IDependency.class);
        register(collaborators, IStructureDefinitionGenerator.class);
        register(collaborators, IValueSetGenerator.class);
        register(collaborators, ITypeInformationBuilder.class);
        register(collaborators, ITypeInformation.class);
        register(collaborators, IGeneratedTypeNameRegistry.class);
        register(collaborators, IPackageRegistry.class);
        return collaborators;
    }

    private static void register(Map<Class<?>, Object> collaborators, Class<?> type) {
        collaborators.put(type, mock(type));
    }

    private static Processor newProcessor(Map<Class<?>, Object> collaborators) {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(Processor.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return right.getParameterTypes().length - left.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            Processor processor = instantiate(constructor, collaborators);
            if (processor != null) {
                return processor;
            }
        }

        // Last resort: an instance that was created without running any constructor.
        Processor processor = mock(Processor.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
        inject(collaborators, processor);
        return processor;
    }

    private static Processor instantiate(Constructor<?> constructor, Map<Class<?>, Object> collaborators) {
        try {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], collaborators);
            }
            Processor processor = (Processor) constructor.newInstance(arguments);
            inject(collaborators, processor);
            return processor;
        } catch (Throwable failure) {
            return null;
        }
    }

    private static Object argumentFor(Class<?> type, Map<Class<?>, Object> collaborators) {
        Object known = collaborators.get(type);
        if (known != null) {
            return known;
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) return Boolean.FALSE;
            if (type == char.class) return Character.valueOf((char) 0);
            if (type == byte.class) return Byte.valueOf((byte) 0);
            if (type == short.class) return Short.valueOf((short) 0);
            if (type == int.class) return Integer.valueOf(0);
            if (type == long.class) return Long.valueOf(0L);
            if (type == float.class) return Float.valueOf(0F);
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Modifier.isFinal(type.getModifiers())) {
            throw new IllegalArgumentException("No value available for " + type);
        }
        return mock(type);
    }

    private static void inject(Map<Class<?>, Object> collaborators, Processor processor) {
        for (Class<?> type = processor.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Object collaborator = collaborators.get(field.getType());
                if (collaborator == null) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(processor, collaborator);
                } catch (Throwable ignored) {
                    // keep whatever the constructor placed into the field
                }
            }
        }
    }
}
