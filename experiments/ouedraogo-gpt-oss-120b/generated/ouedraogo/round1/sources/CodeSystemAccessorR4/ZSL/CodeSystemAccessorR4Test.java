package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4Test {

    /**
     * Simple {@link IAccessorCache} implementation that stores a mapping from a model object
     * to a pre‑created accessor instance.  It is deliberately tiny – only the methods used
     * by {@link CodeSystemAccessorR4#getConcept()} are needed.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        private final Map<Object, Object> map = new HashMap<>();

        /** registers a model‑object → accessor mapping */
        void put(Object modelObject, Object accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return (IAccessor) map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            Object accessor = map.get(modelObject);
            if (accessor == null) {
                return null;
            }
            return accessorType.cast(accessor);
        }
    }

    /**
     * Creates a dynamic proxy that implements {@link IConceptDefinitionComponentAccessor}
     * (and therefore also {@link de.fhlintstone.accessors.model.IBackboneElementAccessor}
     * and {@link IAccessor}) without having to know the full method list of the
     * interface hierarchy.  All methods return neutral values: {@code Optional.empty()}
     * for {@link Optional}, an empty {@link ImmutableList} for list returns, and {@code null}
     * otherwise.
     */
    private static IConceptDefinitionComponentAccessor createConceptAccessorProxy() {
        InvocationHandler handler = (proxy, method, args) -> {
            Class<?> ret = method.getReturnType();
            if (Optional.class.isAssignableFrom(ret)) {
                return Optional.empty();
            }
            if (ImmutableList.class.isAssignableFrom(ret)) {
                return ImmutableList.of();
            }
            // For methods returning primitives we return the default value (0 / false)
            if (ret.isPrimitive()) {
                if (ret == boolean.class) {
                    return false;
                }
                if (ret == char.class) {
                    return '\0';
                }
                return 0;
            }
            return null;
        };
        return (IConceptDefinitionComponentAccessor) Proxy.newProxyInstance(
                IConceptDefinitionComponentAccessor.class.getClassLoader(),
                new Class[]{IConceptDefinitionComponentAccessor.class},
                handler);
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for optional scalar fields                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void getName_returnsNameWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestName");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.of("TestName"), accessor.getName());
    }

    @Test
    public void getName_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no name set

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.empty(), accessor.getName());
    }

    @Test
    public void getUrl_returnsUrlWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.of("http://example.org/codesystem"), accessor.getUrl());
    }

    @Test
    public void getUrl_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no URL

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.empty(), accessor.getUrl());
    }

    @Test
    public void getDescription_returnsDescriptionWhenPresent() {
        CodeSystem cs = new CodeSystem();
        cs.setDescription("A test description");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.of("A test description"), accessor.getDescription());
    }

    @Test
    public void getDescription_returnsEmptyWhenAbsent() {
        CodeSystem cs = new CodeSystem(); // no description

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.empty(), accessor.getDescription());
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for concept handling                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void getConcept_returnsEmptyListWhenNoConcepts() {
        CodeSystem cs = new CodeSystem(); // empty concept list
        SimpleAccessorCache cache = new SimpleAccessorCache();

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertTrue(concepts.isEmpty());
    }

    @Test
    public void getConcept_returnsAccessorsInSameOrderAsModel() {
        CodeSystem cs = new CodeSystem();

        // create three distinct concept definition components
        CodeSystem.ConceptDefinitionComponent c1 = new CodeSystem.ConceptDefinitionComponent()
                .setCode("A")
                .setDisplay("Alpha");
        CodeSystem.ConceptDefinitionComponent c2 = new CodeSystem.ConceptDefinitionComponent()
                .setCode("B")
                .setDisplay("Beta");
        CodeSystem.ConceptDefinitionComponent c3 = new CodeSystem.ConceptDefinitionComponent()
                .setCode("C")
                .setDisplay("Gamma");

        // add them to the CodeSystem (the order of addition is important)
        cs.addConcept(c1);
        cs.addConcept(c2);
        cs.addConcept(c3);

        // prepare a cache that knows how to return a stub accessor for each component
        SimpleAccessorCache cache = new SimpleAccessorCache();

        IConceptDefinitionComponentAccessor a1 = createConceptAccessorProxy();
        IConceptDefinitionComponentAccessor a2 = createConceptAccessorProxy();
        IConceptDefinitionComponentAccessor a3 = createConceptAccessorProxy();

        cache.put(c1, a1);
        cache.put(c2, a2);
        cache.put(c3, a3);

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);
        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();

        // Verify size and order
        assertEquals(3, result.size());
        assertSame(a1, result.get(0));
        assertSame(a2, result.get(1));
        assertSame(a3, result.get(2));
    }

    /* --------------------------------------------------------------------- */
    /*                     Inherited behaviour checks                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void getId_isInheritedFromResourceAccessorR4() {
        CodeSystem cs = new CodeSystem();
        cs.setId("cs-123");

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        // getId() comes from ResourceAccessorR4 → BaseAccessorR4 → Accessor
        assertEquals(Optional.of("cs-123"), accessor.getId());
    }

    @Test
    public void getId_returnsEmptyWhenIdNotSet() {
        CodeSystem cs = new CodeSystem(); // no id

        SimpleAccessorCache cache = new SimpleAccessorCache();
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, cs);

        assertEquals(Optional.empty(), accessor.getId());
    }
}
