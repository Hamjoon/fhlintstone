package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CodeSystemAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache}.
     *
     *  The cache stores explicit mappings from model objects (e.g. a
     *  {@link ConceptDefinitionComponent}) to the accessor that should be
     *  returned.  For any unknown object it throws {@link IllegalArgumentException}
     *  – this makes the test fail fast if the accessor under test asks for an
     *  accessor we never prepared.
     *  --------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new IdentityHashMap<>();

        /** Register a mapping. */
        <T extends IAccessor> void register(Object modelObject, T accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            IAccessor a = map.get(modelObject);
            if (a == null) {
                throw new IllegalArgumentException("No accessor registered for " + modelObject);
            }
            return a;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            IAccessor a = getAccessor(modelObject);
            if (!accessorType.isInstance(a)) {
                throw new IllegalArgumentException(
                        "Registered accessor is not of type " + accessorType.getSimpleName());
            }
            return (T) a;
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a very small {@link IConceptDefinitionComponentAccessor}
     *  using a dynamic proxy.  All method calls return {@code Optional.empty()}
     *  or an empty {@link ImmutableList}.  This is sufficient for the
     *  {@code getConcept()} test which only checks that the proxy instance
     *  returned by the cache is propagated unchanged.
     *  --------------------------------------------------------------------- */
    private static IConceptDefinitionComponentAccessor createDummyConceptAccessor(
            ConceptDefinitionComponent component) {

        InvocationHandler handler = (proxy, method, args) -> {
            // Return empty Optional for any method returning Optional
            if (method.getReturnType().equals(Optional.class)) {
                return Optional.empty();
            }
            // Return empty ImmutableList for any method returning ImmutableList
            if (method.getReturnType().equals(ImmutableList.class)) {
                return ImmutableList.of();
            }
            // For equals / hashCode / toString delegate to the proxy instance
            if (method.getName().equals("equals")) {
                return proxy == args[0];
            }
            if (method.getName().equals("hashCode")) {
                return System.identityHashCode(proxy);
            }
            if (method.getName().equals("toString")) {
                return "DummyConceptAccessor[" + component.getCode() + "]";
            }
            // Anything else – return null (should never be called in our tests)
            return null;
        };

        return (IConceptDefinitionComponentAccessor) Proxy.newProxyInstance(
                IConceptDefinitionComponentAccessor.class.getClassLoader(),
                new Class[]{IConceptDefinitionComponentAccessor.class},
                handler);
    }

    /** -----------------------------------------------------------------------
     *  Common builder for a {@link CodeSystemAccessorR4B} with a fresh cache.
     *  --------------------------------------------------------------------- */
    private CodeSystemAccessorR4B buildAccessor(CodeSystem cs, SimpleAccessorCache cache) {
        return new CodeSystemAccessorR4B(cache, cs);
    }

    /* -----------------------------------------------------------------------
     *  Tests for {@link CodeSystemAccessorR4B#getName()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getName_returnsNameWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getName();

        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void getName_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no name set
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getName();

        assertFalse("Name should be absent", result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Tests for {@link CodeSystemAccessorR4B#getUrl()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getUrl_returnsUrlWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/fhir/CodeSystem/test");
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getUrl();

        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test", result.get());
    }

    @Test
    public void getUrl_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no URL set
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getUrl();

        assertFalse(result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Tests for {@link CodeSystemAccessorR4B#getDescription()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getDescription_returnsDescriptionWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test code system");
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getDescription();

        assertTrue(result.isPresent());
        assertEquals("A test code system", result.get());
    }

    @Test
    public void getDescription_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no description
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        Optional<String> result = accessor.getDescription();

        assertFalse(result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Tests for {@link CodeSystemAccessorR4B#getConcept()}
     *  -------------------------------------------------------------------- */

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        CodeSystem cs = new CodeSystem(); // no concepts added
        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
        // the list must be immutable – trying to add throws UnsupportedOperationException
        try {
            concepts.add(null);
            fail("Expected UnsupportedOperationException when mutating the returned list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    @Test
    public void getConcept_returnsAllConceptAccessorsInOrder() {
        // Prepare a CodeSystem with two concept components
        CodeSystem cs = new CodeSystem();
        ConceptDefinitionComponent c1 = new ConceptDefinitionComponent();
        c1.setCode("c1");
        c1.setDisplay("First");
        ConceptDefinitionComponent c2 = new ConceptDefinitionComponent();
        c2.setCode("c2");
        c2.setDisplay("Second");
        cs.addConcept(c1);
        cs.addConcept(c2);

        // Prepare a cache that returns a distinct dummy accessor for each component
        SimpleAccessorCache cache = new SimpleAccessorCache();
        IConceptDefinitionComponentAccessor acc1 = createDummyConceptAccessor(c1);
        IConceptDefinitionComponentAccessor acc2 = createDummyConceptAccessor(c2);
        cache.register(c1, acc1);
        cache.register(c2, acc2);

        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        assertThat(result, hasSize(2));
        // Verify order is preserved and the exact objects from the cache are returned
        assertSame("First accessor should be the one registered for c1", acc1, result.get(0));
        assertSame("Second accessor should be the one registered for c2", acc2, result.get(1));
    }

    @Test
    public void getConcept_throwsWhenCacheMissingMapping() {
        // One concept, but we deliberately do NOT register it in the cache
        CodeSystem cs = new CodeSystem();
        ConceptDefinitionComponent c = new ConceptDefinitionComponent();
        c.setCode("orphan");
        cs.addConcept(c);

        SimpleAccessorCache cache = new SimpleAccessorCache(); // empty cache
        CodeSystemAccessorR4B accessor = buildAccessor(cs, cache);

        try {
            accessor.getConcept();
            fail("Expected IllegalArgumentException because the cache has no mapping for the concept");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("No accessor registered"));
        }
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case: constructor arguments validation
     *  -------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCacheIsNull() {
        new CodeSystemAccessorR4B(null, new CodeSystem());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsWhenCodeSystemIsNull() {
        SimpleAccessorCache cache = new SimpleAccessorCache();
        new CodeSystemAccessorR4B(cache, null);
    }
}
