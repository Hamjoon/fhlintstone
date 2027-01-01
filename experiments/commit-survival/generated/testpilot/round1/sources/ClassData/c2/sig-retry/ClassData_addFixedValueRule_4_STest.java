package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class ClassData_addFixedValueRule_4_STest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // Locate ClassData#addFixedValueRule(...) independently of the concrete rule type.
        Method addFixedValueRule = findMethod(ClassData.class, "addFixedValueRule", 1);
        assertNotNull("ClassData#addFixedValueRule(..) could not be located", addFixedValueRule);
        addFixedValueRule.setAccessible(true);

        Class<?> ruleType = addFixedValueRule.getParameterTypes()[0];
        Object rule = createInstance(ruleType);
        assertNotNull("Could not create an instance of the rule parameter type " + ruleType, rule);

        ClassData classData = newClassData();
        assertNotNull("Could not create an instance of " + ClassData.class.getName(), classData);

        // Nothing may be stored before the call.
        assertFalse("A rule must not be registered before addFixedValueRule is called",
                holdsReference(classData, rule, 0));

        // Exercise the method under test.
        addFixedValueRule.invoke(classData, rule);

        // The very same rule instance has to be kept by the ClassData instance.
        assertTrue("addFixedValueRule did not register the given rule",
                holdsReference(classData, rule, 0));
    }

    // ------------------------------------------------------------------ helpers

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        if (type == null) {
            return null;
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                return method;
            }
        }
        for (Class<?> iface : type.getInterfaces()) {
            Method method = findMethod(iface, name, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return findMethod(type.getSuperclass(), name, parameterCount);
    }

    /**
     * Creates a usable ClassData instance. ClassData itself may be abstract, therefore concrete
     * subclasses are searched for as well and, as a last resort, a real-method mock is used.
     */
    private static ClassData newClassData() {
        ClassData instance = instantiate(ClassData.class);
        if (instance != null) {
            return instance;
        }
        for (Class<?> candidate : findConcreteSubclasses(ClassData.class)) {
            instance = instantiate(candidate);
            if (instance != null) {
                return instance;
            }
        }
        return mockClassData();
    }

    private static ClassData instantiate(Class<?> type) {
        if (!isConcrete(type)) {
            return null;
        }
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        constructors.sort((left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createInstance(parameterTypes[i]);
                    if (arguments[i] == null) {
                        usable = false;
                        break;
                    }
                }
                if (!usable) {
                    continue;
                }
                Object instance = constructor.newInstance(arguments);
                if (type.isInstance(instance)) {
                    return (ClassData) instance;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        Object instance = createWithoutConstructor(type);
        if (instance != null && type.isInstance(instance)) {
            initializeFields(instance);
            return (ClassData) instance;
        }
        return null;
    }

    private static boolean isConcrete(Class<?> type) {
        return type != null
                && !type.isInterface()
                && !type.isArray()
                && !type.isPrimitive()
                && !type.isEnum()
                && !Modifier.isAbstract(type.getModifiers());
    }

    private static ClassData mockClassData() {
        try {
            ClassData mock = Mockito.mock(ClassData.class,
                    Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
            if (mock != null) {
                initializeFields(mock);
                return mock;
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return null;
    }

    private static Object createWithoutConstructor(Class<?> type) {
        try {
            Class<?> objenesis = Class.forName("org.objenesis.ObjenesisStd");
            Object factory = objenesis.getDeclaredConstructor().newInstance();
            Method newInstance = objenesis.getMethod("newInstance", Class.class);
            return newInstance.invoke(factory, type);
        } catch (Throwable ignored) {
            // ignore
        }
        return null;
    }

    private static void initializeFields(Object instance) {
        for (Class<?> current = instance.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                Object replacement = null;
                if (Collection.class.isAssignableFrom(fieldType)) {
                    replacement = new ArrayList<>();
                } else if (Map.class.isAssignableFrom(fieldType)) {
                    replacement = new HashMap<>();
                }
                if (replacement == null) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(instance) == null) {
                        field.set(instance, replacement);
                    }
                } catch (Throwable ignored) {
                    // ignore
                }
            }
        }
    }

    private static List<Class<?>> findConcreteSubclasses(Class<?> type) {
        List<Class<?>> result = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        collectNested(type, type, result, visited);
        scanForSubclasses(type, result, visited);
        return result;
    }

    private static void collectNested(Class<?> root, Class<?> type, List<Class<?>> result, Set<String> visited) {
        for (Class<?> nested : type.getDeclaredClasses()) {
            if (!visited.add(nested.getName())) {
                continue;
            }
            if (root.isAssignableFrom(nested) && isConcrete(nested)) {
                result.add(nested);
            }
            collectNested(root, nested, result, visited);
        }
    }

    private static void scanForSubclasses(Class<?> root, List<Class<?>> result, Set<String> visited) {
        ClassLoader loader = root.getClassLoader();
        if (loader == null) {
            loader = ClassLoader.getSystemClassLoader();
        }
        Package pkg = root.getPackage();
        String packageName = pkg != null ? pkg.getName() : "";
        String packagePath = packageName.isEmpty() ? "" : packageName.replace('.', '/');
        int before = result.size();
        scanResource(loader, packagePath, root, result, visited);
        if (result.size() == before && !packagePath.isEmpty()) {
            int lastSlash = packagePath.lastIndexOf('/');
            if (lastSlash > 0) {
                scanResource(loader, packagePath.substring(0, lastSlash), root, result, visited);
            }
        }
    }

    private static void scanResource(ClassLoader loader, String resourcePath, Class<?> root,
                                     List<Class<?>> result, Set<String> visited) {
        if (resourcePath == null || resourcePath.isEmpty()) {
            return;
        }
        try {
            Enumeration<URL> resources = loader.getResources(resourcePath);
            while (resources.hasMoreElements()) {
                scanUrl(resources.nextElement(), loader, root, result, visited);
            }
        } catch (Throwable ignored) {
            // ignore
        }
    }

    private static void scanUrl(URL url, ClassLoader loader, Class<?> root,
                                List<Class<?>> result, Set<String> visited) {
        try {
            String protocol = url.getProtocol();
            if ("file".equals(protocol)) {
                File file = new File(URLDecoder.decode(url.getFile(), "UTF-8"));
                if (file.isDirectory()) {
                    scanDirectory(file, file, loader, root, result, visited);
                }
            } else if ("jar".equals(protocol)) {
                String filePart = url.getFile();
                int separator = filePart.indexOf("!/");
                String jarPath = separator >= 0 ? filePart.substring(0, separator) : filePart;
                if (jarPath.startsWith("file:")) {
                    jarPath = jarPath.substring("file:".length());
                }
                try (ZipFile zipFile = new ZipFile(new File(URLDecoder.decode(jarPath, "UTF-8")))) {
                    String prefix = root.getPackage() != null
                            ? root.getPackage().getName().replace('.', '/') + "/"
                            : "";
                    Enumeration<? extends ZipEntry> entries = zipFile.entries();
                    while (entries.hasMoreElements()) {
                        ZipEntry entry = entries.nextElement();
                        String name = entry.getName();
                        if (entry.isDirectory() || !name.endsWith(".class") || !name.startsWith(prefix)) {
                            continue;
                        }
                        loadCandidate(name.substring(0, name.length() - ".class".length()).replace('/', '.'),
                                loader, root, result, visited);
                    }
                }
            }
        } catch (Throwable ignored) {
            // ignore
        }
    }

    private static void scanDirectory(File rootDirectory, File directory, ClassLoader loader, Class<?> root,
                                      List<Class<?>> result, Set<String> visited) {
        File[] children = directory.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                scanDirectory(rootDirectory, child, loader, root, result, visited);
            } else if (child.getName().endsWith(".class")) {
                String relative = rootDirectory.toPath().relativize(child.toPath()).toString();
                String className = relative.substring(0, relative.length() - ".class".length())
                        .replace(File.separatorChar, '.');
                loadCandidate(className, loader, root, result, visited);
            }
        }
    }

    private static void loadCandidate(String className, ClassLoader loader, Class<?> root,
                                      List<Class<?>> result, Set<String> visited) {
        if (!visited.add(className)) {
            return;
        }
        try {
            Class<?> candidate = Class.forName(className, false, loader);
            if (root.isAssignableFrom(candidate) && isConcrete(candidate)) {
                result.add(candidate);
            }
        } catch (Throwable ignored) {
            // ignore
        }
    }

    private static Object createInstance(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type == String.class) {
            return "";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            Object mock = Mockito.mock(type);
            if (mock != null) {
                return mock;
            }
        } catch (Throwable ignored) {
            // fall through to the plain instantiation below
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Checks (breadth limited) whether the given object graph keeps a reference to {@code target}.
     */
    private static boolean holdsReference(Object root, Object target, int depth) {
        if (root == null || depth > 5) {
            return false;
        }
        if (root == target) {
            return true;
        }
        if (isPlainValue(root)) {
            return false;
        }
        if (root instanceof Collection) {
            for (Object element : (Collection<?>) root) {
                if (holdsReference(element, target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (root instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) root).entrySet()) {
                if (holdsReference(entry.getKey(), target, depth + 1)
                        || holdsReference(entry.getValue(), target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (root.getClass().isArray()) {
            int length = Array.getLength(root);
            for (int i = 0; i < length; i++) {
                if (holdsReference(Array.get(root, i), target, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        for (Class<?> current = root.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (Throwable ignored) {
                    // keep going, the read below may still work
                }
                Object value;
                try {
                    value = field.get(root);
                } catch (Throwable ignored) {
                    continue;
                }
                if (holdsReference(value, target, depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isPlainValue(Object value) {
        Class<?> type = value.getClass();
        return type.isPrimitive()
                || type.isEnum()
                || CharSequence.class.isAssignableFrom(type)
                || Number.class.isAssignableFrom(type)
                || Boolean.class.equals(type)
                || Character.class.equals(type)
                || Class.class.equals(type);
    }
}
