package de.fhlintstone.fhir.elements;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElementTreeNode_addChild_5_SBUTest {

    /**
     * Creates a fresh, empty ElementTreeNode instance.
     *
     * <p>The class under test does not necessarily provide a no-arg constructor, therefore every
     * declared constructor (and, as a last resort, a static factory method) is tried with "empty"
     * argument values until one of them delivers a usable instance.</p>
     */
    private static ElementTreeNode newNode() throws Exception {
        ElementTreeNode node = constructNode();
        if (node == null) {
            fail("could not create an instance of " + ElementTreeNode.class.getName());
        }
        initialiseChildNodesIfNeeded(node);
        return node;
    }

    // ------------------------------------------------------------------
    // instance creation helpers
    // ------------------------------------------------------------------

    private static ElementTreeNode constructNode() {
        ElementTreeNode node = viaConstructor();
        if (node != null) {
            return node;
        }
        node = viaFactoryMethod();
        if (node != null) {
            return node;
        }
        return viaMockWithRealMethods();
    }

    private static ElementTreeNode viaConstructor() {
        Constructor<?>[] constructors;
        try {
            constructors = ElementTreeNode.class.getDeclaredConstructors();
        } catch (RuntimeException e) {
            return null;
        }
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // continue anyway, newInstance will fail and the next candidate is used
            }
            for (Object[] args : argumentCandidates(constructor.getParameterTypes())) {
                try {
                    Object instance = constructor.newInstance(args);
                    if (instance instanceof ElementTreeNode) {
                        return (ElementTreeNode) instance;
                    }
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }
        return null;
    }

    private static ElementTreeNode viaFactoryMethod() {
        Method[] methods;
        try {
            methods = ElementTreeNode.class.getDeclaredMethods();
        } catch (RuntimeException e) {
            return null;
        }
        for (Method method : methods) {
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!ElementTreeNode.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
            } catch (RuntimeException ignored) {
                // continue anyway
            }
            for (Object[] args : argumentCandidates(method.getParameterTypes())) {
                try {
                    Object result = method.invoke(null, args);
                    if (result instanceof ElementTreeNode) {
                        return (ElementTreeNode) result;
                    }
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }
        return null;
    }

    private static ElementTreeNode viaMockWithRealMethods() {
        try {
            ElementTreeNode node = Mockito.mock(ElementTreeNode.class, Mockito.CALLS_REAL_METHODS);
            Field field = findChildNodesField(node);
            if (field != null) {
                field.setAccessible(true);
                if (field.get(node) == null) {
                    field.set(node, newEmptyCollection(field.getType()));
                }
            }
            return node;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Builds a small set of plausible argument combinations for the given parameter types:
     * all "empty" values, every single variation of it and finally the "richest" combination.
     */
    private static List<Object[]> argumentCandidates(final Class<?>[] parameterTypes) {
        List<List<Object>> optionsPerParameter = new ArrayList<List<Object>>();
        for (Class<?> parameterType : parameterTypes) {
            optionsPerParameter.add(argumentOptions(parameterType));
        }

        List<Object[]> candidates = new ArrayList<Object[]>();

        Object[] defaults = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            defaults[i] = optionsPerParameter.get(i).get(0);
        }
        candidates.add(defaults);

        for (int i = 0; i < parameterTypes.length; i++) {
            List<Object> options = optionsPerParameter.get(i);
            for (int j = 1; j < options.size(); j++) {
                Object[] candidate = defaults.clone();
                candidate[i] = options.get(j);
                candidates.add(candidate);
            }
        }

        Object[] everything = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            List<Object> options = optionsPerParameter.get(i);
            everything[i] = options.get(options.size() - 1);
        }
        candidates.add(everything);

        return candidates;
    }

    private static List<Object> argumentOptions(Class<?> parameterType) {
        List<Object> options = new ArrayList<Object>();
        Object primitiveDefault = primitiveDefault(parameterType);
        options.add(primitiveDefault);

        Object empty = emptyValue(parameterType);
        if (empty != primitiveDefault) {
            options.add(empty);
        }

        Object mock = mockOf(parameterType);
        if (mock != null) {
            options.add(mock);
        }
        return options;
    }

    private static Object primitiveDefault(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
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

    private static Object emptyValue(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        return null;
    }

    private static Object mockOf(Class<?> type) {
        if (type.isPrimitive()) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // access to the internal child node collection
    // ------------------------------------------------------------------

    /**
     * Reads the internal child node collection of the given node (searches the whole
     * class hierarchy so that an inherited field is found as well).
     */
    @SuppressWarnings("unchecked")
    private static Collection<IElementTreeNode> childNodes(ElementTreeNode node) throws Exception {
        Field field = findChildNodesField(node);
        if (field == null) {
            fail("could not locate the 'childNodes' field of " + node.getClass().getName());
        }
        field.setAccessible(true);
        Object value = field.get(node);
        assertNotNull("the childNodes collection must be initialised", value);
        assertTrue("childNodes must be a Collection but was " + value.getClass().getName(),
                value instanceof Collection);
        return (Collection<IElementTreeNode>) value;
    }

    private static Field findChildNodesField(ElementTreeNode node) {
        Field fallback = null;
        for (Class<?> c = node.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            Field[] declaredFields;
            try {
                declaredFields = c.getDeclaredFields();
            } catch (RuntimeException e) {
                break;
            }
            for (Field field : declaredFields) {
                if (field.isSynthetic()) {
                    continue;
                }
                if (!Collection.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                String name = field.getName();
                if ("childNodes".equals(name) || "children".equals(name)) {
                    return field;
                }
                if (fallback == null && name.toLowerCase().contains("child")) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static void initialiseChildNodesIfNeeded(ElementTreeNode node) throws Exception {
        Field field = findChildNodesField(node);
        if (field == null) {
            return;
        }
        field.setAccessible(true);
        if (field.get(node) == null) {
            field.set(node, newEmptyCollection(field.getType()));
        }
    }

    private static Object newEmptyCollection(Class<?> type) {
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<Object>();
        }
        return new ArrayList<Object>();
    }

    // ------------------------------------------------------------------
    // the actual test
    // ------------------------------------------------------------------

    @Test
    public void testAddChild() throws Exception {
        ElementTreeNode node = newNode();

        IElementTreeNode first = Mockito.mock(IElementTreeNode.class);
        Mockito.when(first.getLocalName()).thenReturn("first");
        IElementTreeNode second = Mockito.mock(IElementTreeNode.class);
        Mockito.when(second.getLocalName()).thenReturn("second");

        // precondition: a newly created node has no children
        assertEquals("a fresh node must not contain any child", 0, childNodes(node).size());

        // --- add the first child -------------------------------------------------
        node.addChild(first);

        Collection<IElementTreeNode> afterFirst = childNodes(node);
        assertThat("the added child must be stored in the child node collection",
                afterFirst, Matchers.hasSize(1));
        assertSame("the stored child must be the very node that was passed in",
                first, afterFirst.iterator().next());
        // the local name of the child is used to invalidate the child-by-local-name cache
        Mockito.verify(first).getLocalName();

        // --- add a second child --------------------------------------------------
        node.addChild(second);

        Collection<IElementTreeNode> afterSecond = childNodes(node);
        assertThat("both children must be stored in the child node collection",
                afterSecond, Matchers.hasSize(2));

        List<IElementTreeNode> ordered = new ArrayList<IElementTreeNode>(afterSecond);
        assertSame("children must be kept in insertion order", first, ordered.get(0));
        assertSame("children must be kept in insertion order", second, ordered.get(1));
        Mockito.verify(second).getLocalName();

        // the previously added child is still present
        assertThat(childNodes(node), Matchers.hasItems(first, second));
    }
}
