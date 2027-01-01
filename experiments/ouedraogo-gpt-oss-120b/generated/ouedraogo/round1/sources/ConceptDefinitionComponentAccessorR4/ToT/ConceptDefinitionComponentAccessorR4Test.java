package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConceptDefinitionComponentAccessorR4}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal and edge cases for {@code getDisplay()} and {@code getCode()}</li>
 *   <li>correct handling of property and child‑concept collections, including immutability</li>
 *   <li>interaction with a minimal {@link IAccessorCache} implementation (no mocking of library types)</li>
 * </ul>
 */
public class ConceptDefinitionComponentAccessorR4Test {

    /** Simple {@link IAccessorCache} implementation used by the tests. */
    private static class SimpleAccessorCache implements IAccessorCache {
        private final AtomicInteger propertyAccessorCalls = new AtomicInteger(0);
        private final AtomicInteger conceptAccessorCalls = new AtomicInteger(0);

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite.
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                propertyAccessorCalls.incrementAndGet();
                return (T) new DummyConceptPropertyComponentAccessor(this,
                        (PropertyComponent) modelObject);
            }
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                conceptAccessorCalls.incrementAndGet();
                return (T) new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        int getPropertyAccessorCalls() {
            return propertyAccessorCalls.get();
        }

        int getConceptAccessorCalls() {
            return conceptAccessorCalls.get();
        }
    }

    /**
     * Minimal {@link IConceptPropertyComponentAccessor} implementation.
     * It extends {@link BackboneElementAccessorR4} to reuse the constructor chain
     * and implements only the methods required for the test suite.
     */
    private static class DummyConceptPropertyComponentAccessor
            extends BackboneElementAccessorR4 implements IConceptPropertyComponentAccessor {

        private final PropertyComponent property;

        DummyConceptPropertyComponentAccessor(IAccessorCache cache,
                                              PropertyComponent property) {
            super(cache, property);
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // For the purpose of these tests the value is not needed.
            return Optional.empty();
        }

        // -----------------------------------------------------------------
        // Boiler‑plate implementations required by the super‑interfaces.
        // They return empty / default values because the tests never invoke them.
        // -----------------------------------------------------------------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    private SimpleAccessorCache cache;

    @Before
    public void setUp() {
        cache = new SimpleAccessorCache();
    }

    /* --------------------------------------------------------------
     *  getDisplay() – present and absent
     * -------------------------------------------------------------- */
    @Test
    public void getDisplay_returnsPresentWhenSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Human readable label");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("Human readable label", display.get());
    }

    @Test
    public void getDisplay_returnsEmptyWhenNotSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertFalse("Display should be empty", accessor.getDisplay().isPresent());
    }

    /* --------------------------------------------------------------
     *  getCode() – present and absent
     * -------------------------------------------------------------- */
    @Test
    public void getCode_returnsPresentWhenSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("ABC123");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("ABC123", code.get());
    }

    @Test
    public void getCode_returnsEmptyWhenNotSet() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        assertFalse("Code should be empty", accessor.getCode().isPresent());
    }

    /* --------------------------------------------------------------
     *  getProperty() – collection handling
     * -------------------------------------------------------------- */
    @Test
    public void getProperty_returnsAllWrappedProperties() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        // first property
        PropertyComponent p1 = concept.addProperty();
        p1.setCode("prop1");
        // second property
        PropertyComponent p2 = concept.addProperty();
        p2.setCode("prop2");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();

        // verify size and order
        assertThat(props, hasSize(2));
        assertThat(props.get(0).getCode().orElse(""), is("prop1"));
        assertThat(props.get(1).getCode().orElse(""), is("prop2"));

        // ensure the cache was consulted exactly twice (once per property)
        assertEquals(2, cache.getPropertyAccessorCalls());

        // verify immutability – any modification attempt must fail
        try {
            props.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getProperty_returnsEmptyWhenNoProperties() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat(props, is(empty()));
        assertEquals(0, cache.getPropertyAccessorCalls());

        // immutability check
        try {
            props.clear();
            fail("ImmutableList should throw UnsupportedOperationException on clear");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     *  getChildConcept() – collection handling
     * -------------------------------------------------------------- */
    @Test
    public void getChildConcept_returnsAllWrappedChildren() {
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        // child 1
        ConceptDefinitionComponent child1 = parent.addConcept();
        child1.setCode("c1");
        child1.setDisplay("Child One");

        // child 2
        ConceptDefinitionComponent child2 = parent.addConcept();
        child2.setCode("c2");
        child2.setDisplay("Child Two");

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertThat(children, hasSize(2));

        // verify that each child accessor returns the correct data
        IConceptDefinitionComponentAccessor ca1 = children.get(0);
        IConceptDefinitionComponentAccessor ca2 = children.get(1);

        assertThat(ca1.getCode().orElse(""), is("c1"));
        assertThat(ca1.getDisplay().orElse(""), is("Child One"));

        assertThat(ca2.getCode().orElse(""), is("c2"));
        assertThat(ca2.getDisplay().orElse(""), is("Child Two"));

        // cache should have been called twice for child concept accessors
        assertEquals(2, cache.getConceptAccessorCalls());

        // immutability check
        try {
            children.remove(0);
            fail("ImmutableList should throw UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void getChildConcept_returnsEmptyWhenNoChildren() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no child concepts
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertThat(children, is(empty()));
        assertEquals(0, cache.getConceptAccessorCalls());

        // immutability check
        try {
            children.add(null);
            fail("ImmutableList should throw UnsupportedOperationException on add");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
