// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTree
// public Iterator<IElementTreeNode> iterator()
public class ElementTree_iterator_5_STest {

    @Test
    public void testIterator() throws Exception {
        ElementTree tree = newTreeWithMockedCollaborators();

        // iterator() must hand out a usable iterator ...
        Iterator<?> iterator = tree.iterator();
        assertThat("ElementTree#iterator() must not return null", iterator, Matchers.notNullValue());

        // ... and it must walk the tree without returning null nodes.
        List<Object> firstPass = new ArrayList<Object>();
        while (iterator.hasNext()) {
            Object node = iterator.next();
            assertThat("iterator() must not yield null nodes", node, Matchers.notNullValue());
            firstPass.add(node);
        }

        // Asking for the iterator again restarts the traversal over the same tree.
        Iterator<?> secondIterator = tree.iterator();
        assertThat("a second call to iterator() must return an iterator", secondIterator, Matchers.notNullValue());

        List<Object> secondPass = new ArrayList<Object>();
        while (secondIterator.hasNext()) {
            secondPass.add(secondIterator.next());
        }

        assertThat("iterator() must traverse the tree repeatably", secondPass, Matchers.equalTo(firstPass));
    }

    /**
     * Creates an {@link ElementTree} instance by feeding every constructor parameter with a
     * Mockito mock (collections default to empty, so the resulting tree stays empty but valid).
     * The simplest constructor is tried first; constructors that cannot be satisfied are skipped.
     */
    private static ElementTree newTreeWithMockedCollaborators() throws Exception {
        Constructor<?>[] constructors = ElementTree.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean satisfiable = true;

            for (int i = 0; i < parameterTypes.length && satisfiable; i++) {
                try {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } catch (Throwable notMockable) {
                    satisfiable = false;
                }
            }

            if (!satisfiable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ElementTree) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next available constructor
            }
        }

        throw new IllegalStateException("Unable to create an instance of " + ElementTree.class.getName());
    }
}
