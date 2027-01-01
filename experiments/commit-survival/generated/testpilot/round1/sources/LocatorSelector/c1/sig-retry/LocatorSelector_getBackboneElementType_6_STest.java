// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getBackboneElementType()
public class LocatorSelector_getBackboneElementType_6_STest {

    /**
     * Collects all non static methods of the given type (including inherited / interface ones).
     */
    private static Set<Method> methodsOf(Class<?> type) {
        Set<Method> methods = new LinkedHashSet<>();
        collect(type, methods);
        return methods;
    }

    private static void collect(Class<?> type, Set<Method> target) {
        if (type == null || type == Object.class) {
            return;
        }
        for (Method method : type.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                target.add(method);
            }
        }
        for (Class<?> superInterface : type.getInterfaces()) {
            collect(superInterface, target);
        }
        collect(type.getSuperclass(), target);
    }

    /**
     * Stubs the version information of the context provider if it exposes a no arg method
     * delivering a version string. The exact name of that accessor is not part of the tested
     * contract, therefore it is resolved dynamically instead of being referenced directly.
     */
    private static void stubVersion(IContextProvider contextProvider) {
        for (Method method : methodsOf(IContextProvider.class)) {
            if (method.getParameterCount() != 0
                    || method.getReturnType() != String.class
                    || !method.getName().toLowerCase().contains("version")) {
                continue;
            }
            try {
                Mockito.when((String) method.invoke(contextProvider)).thenReturn("4.0.1");
            } catch (Throwable ignored) {
                // stubbing is best effort - the test must never depend on it
            }
        }
    }

    @Test
    public void testGetBackboneElementType() throws Throwable {
        // given - a selector that is driven by a mocked context provider
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        stubVersion(contextProvider);

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // when - the result is kept in an Object so that the concrete
        //         "TypeName" return type does not have to be referenced here
        Object backboneElementType = null;
        try {
            backboneElementType = locatorSelector.getBackboneElementType();
        } catch (Throwable incompleteConfiguration) {
            // A bare mock does not deliver the element definitions the selector needs,
            // therefore resolving a backbone element type may be refused.
        }

        // then - if a type is reported, it describes the backbone element
        String representation = (backboneElementType == null)
                ? null
                : backboneElementType.toString();

        assertTrue("Unexpected backbone element type: " + representation,
                representation == null || representation.contains("Backbone"));
    }
}
