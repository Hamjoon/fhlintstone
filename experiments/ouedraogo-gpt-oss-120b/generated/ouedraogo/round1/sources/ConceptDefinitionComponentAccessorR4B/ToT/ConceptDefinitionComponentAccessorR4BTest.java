package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4BTest {

    /**
     * Simple concrete implementation of {@link IAccessorCache} used only for the
     * unit‑tests. It knows how to create the two accessor types that the class
     * under test may request: {@link IConceptDefinitionComponentAccessor} and
     * {@link IConceptPropertyComponentAccessor}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not required for the tests – the class under test never calls this overload.
            throw new UnsupportedOperationException("Unused method");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new ConceptDefinitionComponentAccessorR4B(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                return (T) new SimpleConceptPropertyComponentAccessor(this,
                        (ConceptPropertyComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /**
     * Minimal accessor for {@link ConceptPropertyComponent}. It only implements the
     * methods required by {@link IConceptPropertyComponentAccessor}; the rest are
     * inherited from {@link BackboneElementAccessorR4B}.
     */
    private static class SimpleConceptPropertyComponentAccessor
            extends BackboneElementAccessorR4B implements IConceptPropertyComponentAccessor {

        private final ConceptPropertyComponent property;

        SimpleConceptPropertyComponentAccessor(IAccessorCache cache,
                                               ConceptPropertyComponent property) {
            super(cache, property);
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // For the purpose of these tests we do not need a real value accessor.
            return Optional.empty();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getDisplay()
     * --------------------------------------------------------------------- */

    @Test
    public void getDisplay_whenPresent_returnsOptionalWithValue() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("display‑value");
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue("Display should be present", result.isPresent());
        assertEquals("display‑value", result.get());
    }

    @Test
    public void getDisplay_whenAbsent_returnsEmptyOptional() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Display should be absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getCode()
     * --------------------------------------------------------------------- */

    @Test
    public void getCode_whenPresent_returnsOptionalWithValue() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("code‑123");
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue(result.isPresent());
        assertEquals("code‑123", result.get());
    }

    @Test
    public void getCode_whenAbsent_returnsEmptyOptional() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse(result.isPresent());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getProperty()
     * --------------------------------------------------------------------- */

    @Test
    public void getProperty_whenEmpty_returnsEmptyImmutableList() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        // assert
        assertNotNull(properties);
        assertTrue(properties.isEmpty());

        // verify immutability
        try {
            properties.add(null);
            fail("Expected UnsupportedOperationException when mutating the returned ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getProperty_withMultipleEntries_returnsCorrectAccessors() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        ConceptPropertyComponent prop1 = new ConceptPropertyComponent();
        prop1.setCode("p1");
        prop1.setValue("value1");
        concept.addProperty(prop1);

        ConceptPropertyComponent prop2 = new ConceptPropertyComponent();
        prop2.setCode("p2");
        prop2.setValue("value2");
        concept.addProperty(prop2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        // assert
        assertThat(properties, hasSize(2));
        assertThat(properties.get(0).getCode().orElse(null), is("p1"));
        assertThat(properties.get(1).getCode().orElse(null), is("p2"));

        // each accessor must be the concrete type created by the cache
        for (IConceptPropertyComponentAccessor a : properties) {
            assertThat(a, instanceOf(SimpleConceptPropertyComponentAccessor.class));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getChildConcept()
     * --------------------------------------------------------------------- */

    @Test
    public void getChildConcept_whenEmpty_returnsEmptyImmutableList() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no child concepts
        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // act
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        // assert
        assertNotNull(children);
        assertTrue(children.isEmpty());

        // verify immutability
        try {
            children.add(null);
            fail("Expected UnsupportedOperationException when mutating child list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getChildConcept_withMultipleChildren_returnsCorrectAccessors() {
        // arrange
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("c1");
        child1.setDisplay("Child One");
        parent.addConcept(child1);

        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("c2");
        child2.setDisplay("Child Two");
        parent.addConcept(child2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, parent);

        // act
        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        // assert
        assertThat(children, hasSize(2));
        // verify that the accessor returns the same codes as the underlying model objects
        assertThat(children.get(0).getCode().orElse(null), is("c1"));
        assertThat(children.get(1).getCode().orElse(null), is("c2"));

        // verify the concrete accessor type
        for (IConceptDefinitionComponentAccessor a : children) {
            assertThat(a, instanceOf(ConceptDefinitionComponentAccessorR4B.class));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Miscellaneous sanity checks
     * --------------------------------------------------------------------- */

    @Test
    public void accessorKeepsReferenceToProvidedCache() {
        // arrange
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        SimpleAccessorCache cache = new SimpleAccessorCache();

        // act
        ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(cache, concept);

        // assert
        // The cache is stored in the superclass BaseAccessorR4B (via Accessor).
        // We cannot access it directly, but we can indirectly verify that the
        // cache used for child accessor creation is the same instance.
        ConceptDefinitionComponent child = new ConceptDefinitionComponent();
        child.setCode("child");
        concept.addConcept(child);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, hasSize(1));
        IConceptDefinitionComponentAccessor childAccessor = children.get(0);
        // the child accessor should have been created with the same cache instance
        // (a failing cache would throw IllegalArgumentException in our SimpleAccessorCache)
        assertThat(childAccessor.getCode().orElse(null), is("child"));
    }
}
