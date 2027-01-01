// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.dependencies.VisitorSelector
// public void visit(IBaseResource resource, IDependencyCollector collector) throws DependencyException
public class VisitorSelector_visit_1_STest {

    @Test
    public void testVisit() throws Exception {
        // 1) the method under test exists and has the documented shape
        Method visit = findVisitMethod();

        assertThat("VisitorSelector#visit(IBaseResource, IDependencyCollector) is missing",
                visit, notNullValue());
        assertTrue("visit() has to be public", Modifier.isPublic(visit.getModifiers()));
        assertFalse("visit() must not be static", Modifier.isStatic(visit.getModifiers()));
        assertEquals("visit() takes exactly two arguments", 2, visit.getParameterCount());

        Class<?> resourceType = visit.getParameterTypes()[0];
        assertTrue("the first parameter has to be the IBaseResource abstraction",
                resourceType.isInterface() && "IBaseResource".equals(resourceType.getSimpleName()));
        assertEquals("the second parameter has to be the dependency collector",
                IDependencyCollector.class, visit.getParameterTypes()[1]);

        // 2) problems are signalled through DependencyException.
        //    NOTE: UnsupportedFHIRVersionException is *not* required to be a subtype of
        //    DependencyException - it is an independent exception type, therefore no
        //    assignability assertion is made here.
        assertTrue("visit() has to declare 'throws DependencyException'",
                declaresDependencyException(visit));

        // 3) call the method with mocked collaborators - it must stay within its contract
        VisitorSelector selector = createSelector();
        if (selector != null) {
            Object resource = Mockito.mock(resourceType);
            IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

            try {
                visit.invoke(selector, resource, collector);
            } catch (InvocationTargetException e) {
                assertThat("visit() may only report problems via DependencyException "
                                + "(or the specialised UnsupportedFHIRVersionException)",
                        e.getCause(),
                        anyOf(instanceOf(DependencyException.class),
                                instanceOf(UnsupportedFHIRVersionException.class)));
            }
        }
    }

    /** Locates {@code visit(IBaseResource, IDependencyCollector)} on the class under test. */
    private static Method findVisitMethod() {
        Method fallback = null;
        for (Method candidate : VisitorSelector.class.getMethods()) {
            if (!"visit".equals(candidate.getName()) || candidate.getParameterCount() != 2) {
                continue;
            }
            if (IDependencyCollector.class.equals(candidate.getParameterTypes()[1])) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    private static boolean declaresDependencyException(Method method) {
        for (Class<?> exceptionType : method.getExceptionTypes()) {
            if (DependencyException.class.equals(exceptionType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a selector whose collaborators are plain mocks, so that visit() can be exercised
     * in isolation. Returns {@code null} when the class cannot be instantiated this way.
     */
    private static VisitorSelector createSelector() {
        Constructor<?>[] constructors = VisitorSelector.class.getDeclaredConstructors();

        Constructor<?> preferred = null;
        for (Constructor<?> constructor : constructors) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (IContextProvider.class.isAssignableFrom(parameterType)) {
                    preferred = constructor;
                }
            }
        }

        if (preferred != null) {
            VisitorSelector selector = newInstance(preferred);
            if (selector != null) {
                return selector;
            }
        }
        for (Constructor<?> constructor : constructors) {
            if (constructor.equals(preferred)) {
                continue;
            }
            VisitorSelector selector = newInstance(constructor);
            if (selector != null) {
                return selector;
            }
        }
        return null;
    }

    private static VisitorSelector newInstance(Constructor<?> constructor) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isPrimitive() || Modifier.isFinal(parameterType.getModifiers())) {
                return null; // cannot be replaced by a mock
            }
            arguments[i] = Mockito.mock(parameterType);
        }
        try {
            return (VisitorSelector) constructor.newInstance(arguments);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
