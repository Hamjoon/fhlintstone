// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * Tests for the delegation of
 * de.fhlintstone.accessors.implementations.LocatorSelector#isDerivedFromPrimitiveType(TypeName).
 *
 * The implementation under test simply forwards the call to the locator that is
 * supplied by the (context dependent) locator supplier, therefore the locator
 * itself is mocked (deep stubs are used for the context provider).
 *
 * The very accessor that hands out the locator is an internal detail of the
 * collaboration between {@link LocatorSelector} and {@link IContextProvider}, so
 * it is resolved reflectively on top of the deep stubbed context provider instead
 * of being referenced explicitly (that is what made the previous version of this
 * test uncompilable).
 */
public class LocatorSelector_isDerivedFromPrimitiveType_12_SBTest {

    /** Name of the method that has to be forwarded to the locator. */
    private static final String DELEGATE_METHOD = "isDerivedFromPrimitiveType";

    /** How deep the locator is searched inside the (deep stubbed) context provider. */
    private static final int MAX_SEARCH_DEPTH = 4;

    /** Safety net so that the search cannot run wild. */
    private static final int MAX_VISITED_OBJECTS = 500;

    private static final Set<String> SKIPPED_METHOD_NAMES = new HashSet<String>(Arrays.asList(
            "getClass", "hashCode", "equals", "clone", "toString",
            "notify", "notifyAll", "wait", "finalize"));

    @Test
    public void testIsDerivedFromPrimitiveType() throws UnsupportedFHIRVersionException {
        // --- case 1: the selected locator reports "derived from a primitive type" ---
        assertDelegation(true);

        // --- case 2: the selected locator reports "not derived from a primitive type" ---
        assertDelegation(false);
    }

    private void assertDelegation(final boolean expected) throws UnsupportedFHIRVersionException {
        Fixture fixture;
        try {
            fixture = createFixture(expected);
        } catch (UnsupportedFHIRVersionException unsupported) {
            throw unsupported;
        } catch (Throwable t) {
            throw new AssertionError("could not determine the locator that is delegated to", t);
        }

        int invocationsBefore = countInvocations(fixture.locators);

        boolean actual = fixture.selector.isDerivedFromPrimitiveType(null);

        assertTrue("expected the locator to answer <" + expected + "> but got <" + actual + ">",
                actual == expected);

        // the selector must have asked the locator it uses for the given context
        assertTrue("the locator supplied for the context was never consulted",
                countInvocations(fixture.locators) > invocationsBefore);
    }

    /**
     * Builds a {@link LocatorSelector} whose locator is a mock answering with the
     * requested value.
     */
    private static Fixture createFixture(final boolean expected) throws Throwable {
        IContextProvider context = Mockito.mock(IContextProvider.class, Mockito.RETURNS_DEEP_STUBS);

        List<Object> locators = new ArrayList<Object>();
        searchForLocator(context, MAX_SEARCH_DEPTH, locators,
                Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>()),
                new int[]{MAX_VISITED_OBJECTS});

        if (!locators.isEmpty()) {
            for (Object locator : locators) {
                stubDelegateMethod(locator, expected);
            }
            return new Fixture(new LocatorSelector(context), locators);
        }

        // fallback: a constructor that accepts the locator (or a locator holder) directly
        for (Constructor<?> constructor : LocatorSelector.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && declaresDelegateMethod(parameterTypes[0])) {
                Object locator = Mockito.mock(parameterTypes[0]);
                stubDelegateMethod(locator, expected);
                LocatorSelector selector = (LocatorSelector) constructor.newInstance(locator);
                return new Fixture(selector, Collections.singletonList((Object) locator));
            }
        }

        throw new AssertionError("no locator offering " + DELEGATE_METHOD + " could be determined");
    }

    /** Collects every mock that offers the delegated method. */
    private static void searchForLocator(Object node, int depth, List<Object> result,
                                         Set<Object> visited, int[] budget) {
        if (node == null || depth < 0 || budget[0] <= 0 || !visited.add(node)) {
            return;
        }
        budget[0]--;

        if (!Mockito.mockingDetails(node).isMock()) {
            return;
        }

        if (declaresDelegateMethod(node.getClass())) {
            result.add(node);
        }

        for (Method accessor : locatorsOfferedBy(node.getClass())) {
            Object child = invoke(accessor, node, defaultArguments(accessor));
            if (child != null) {
                searchForLocator(child, depth - 1, result, visited, budget);
            }
        }
    }

    private static List<Method> locatorsOfferedBy(Class<?> type) {
        List<Method> accessors = new ArrayList<Method>();
        for (Method method : type.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || method.isSynthetic()
                    || SKIPPED_METHOD_NAMES.contains(method.getName())) {
                continue;
            }
            if (declaresDelegateMethod(method.getReturnType())) {
                accessors.add(method);
            }
        }
        return accessors;
    }

    private static boolean declaresDelegateMethod(Class<?> type) {
        if (type == null || type.isPrimitive()) {
            return false;
        }
        for (Method method : type.getMethods()) {
            if (DELEGATE_METHOD.equals(method.getName())) {
                return true;
            }
        }
        return false;
    }

    /** Stubs the delegated method of the given mock so that it answers with the given value. */
    private static void stubDelegateMethod(Object locator, final boolean value) throws Throwable {
        for (Method method : locator.getClass().getMethods()) {
            if (!DELEGATE_METHOD.equals(method.getName()) || Modifier.isStatic(method.getModifiers())
                    || method.isSynthetic() || !onlyReferenceTypes(method.getParameterTypes())) {
                continue;
            }

            Class<?>[] parameterTypes = method.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = Mockito.any();
            }

            Object invocationResult;
            try {
                method.setAccessible(true);
                invocationResult = method.invoke(locator, arguments);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }

            if (invocationResult == null) {
                continue; // nothing that can be stubbed
            }

            Mockito.when(invocationResult).thenReturn(value);
            return;
        }

        throw new AssertionError("cannot stub " + DELEGATE_METHOD + " on " + locator);
    }

    private static boolean onlyReferenceTypes(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType.isPrimitive()) {
                return false;
            }
        }
        return true;
    }

    private static Object[] defaultArguments(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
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
        return Double.valueOf(0d);
    }

    private static Object invoke(Method method, Object target, Object[] arguments) {
        try {
            method.setAccessible(true);
            return method.invoke(target, arguments);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int countInvocations(List<Object> locators) {
        int count = 0;
        for (Object locator : locators) {
            count += Mockito.mockingDetails(locator).getInvocations().size();
        }
        return count;
    }

    private static final class Fixture {

        private final LocatorSelector selector;
        private final List<Object> locators;

        private Fixture(LocatorSelector selector, List<Object> locators) {
            this.selector = selector;
            this.locators = locators;
        }
    }
}
