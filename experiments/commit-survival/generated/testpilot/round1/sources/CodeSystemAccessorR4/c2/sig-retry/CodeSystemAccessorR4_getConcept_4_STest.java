// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.hl7.fhir.r4.model.CodeSystem;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getConcept()
public class CodeSystemAccessorR4_getConcept_4_STest {

    /** number of ways the constructor arguments are assembled (see {@link #argumentFor}) */
    private static final int ARGUMENT_STRATEGIES = 3;

    /** package (as path) below which the accessor library lives */
    private static final String PROJECT_PACKAGE_PATH = "de/fhlintstone";

    @Test
    public void testGetConcept() {
        CodeSystem.ConceptDefinitionComponent active = new CodeSystem.ConceptDefinitionComponent();
        active.setCode("active");
        active.setDisplay("Active");

        CodeSystem.ConceptDefinitionComponent inactive = new CodeSystem.ConceptDefinitionComponent();
        inactive.setCode("inactive");
        inactive.setDisplay("Inactive");

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("value-set-example");
        codeSystem.addConcept(active);
        codeSystem.addConcept(inactive);

        CodeSystemAccessorR4 accessor = newAccessor(codeSystem);

        List<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        // the accessor always delivers a list - never null
        assertNotNull("getConcept() must not return null", concepts);

        // one accessor per concept of the wrapped code system
        assertThat("one accessor per concept", concepts, Matchers.hasSize(2));
        assertThat("no null accessors", concepts, Matchers.everyItem(Matchers.notNullValue()));

        // the declared return type is an ImmutableList, therefore the result must not be modifiable
        try {
            concepts.addAll(concepts);
            fail("getConcept() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list is immutable
        }

        // repeated calls deliver the same content
        assertThat("getConcept() is stable", accessor.getConcept(), Matchers.hasSize(2));

        // a code system without concepts results in an empty list
        CodeSystemAccessorR4 emptyAccessor = newAccessor(new CodeSystem());
        List<IConceptDefinitionComponentAccessor> emptyConcepts = emptyAccessor.getConcept();
        assertNotNull("getConcept() must not return null for a code system without concepts", emptyConcepts);
        assertThat("no concepts available", emptyConcepts, Matchers.empty());
    }

    // ------------------------------------------------------------------
    // helper: building a CodeSystemAccessorR4 (its constructor needs an
    // IAccessorCache in addition to the wrapped CodeSystem)
    // ------------------------------------------------------------------

    private static CodeSystemAccessorR4 newAccessor(CodeSystem codeSystem) {
        Constructor<?> constructor = findConstructor(codeSystem);
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        CodeSystemAccessorR4 usable = null;
        for (int strategy = 0; strategy < ARGUMENT_STRATEGIES; strategy++) {
            CodeSystemAccessorR4 accessor = instantiate(constructor, parameterTypes, codeSystem, strategy);
            if (accessor == null) {
                continue;
            }
            if (usable == null) {
                usable = accessor;
            }
            if (deliversConcepts(constructor, parameterTypes, strategy)) {
                return accessor;
            }
        }
        if (usable != null) {
            return usable;
        }
        throw new IllegalStateException("Unable to create a CodeSystemAccessorR4 instance");
    }

    private static Constructor<?> findConstructor(CodeSystem codeSystem) {
        Constructor<?> best = null;
        for (Constructor<?> constructor : CodeSystemAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 0) {
                continue;
            }
            boolean acceptsCodeSystem = false;
            for (Class<?> type : types) {
                if (type.isAssignableFrom(codeSystem.getClass())) {
                    acceptsCodeSystem = true;
                    break;
                }
            }
            if (!acceptsCodeSystem) {
                continue;
            }
            if (best == null || types.length > best.getParameterCount()) {
                best = constructor;
            }
        }
        if (best == null) {
            throw new IllegalStateException("CodeSystemAccessorR4 has no constructor accepting a CodeSystem");
        }
        return best;
    }

    private static CodeSystemAccessorR4 instantiate(Constructor<?> constructor, Class<?>[] parameterTypes,
            CodeSystem codeSystem, int strategy) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], codeSystem, strategy);
        }
        try {
            constructor.setAccessible(true);
            return (CodeSystemAccessorR4) constructor.newInstance(arguments);
        } catch (Throwable problem) {
            return null;
        }
    }

    /** strategy 0: real implementation, 1: neutral stand-in, 2: null */
    private static Object argumentFor(Class<?> type, CodeSystem codeSystem, int strategy) {
        if (type.isAssignableFrom(codeSystem.getClass())) {
            return codeSystem;
        }
        if (strategy == 2) {
            return null;
        }
        if (strategy == 0) {
            Object implementation = instantiateImplementation(type);
            if (implementation != null) {
                return implementation;
            }
        }
        return createDefaultValue(type);
    }

    private static boolean deliversConcepts(Constructor<?> constructor, Class<?>[] parameterTypes, int strategy) {
        try {
            CodeSystem probe = new CodeSystem();
            probe.addConcept(new CodeSystem.ConceptDefinitionComponent().setCode("probe"));
            CodeSystemAccessorR4 probeAccessor = instantiate(constructor, parameterTypes, probe, strategy);
            if (probeAccessor == null) {
                return false;
            }
            List<?> concepts = probeAccessor.getConcept();
            return concepts != null && concepts.size() == 1;
        } catch (Throwable problem) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // helper: finding an implementation of an abstract type on the class path
    // ------------------------------------------------------------------

    private static Object instantiateImplementation(Class<?> type) {
        if (!type.isInterface() && !Modifier.isAbstract(type.getModifiers())) {
            return null; // a concrete type cannot be substituted
        }
        for (Class<?> candidate : loadProjectClasses()) {
            if (candidate.equals(type) || !type.isAssignableFrom(candidate)) {
                continue;
            }
            if (candidate.isInterface() || Modifier.isAbstract(candidate.getModifiers())) {
                continue;
            }
            Object instance = instantiateWithSmallestConstructor(candidate);
            if (instance != null) {
                return instance;
            }
        }
        return null;
    }

    private static Object instantiateWithSmallestConstructor(Class<?> type) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean possible = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = createDefaultValue(parameterTypes[i]);
                if (arguments[i] == null && parameterTypes[i].isPrimitive()) {
                    possible = false;
                    break;
                }
            }
            if (!possible) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (Throwable problem) {
                // try the next constructor
            }
        }
        return null;
    }

    private static List<Class<?>> loadProjectClasses() {
        List<Class<?>> classes = new ArrayList<Class<?>>();
        ClassLoader loader = testClassLoader();
        try {
            Enumeration<URL> resources = loader.getResources(PROJECT_PACKAGE_PATH + '/');
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if ("file".equals(url.getProtocol())) {
                    File directory = new File(url.toURI());
                    File root = directory.getParentFile();
                    if (root != null) {
                        collectClassesInDirectory(root, directory, classes);
                    }
                } else if ("jar".equals(url.getProtocol())) {
                    File jar = jarFileOf(url);
                    if (jar != null) {
                        collectClassesInJar(jar, classes);
                    }
                }
            }
        } catch (Exception ignored) {
            // resource lookup failed - the plain class path scan below still runs
        }
        scanClassPath(classes);
        return classes;
    }

    private static File jarFileOf(URL url) {
        String specification = url.getFile();
        int separator = specification.indexOf("!/");
        if (separator < 0) {
            return null;
        }
        String location = specification.substring(0, separator);
        if (location.startsWith("file:")) {
            location = location.substring("file:".length());
        }
        File file = new File(location);
        return file.isFile() ? file : null;
    }

    private static void scanClassPath(List<Class<?>> classes) {
        String classPath = System.getProperty("java.class.path", "");
        for (String entry : classPath.split(File.pathSeparator)) {
            if (entry.trim().isEmpty()) {
                continue;
            }
            File file = new File(entry);
            if (!file.exists()) {
                continue;
            }
            if (file.isDirectory()) {
                File directory = new File(file, PROJECT_PACKAGE_PATH);
                if (directory.isDirectory()) {
                    collectClassesInDirectory(file, directory, classes);
                }
            } else if (entry.endsWith(".jar")) {
                collectClassesInJar(file, classes);
            }
        }
    }

    private static void collectClassesInDirectory(File root, File directory, List<Class<?>> classes) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collectClassesInDirectory(root, child, classes);
            } else if (child.getName().endsWith(".class") && !child.getName().contains("$")) {
                String relative = root.toPath().relativize(child.toPath()).toString();
                addClass(relative.substring(0, relative.length() - ".class".length())
                        .replace(File.separatorChar, '.'), classes);
            }
        }
    }

    private static void collectClassesInJar(File jarFile, List<Class<?>> classes) {
        JarFile jar = null;
        try {
            jar = new JarFile(jarFile);
            String prefix = PROJECT_PACKAGE_PATH + '/';
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || !name.startsWith(prefix) || !name.endsWith(".class")
                        || name.contains("$")) {
                    continue;
                }
                addClass(name.substring(0, name.length() - ".class".length()).replace('/', '.'), classes);
            }
        } catch (Exception ignored) {
            // an unreadable jar simply contributes no classes
        } finally {
            if (jar != null) {
                try {
                    jar.close();
                } catch (Exception ignored) {
                    // ignore
                }
            }
        }
    }

    private static void addClass(String className, List<Class<?>> classes) {
        try {
            Class<?> type = Class.forName(className, false, testClassLoader());
            if (!classes.contains(type)) {
                classes.add(type);
            }
        } catch (Throwable ignored) {
            // not loadable - skip
        }
    }

    private static ClassLoader testClassLoader() {
        ClassLoader loader = CodeSystemAccessorR4_getConcept_4_STest.class.getClassLoader();
        return loader != null ? loader : ClassLoader.getSystemClassLoader();
    }

    // ------------------------------------------------------------------
    // helper: neutral stand-in values
    // ------------------------------------------------------------------

    private static Object createDefaultValue(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (type == List.class || type == Collection.class) {
            return new ArrayList<Object>();
        }
        if (type == Set.class) {
            return new HashSet<Object>();
        }
        if (type == Map.class) {
            return new HashMap<Object, Object>();
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == Iterable.class) {
            return Collections.emptyList();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type.isInterface()) {
            return newProxyFor(type);
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable problem) {
            return null;
        }
    }

    private static Object newProxyFor(Class<?> type) {
        ClassLoader loader = type.getClassLoader();
        if (loader == null) {
            loader = ClassLoader.getSystemClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[] { type }, new DefaultValueHandler());
    }

    private static class DefaultValueHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("equals".equals(name)) {
                return proxy == (args == null || args.length == 0 ? null : args[0]);
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("toString".equals(name)) {
                return "stand-in-for-" + typeOf(proxy);
            }
            return createDefaultValue(method.getReturnType());
        }

        private String typeOf(Object proxy) {
            Class<?>[] interfaces = proxy.getClass().getInterfaces();
            return interfaces.length > 0 ? interfaces[0].getName() : "unknown";
        }
    }
}
