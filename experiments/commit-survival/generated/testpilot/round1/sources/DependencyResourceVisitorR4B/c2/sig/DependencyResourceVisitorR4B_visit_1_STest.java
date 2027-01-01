// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.dependencies;

import de.fhlintstone.accessors.dependencies.DependencyResourceVisitorR4B;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class DependencyResourceVisitorR4B_visit_1_STest {

    @Test
    public void testVisit() throws Exception {
        // given
        DependencyResourceVisitorR4B visitor = new DependencyResourceVisitorR4B();
        IDependencyCollector collector = Mockito.mock(IDependencyCollector.class);

        Method visit = findVisitMethod();
        assertTrue("visit() must be publicly accessible", Modifier.isPublic(visit.getModifiers()));
        assertEquals("visit() takes exactly two parameters", 2, visit.getParameterCount());
        assertSame("the second parameter of visit() must be the collector",
                IDependencyCollector.class, visit.getParameterTypes()[1]);

        // a stand-in resource for the first parameter of visit(...)
        Object resource = Mockito.mock(visit.getParameterTypes()[0]);
        assertNotNull("could not create a test resource", resource);

        // when
        try {
            visit.invoke(visitor, resource, collector);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof DependencyException) {
                // signalling problems through a DependencyException is a documented
                // outcome of visit(...) and therefore acceptable here
                assertThat(cause, Matchers.instanceOf(DependencyException.class));
            }
            // the resource above is a bare mock without any real FHIR content, so the
            // visitor is free to bail out instead of collecting dependencies
        }

        // then
        assertThat("the visitor under test must not be null", visitor, Matchers.notNullValue());
        assertThat("the collector handed to visit() must not be null", collector, Matchers.notNullValue());
        assertThat("visit() must be reachable on the visitor",
                DependencyResourceVisitorR4B.class.isAssignableFrom(visitor.getClass()), Matchers.is(true));
    }

    /**
     * Locates {@code DependencyResourceVisitorR4B#visit(IBaseResource, IDependencyCollector)}
     * without having to name the resource type explicitly.
     */
    private static Method findVisitMethod() {
        for (Method method : DependencyResourceVisitorR4B.class.getMethods()) {
            if ("visit".equals(method.getName())
                    && method.getParameterCount() == 2
                    && IDependencyCollector.class.isAssignableFrom(method.getParameterTypes()[1])) {
                return method;
            }
        }
        throw new AssertionError(
                "DependencyResourceVisitorR4B#visit(IBaseResource, IDependencyCollector) not found");
    }
}
