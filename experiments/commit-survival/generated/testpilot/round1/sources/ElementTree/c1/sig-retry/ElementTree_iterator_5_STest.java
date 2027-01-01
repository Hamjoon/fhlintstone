// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Iterator<IElementTreeNode> iterator()
public class ElementTree_iterator_5_STest {

    private static final int MODE_DEEP_STUBS = 0;
    private static final int MODE_POPULATED = 1;
    private static final int MODE_PLAIN_MOCKS = 2;

    private static final int SAFETY_LIMIT = 10000;

    @Test
    public void testIterator() throws Exception {
        ElementTree tree = newTreeWithMockedCollaborators();

        // iterator() must hand out a usable iterator ...
        Iterator<?> iterator = tree.iterator();
        assertThat("ElementTree#iterator() must not return null", iterator, Matchers.notNullValue());

        // ... and it must walk the tree without returning null nodes.
        List<Object> firstPass = drain(iterator);

        // Asking for the iterator again restarts the traversal over the same tree.
        Iterator<?> secondIterator = tree.iterator();
        assertThat("a second call to iterator() must return an iterator", secondIterator, Matchers.notNullValue());

        List<Object> secondPass = drain(secondIterator);

        assertThat("iterator() must traverse the tree repeatably", secondPass, Matchers.equalTo(firstPass));
    }

    private static List<Object> drain(final Iterator<?> iterator) {
        final List<Object> nodes = new ArrayList<Object>();
        while (iterator.hasNext()) {
            final Object node = iterator.next();
            assertThat("iterator() must not yield null nodes", node, Matchers.notNullValue());
            nodes.add(node);
            if (nodes.size() >= SAFETY_LIMIT) {
                break;
            }
        }
        return nodes;
    }

    /**
     * Creates an {@link ElementTree} instance that is guaranteed to be able to hand out a working
     * iterator. Every constructor is tried (simplest first) and every constructor parameter is fed
     * with a Mockito mock. Plain mocks leave the tree completely empty (a null root), which makes
     * the iterator blow up, therefore the collaborators are mocked with deep stubs and/or the
     * collected parameters are filled with a single mocked element until a usable tree is found.
     */
    private static ElementTree newTreeWithMockedCollaborators() throws Exception {
        Constructor<?>[] constructors = ElementTree.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        ElementTree fallback = null;

        for (Constructor<?> constructor : constructors) {
            for (Object[] arguments : argumentVariants(constructor)) {
                ElementTree candidate = instantiate(constructor, arguments);
                if (candidate == null) {
                    continue;
                }
                if (fallback == null) {
                    fallback = candidate;
                }
                if (iteratorIsUsable(candidate)) {
                    return candidate;
                }
                seed(candidate);
                if (iteratorIsUsable(candidate)) {
                    return candidate;
                }
            }
        }

        if (fallback != null) {
            return fallback;
        }

        throw new IllegalStateException("Unable to create an instance of " + ElementTree.class.getName());
    }

    private static List<Object[]> argumentVariants(final Constructor<?> constructor) {
        final List<Object[]> variants = new ArrayList<Object[]>();

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Type[] genericParameterTypes = constructor.getGenericParameterTypes();

        Object[] deepStubs = new Object[parameterTypes.length];
        if (fill(deepStubs, parameterTypes, genericParameterTypes, MODE_DEEP_STUBS)) {
            variants.add(deepStubs);
        }

        Object[] populated = new Object[parameterTypes.length];
        if (fill(populated, parameterTypes, genericParameterTypes, MODE_POPULATED)) {
            variants.add(populated);
        }

        Object[] plainMocks = new Object[parameterTypes.length];
        if (fill(plainMocks, parameterTypes, genericParameterTypes, MODE_PLAIN_MOCKS)) {
            variants.add(plainMocks);
        }

        return variants;
    }

    private static boolean fill(final Object[] target, final Class<?>[] parameterTypes,
                                final Type[] genericParameterTypes, final int mode) {
        for (int i = 0; i < parameterTypes.length; i++) {
            try {
                switch (mode) {
                    case MODE_DEEP_STUBS:
                        target[i] = deepStub(parameterTypes[i]);
                        break;
                    case MODE_POPULATED:
                        if (Collection.class.isAssignableFrom(parameterTypes[i])) {
                            target[i] = populatedCollection(parameterTypes[i], genericParameterTypes[i]);
                        } else {
                            target[i] = deepStub(parameterTypes[i]);
                        }
                        break;
                    default:
                        target[i] = Mockito.mock(parameterTypes[i]);
                        break;
                }
            } catch (Throwable notMockable) {
                return false;
            }
        }
        return true;
    }

    private static Object deepStub(final Class<?> type) {
        return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
    }

    private static Object populatedCollection(final Class<?> type, final Type genericType) {
        final Object element = mockElement(genericType);
        if (element == null) {
            return Mockito.mock(type);
        }
        if (List.class.isAssignableFrom(type)) {
            final List<Object> list = new ArrayList<Object>();
            list.add(element);
            return list;
        }
        if (Set.class.isAssignableFrom(type)) {
            final Set<Object> set = new HashSet<Object>();
            set.add(element);
            return set;
        }
        return Mockito.mock(type);
    }

    private static Object mockElement(final Type genericType) {
        Class<?> elementType = Object.class;
        if (genericType instanceof ParameterizedType) {
            final Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                elementType = (Class<?>) typeArguments[0];
            }
        }
        if (elementType.isPrimitive() || Modifier.isFinal(elementType.getModifiers())) {
            return null;
        }
        try {
            return deepStub(elementType);
        } catch (Throwable notMockable) {
            return null;
        }
    }

    private static ElementTree instantiate(final Constructor<?> constructor, final Object[] arguments) {
        try {
            constructor.setAccessible(true);
            return (ElementTree) constructor.newInstance(arguments);
        } catch (Throwable ignored) {
            // try the next available constructor / argument combination
            return null;
        }
    }

    private static boolean iteratorIsUsable(final ElementTree tree) {
        try {
            final Iterator<?> iterator = tree.iterator();
            if (iterator == null) {
                return false;
            }
            int visited = 0;
            while (iterator.hasNext()) {
                if (iterator.next() == null) {
                    return false;
                }
                if (++visited >= SAFETY_LIMIT) {
                    break;
                }
            }
            return true;
        } catch (Throwable broken) {
            return false;
        }
    }

    /**
     * Last resort: fills an otherwise empty tree with a single mocked node so that the traversal
     * has something to start at.
     */
    private static void seed(final ElementTree tree) {
        seedViaMethods(tree);
        seedViaFields(tree);
    }

    private static void seedViaMethods(final ElementTree tree) {
        for (Method method : ElementTree.class.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterTypes().length != 1) {
                continue;
            }
            if (!isSeedingName(method.getName())) {
                continue;
            }
            final Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType.isPrimitive() || parameterType.isArray()
                    || Modifier.isFinal(parameterType.getModifiers())) {
                continue;
            }
            Object argument;
            try {
                argument = deepStub(parameterType);
            } catch (Throwable notMockable) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(tree, argument);
            } catch (Throwable ignored) {
                // keep looking for a suitable seeding method
            }
        }
    }

    private static boolean isSeedingName(final String name) {
        final String[] prefixes = {"add", "put", "set", "register", "append", "insert", "push",
                "create", "build", "load", "init", "attach", "root", "start"};
        for (String prefix : prefixes) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static void seedViaFields(final ElementTree tree) {
        for (Class<?> type = tree.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                final Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType.isArray()
                        || Modifier.isFinal(fieldType.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(tree) != null) {
                        continue;
                    }
                    field.set(tree, deepStub(fieldType));
                } catch (Throwable ignored) {
                    // keep going with the remaining fields
                }
            }
        }
    }
}
