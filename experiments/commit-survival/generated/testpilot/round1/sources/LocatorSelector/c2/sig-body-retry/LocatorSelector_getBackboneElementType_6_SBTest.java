package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Stubber;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;

/**
 * Checks that {@link LocatorSelector#getBackboneElementType()} delegates to the locator that is
 * delivered by the injected context provider.
 *
 * The previous version of this test referred to the locator type and to the backbone element type
 * by a simple name (and treated {@code IContextProvider} as a generic type). Both types live in
 * other packages and {@code IContextProvider} is not parameterised, therefore the test used to
 * fail to compile. The types are now resolved at runtime (from the signature of the selector,
 * from a provoked {@link ClassCastException} or from the project's classes) so that the test only
 * depends on the API that is guaranteed to be visible here.
 */
public class LocatorSelector_getBackboneElementType_6_SBTest {

    private static final String BACKBONE_ELEMENT_TYPE_GETTER = "getBackboneElementType";
    private static final String CONTEXT_GETTER = "get";
    private static final String PROJECT_PACKAGE = "de.fhlintstone";
    private static final String PROJECT_PACKAGE_PATH = "de/fhlintstone/";
    private static final String CLASS_EXTENSION = ".class";
    private static final String CAST_MARKER = "cannot be cast to ";

    @Test
    public void testGetBackboneElementType() throws Throwable {
        // given: the locator supplier hands out a mocked locator,
        // which in turn reports a mocked backbone element type.
        Method backboneElementTypeGetter = findMethod(LocatorSelector.class, BACKBONE_ELEMENT_TYPE_GETTER);
        assertNotNull("LocatorSelector#" + BACKBONE_ELEMENT_TYPE_GETTER + "() is missing", backboneElementTypeGetter);
        Class<?> backboneElementTypeClass = backboneElementTypeGetter.getReturnType();

        Class<?> locatorClass = resolveLocatorClass(backboneElementTypeClass);
        assertNotNull("Unable to determine the type of the supplied locator", locatorClass);

        Method locatorBackboneElementTypeGetter = findMethod(locatorClass, BACKBONE_ELEMENT_TYPE_GETTER);
        assertNotNull("The locator does not provide #" + BACKBONE_ELEMENT_TYPE_GETTER + "()",
                locatorBackboneElementTypeGetter);

        Method contextGetter = findMethod(IContextProvider.class, CONTEXT_GETTER);
        assertNotNull("IContextProvider#" + CONTEXT_GETTER + "() is missing", contextGetter);

        IContextProvider locatorProvider = Mockito.mock(IContextProvider.class);
        Object locator = Mockito.mock(locatorClass);
        Object expectedBackboneElementType = Mockito.mock(backboneElementTypeClass);

        stub(contextGetter, locatorProvider, locator);
        stub(locatorBackboneElementTypeGetter, locator, expectedBackboneElementType);

        LocatorSelector locatorSelector = new LocatorSelector(locatorProvider);

        // when
        Object actualBackboneElementType = invoke(backboneElementTypeGetter, locatorSelector);

        // then: the selector delegates to the locator delivered by the supplier
        assertThat(actualBackboneElementType, sameInstance(expectedBackboneElementType));

        verify(contextGetter, locatorProvider);
        verify(locatorBackboneElementTypeGetter, locator);
    }

    // ------------------------------------------------------------------ stubbing / verification

    private static void stub(Method method, Object mock, Object value) throws Throwable {
        Stubber stubber = Mockito.doReturn(value);
        Object target = stubber.when(mock);
        try {
            method.invoke(target);
        } catch (InvocationTargetException ignored) {
            // the stubbing itself has already been recorded
        }
    }

    private static void verify(Method method, Object mock) throws Throwable {
        Object target = Mockito.verify(mock);
        try {
            method.invoke(target);
        } catch (InvocationTargetException ignored) {
            // the verification has already been recorded
        }
    }

    private static Object invoke(Method method, Object target) throws Throwable {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException thrown) {
            Throwable cause = thrown.getCause();
            if (cause == null) {
                throw thrown;
            }
            throw cause;
        }
    }

    // ------------------------------------------------------------- reflection on the declarations

    private static Method findMethod(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        try {
            Method method = type.getDeclaredMethod(name);
            try {
                method.setAccessible(true);
            } catch (RuntimeException ignored) {
                // not accessible - the public call still works
            }
            return method;
        } catch (NoSuchMethodException ignored) {
            // look further
        }
        Class<?>[] interfaces = type.getInterfaces();
        for (int i = 0; i < interfaces.length; i++) {
            Method method = findMethod(interfaces[i], name);
            if (method != null) {
                return method;
            }
        }
        Class<?> superClass = type.getSuperclass();
        if (superClass != null && superClass != Object.class) {
            return findMethod(superClass, name);
        }
        return null;
    }

    // ------------------------------------------------------- determination of the locator type

    private static Class<?> resolveLocatorClass(Class<?> backboneElementTypeClass) {
        Map<String, Integer> candidates = new LinkedHashMap<String, Integer>();

        // 1) every type that shows up in the declarations of the selector
        for (Class<?> owner = LocatorSelector.class; owner != null && owner != Object.class;
             owner = owner.getSuperclass()) {
            Method[] methods = owner.getDeclaredMethods();
            for (int i = 0; i < methods.length; i++) {
                register(candidates, methods[i].getReturnType(), backboneElementTypeClass);
                Class<?>[] parameters = methods[i].getParameterTypes();
                for (int j = 0; j < parameters.length; j++) {
                    register(candidates, parameters[j], backboneElementTypeClass);
                }
            }
            Field[] fields = owner.getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                register(candidates, fields[i].getType(), backboneElementTypeClass);
            }
            Constructor<?>[] constructors = owner.getDeclaredConstructors();
            for (int i = 0; i < constructors.length; i++) {
                Class<?>[] parameters = constructors[i].getParameterTypes();
                for (int j = 0; j < parameters.length; j++) {
                    register(candidates, parameters[j], backboneElementTypeClass);
                }
            }
        }

        Class<?> result = bestCandidate(candidates);
        if (result != null) {
            return result;
        }

        // 2) let the selector name the type by throwing a ClassCastException
        Class<?> probed = probeLocatorClass();
        if (probed != null && isLocator(probed, backboneElementTypeClass)) {
            return probed;
        }

        // 3) search the classes of the project
        List<Class<?>> scanned = scanProjectClasses();
        for (int i = 0; i < scanned.size(); i++) {
            register(candidates, scanned.get(i), backboneElementTypeClass);
        }
        return bestCandidate(candidates);
    }

    private static void register(Map<String, Integer> candidates, Class<?> candidate,
                                 Class<?> backboneElementTypeClass) {
        if (!isLocator(candidate, backboneElementTypeClass)) {
            return;
        }
        String name = candidate.getName();
        Integer known = candidates.get(name);
        int score = score(candidate);
        if (known == null || score > known.intValue()) {
            candidates.put(name, Integer.valueOf(score));
        }
    }

    private static int score(Class<?> candidate) {
        int score = 0;
        if (candidate.isInterface()) {
            score += 10;
        }
        String name = candidate.getName();
        if (name.endsWith(".Locator")) {
            score += 20;
        } else if (name.endsWith("Locator")) {
            score += 5;
        }
        return score;
    }

    private static Class<?> bestCandidate(Map<String, Integer> candidates) {
        String bestName = null;
        int bestScore = Integer.MIN_VALUE;
        for (Map.Entry<String, Integer> entry : candidates.entrySet()) {
            if (entry.getValue().intValue() > bestScore) {
                bestScore = entry.getValue().intValue();
                bestName = entry.getKey();
            }
        }
        if (bestName == null) {
            return null;
        }
        try {
            return Class.forName(bestName);
        } catch (ClassNotFoundException thrown) {
            return null;
        }
    }

    private static boolean isLocator(Class<?> candidate, Class<?> backboneElementTypeClass) {
        if (candidate == null || candidate == Object.class || candidate.isArray() || candidate.isPrimitive()) {
            return false;
        }
        if (!Modifier.isPublic(candidate.getModifiers())) {
            return false;
        }
        String name = candidate.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("jdk.")
                || name.startsWith("sun.") || name.startsWith("org.junit.") || name.startsWith("org.hamcrest.")
                || name.startsWith("org.mockito.") || name.startsWith("net.bytebuddy.")
                || name.startsWith("kotlin.") || name.startsWith("scala.")) {
            return false;
        }
        if (candidate == LocatorSelector.class || LocatorSelector.class.isAssignableFrom(candidate)) {
            return false;
        }
        if (candidate.equals(backboneElementTypeClass)) {
            return false;
        }
        Method getter = findMethod(candidate, BACKBONE_ELEMENT_TYPE_GETTER);
        return getter != null && backboneElementTypeClass.isAssignableFrom(getter.getReturnType());
    }

    /** Feeds a foreign object into the provider so that the selector reveals its locator type. */
    private static Class<?> probeLocatorClass() {
        try {
            IContextProvider probeProvider = Mockito.mock(IContextProvider.class);
            Method contextGetter = findMethod(IContextProvider.class, CONTEXT_GETTER);
            if (contextGetter != null) {
                Stubber stubber = Mockito.doReturn(new Object());
                Object target = stubber.when(probeProvider);
                try {
                    contextGetter.invoke(target);
                } catch (InvocationTargetException ignored) {
                    // the stubbing has been recorded
                }
            }
            LocatorSelector probeSelector = new LocatorSelector(probeProvider);
            Method getter = findMethod(LocatorSelector.class, BACKBONE_ELEMENT_TYPE_GETTER);
            if (getter != null) {
                getter.invoke(probeSelector);
            }
        } catch (Throwable thrown) {
            Class<?> probed = castTarget(thrown);
            if (probed != null) {
                return probed;
            }
        }
        return null;
    }

    private static Class<?> castTarget(Throwable thrown) {
        for (Throwable current = thrown; current != null;
             current = current.getCause() == current ? null : current.getCause()) {
            if (!(current instanceof ClassCastException)) {
                continue;
            }
            String message = current.getMessage();
            if (message == null) {
                continue;
            }
            int index = message.lastIndexOf(CAST_MARKER);
            if (index < 0) {
                continue;
            }
            String candidate = message.substring(index + CAST_MARKER.length()).trim();
            int end = candidate.indexOf(';');
            if (end >= 0) {
                candidate = candidate.substring(0, end);
            }
            candidate = candidate.trim();
            try {
                return Class.forName(candidate);
            } catch (ClassNotFoundException ignored) {
                // keep searching
            }
        }
        return null;
    }

    // ------------------------------------------------------------------- search of the project

    private static List<Class<?>> scanProjectClasses() {
        List<Class<?>> result = new ArrayList<Class<?>>();
        ClassLoader classLoader = LocatorSelector.class.getClassLoader();
        if (classLoader == null) {
            classLoader = ClassLoader.getSystemClassLoader();
        }
        try {
            Enumeration<URL> resources = classLoader.getResources(PROJECT_PACKAGE_PATH);
            while (resources.hasMoreElements()) {
                collect(resources.nextElement(), result, classLoader);
            }
        } catch (Throwable ignored) {
            // ignore unreadable locations
        }
        return result;
    }

    private static void collect(URL url, List<Class<?>> result, ClassLoader classLoader) {
        try {
            String protocol = url.getProtocol();
            if ("file".equals(protocol)) {
                collectFromDirectory(new File(url.toURI()), PROJECT_PACKAGE, result, classLoader);
            } else if ("jar".equals(protocol)) {
                String specification = url.getFile();
                int separator = specification.indexOf("!/");
                String path = separator >= 0 ? specification.substring(0, separator) : specification;
                if (path.startsWith("file:")) {
                    path = path.substring("file:".length());
                }
                path = URLDecoder.decode(path, "UTF-8");
                File file = new File(path);
                if (file.isDirectory()) {
                    collectFromDirectory(file, PROJECT_PACKAGE, result, classLoader);
                } else if (file.isFile()) {
                    JarFile jarFile = new JarFile(file);
                    try {
                        Enumeration<JarEntry> entries = jarFile.entries();
                        while (entries.hasMoreElements()) {
                            String entry = entries.nextElement().getName();
                            if (entry.startsWith(PROJECT_PACKAGE_PATH) && entry.endsWith(CLASS_EXTENSION)) {
                                load(entry.substring(0, entry.length() - CLASS_EXTENSION.length())
                                        .replace('/', '.'), result, classLoader);
                            }
                        }
                    } finally {
                        jarFile.close();
                    }
                }
            }
        } catch (Throwable ignored) {
            // ignore unreadable locations
        }
    }

    private static void collectFromDirectory(File directory, String packageName, List<Class<?>> result,
                                             ClassLoader classLoader) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (int i = 0; i < files.length; i++) {
            File file = files[i];
            if (file.isDirectory()) {
                collectFromDirectory(file, packageName + "." + file.getName(), result, classLoader);
            } else if (file.getName().endsWith(CLASS_EXTENSION)) {
                load(packageName + "." + file.getName().substring(0, file.getName().length()
                        - CLASS_EXTENSION.length()), result, classLoader);
            }
        }
    }

    private static void load(String className, List<Class<?>> result, ClassLoader classLoader) {
        try {
            result.add(Class.forName(className, false, classLoader));
        } catch (Throwable ignored) {
            // not loadable - skip it
        }
    }
}
// the test above fails with the following error: ... (fixed)
