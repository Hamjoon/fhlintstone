package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent.ConceptPropertyComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4BTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  --------------------------------------------------------------------- */

    /** Simple cache that creates/accesses accessors for the objects we need. */
    private static class TestAccessorCache implements IAccessorCache {
        private final Map<Object, Object> map = new HashMap<>();

        /** Register an accessor for a model object – used by the test setup. */
        void register(Object modelObject, Object accessor) {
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
                // lazily create the required accessor when possible
                if (accessorType == IConceptDefinitionComponentAccessor.class
                        && modelObject instanceof ConceptDefinitionComponent) {
                    accessor = new ConceptDefinitionComponentAccessorR4B(this,
                            (ConceptDefinitionComponent) modelObject);
                    register(modelObject, accessor);
                } else if (accessorType == IConceptPropertyComponentAccessor.class
                        && modelObject instanceof ConceptPropertyComponent) {
                    accessor = new DummyConceptPropertyComponentAccessor(this,
                            (ConceptPropertyComponent) modelObject);
                    register(modelObject, accessor);
                } else {
                    throw new IllegalArgumentException("Unsupported accessor type for object: "
                            + modelObject);
                }
            }
            return accessorType.cast(accessor);
        }
    }

    /** Minimal implementation of IConceptPropertyComponentAccessor – sufficient for the tests. */
    private static class DummyConceptPropertyComponentAccessor extends BackboneElementAccessorR4B
            implements IConceptPropertyComponentAccessor {

        private final ConceptPropertyComponent component;

        DummyConceptPropertyComponentAccessor(IAccessorCache cache,
                                               ConceptPropertyComponent component) {
            super(cache, component);
            this.component = component;
        }

        @Override
        public Optional<String> getCode() {
            return component.hasCode() ? Optional.of(component.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // For simplicity we return empty – the tests do not depend on the value.
            return Optional.empty();
        }
    }

    /** -----------------------------------------------------------------------
     *  Test fixtures
     *  --------------------------------------------------------------------- */

    private TestAccessorCache cache;

    @Before
    public void setUp() {
        cache = new TestAccessorCache();
    }

    /** -----------------------------------------------------------------------
     *  Public methods of ConceptDefinitionComponentAccessorR4B
     *  --------------------------------------------------------------------- *
     *
     *  public ConceptDefinitionComponentAccessorR4B(IAccessorCache cache,
     *                                               ConceptDefinitionComponent concept)
     *
     *  public Optional<String> getDisplay()
     *
     *  public Optional<String> getCode()
     *
     *  public ImmutableList<IConceptPropertyComponentAccessor> getProperty()
     *
     *  public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
     *
     */

    /** --------------------------- getDisplay() --------------------------- */

    @Test
    public void testGetDisplay_Present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Test display");

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertTrue(result.isPresent());
        assertEquals("Test display", result.get());
    }

    @Test
    public void testGetDisplay_Absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getDisplay();
        assertFalse(result.isPresent());
    }

    /** --------------------------- getCode() --------------------------- */

    @Test
    public void testGetCode_Present() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("ABC123");

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getCode();
        assertTrue(result.isPresent());
        assertEquals("ABC123", result.get());
    }

    @Test
    public void testGetCode_Absent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        Optional<String> result = accessor.getCode();
        assertFalse(result.isPresent());
    }

    /** --------------------------- getProperty() --------------------------- */

    @Test
    public void testGetProperty_Empty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertNotNull(props);
        assertTrue(props.isEmpty());

        // verify immutability
        try {
            props.add(null);
            fail("Expected UnsupportedOperationException when mutating the immutable list");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetProperty_Multiple() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        ConceptPropertyComponent prop1 = new ConceptPropertyComponent();
        prop1.setCode("prop1");
        concept.addProperty(prop1);

        ConceptPropertyComponent prop2 = new ConceptPropertyComponent();
        prop2.setCode("prop2");
        concept.addProperty(prop2);

        // Register dummy accessors in the cache so that the accessor under test can retrieve them
        cache.register(prop1, new DummyConceptPropertyComponentAccessor(cache, prop1));
        cache.register(prop2, new DummyConceptPropertyComponentAccessor(cache, prop2));

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();

        assertThat(props, hasSize(2));
        assertThat(props, containsInAnyOrder(
                instanceOf(IConceptPropertyComponentAccessor.class),
                instanceOf(IConceptPropertyComponentAccessor.class)));

        // Verify that the underlying codes are correctly exposed by the dummy accessor
        assertThat(props.stream().map(IConceptPropertyComponentAccessor::getCode).map(Optional::get).toArray(),
                arrayContainingInAnyOrder("prop1", "prop2"));
    }

    /** --------------------------- getChildConcept() --------------------------- */

    @Test
    public void testGetChildConcept_Empty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no child concepts
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertNotNull(children);
        assertTrue(children.isEmpty());

        // verify immutability
        try {
            children.add(null);
            fail("Expected UnsupportedOperationException when mutating the immutable list");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetChildConcept_Multiple() {
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("c1");
        parent.addConcept(child1);

        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("c2");
        parent.addConcept(child2);

        // Register child accessors – the cache will lazily create them, but we register explicitly
        // to make the test deterministic.
        cache.register(child1, new ConceptDefinitionComponentAccessorR4B(cache, child1));
        cache.register(child2, new ConceptDefinitionComponentAccessorR4B(cache, child2));

        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertThat(children, hasSize(2));
        assertThat(children, containsInAnyOrder(
                instanceOf(IConceptDefinitionComponentAccessor.class),
                instanceOf(IConceptDefinitionComponentAccessor.class)));

        // Verify that the child accessors expose the correct codes
        assertThat(children.stream()
                .map(IConceptDefinitionComponentAccessor::getCode)
                .map(Optional::get)
                .toArray(),
                arrayContainingInAnyOrder("c1", "c2"));
    }

    /** --------------------------- Constructor edge cases --------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // The superclass does not guard against null, but our implementation will throw NPE
        // when it tries to use the cache. We explicitly check that a NPE is thrown.
        new ConceptDefinitionComponentAccessorR4B(null, concept);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullConcept() {
        // Passing a null concept should also result in NPE when methods are invoked.
        new ConceptDefinitionComponentAccessorR4B(cache, null);
    }
}
