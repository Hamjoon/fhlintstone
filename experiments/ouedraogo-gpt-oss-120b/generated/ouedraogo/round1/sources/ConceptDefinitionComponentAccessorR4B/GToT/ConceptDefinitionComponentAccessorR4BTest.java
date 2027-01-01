package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptDefinitionComponentAccessorR4BTest {

    /** --------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache} used only for
     *  the purpose of these tests.  It knows how to create the two accessor
     *  types required by {@code ConceptDefinitionComponentAccessorR4B}:
     *
     *  * {@link IConceptDefinitionComponentAccessor} – created by delegating to the
     *    real {@code ConceptDefinitionComponentAccessorR4B} constructor.
     *
     *  * {@link IConceptPropertyComponentAccessor} – a very small stub that only
     *    implements the methods required by the interface (returning empty
     *    {@link Optional}s).  The real library provides a richer implementation,
     *    but for the behaviour we verify in this test suite a stub is enough.
     *  -------------------------------------------------------------------- */
    private static class TestAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            throw new UnsupportedOperationException("Not required for these tests");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new ConceptDefinitionComponentAccessorR4B(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                return (T) new DummyConceptPropertyComponentAccessor((PropertyComponent) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        /** Very small stub for a property accessor – only the methods declared
         *  in {@link IConceptPropertyComponentAccessor} are required for the
         *  tests. */
        private static class DummyConceptPropertyComponentAccessor implements IConceptPropertyComponentAccessor {
            private final PropertyComponent property;

            DummyConceptPropertyComponentAccessor(PropertyComponent property) {
                this.property = property;
            }

            @Override
            public Optional<String> getCode() {
                return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
            }

            @Override
            public Optional<ITypeAccessor> getValue() {
                // The test does not need a real value accessor – return empty.
                return Optional.empty();
            }

            // The remaining methods are inherited from the backbone‑element hierarchy.
            // They are not exercised in this test suite, so we delegate to a minimal
            // implementation that satisfies the compiler.

            @Override
            public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }

            @Override
            public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
        }
    }

    /** --------------------------------------------------------------------
     *  Helper that creates a fresh accessor together with a shared cache.
     *  -------------------------------------------------------------------- */
    private static class TestFixture {
        final TestAccessorCache cache = new TestAccessorCache();
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B accessor;

        TestFixture() {
            accessor = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        }
    }

    /** ---------------------------  getDisplay()  -------------------------- */
    @Test
    public void testGetDisplay_present() {
        TestFixture f = new TestFixture();
        f.concept.setDisplay("display text");

        Optional<String> result = f.accessor.getDisplay();

        assertTrue("Display should be present", result.isPresent());
        assertEquals("display text", result.get());
    }

    @Test
    public void testGetDisplay_absent() {
        TestFixture f = new TestFixture(); // no display set

        Optional<String> result = f.accessor.getDisplay();

        assertFalse("Display should be absent", result.isPresent());
    }

    /** ----------------------------  getCode()  --------------------------- */
    @Test
    public void testGetCode_present() {
        TestFixture f = new TestFixture();
        f.concept.setCode("my-code");

        Optional<String> result = f.accessor.getCode();

        assertTrue("Code should be present", result.isPresent());
        assertEquals("my-code", result.get());
    }

    @Test
    public void testGetCode_absent() {
        TestFixture f = new TestFixture(); // no code set

        Optional<String> result = f.accessor.getCode();

        assertFalse("Code should be absent", result.isPresent());
    }

    /** ---------------------------  getProperty()  ------------------------ */
    @Test
    public void testGetProperty_multiple() {
        TestFixture f = new TestFixture();

        // create two property components
        PropertyComponent p1 = new PropertyComponent();
        p1.setCode("prop1");
        PropertyComponent p2 = new PropertyComponent();
        p2.setCode("prop2");

        f.concept.addProperty(p1);
        f.concept.addProperty(p2);

        ImmutableList<IConceptPropertyComponentAccessor> props = f.accessor.getProperty();

        assertEquals("Two properties expected", 2, props.size());

        // verify that the accessor returns the correct codes (via the stub)
        assertEquals("prop1", props.get(0).getCode().orElse(null));
        assertEquals("prop2", props.get(1).getCode().orElse(null));
    }

    @Test
    public void testGetProperty_empty() {
        TestFixture f = new TestFixture(); // no properties added

        ImmutableList<IConceptPropertyComponentAccessor> props = f.accessor.getProperty();

        assertTrue("Property list should be empty", props.isEmpty());
    }

    /** -----------------------  getChildConcept()  ------------------------ */
    @Test
    public void testGetChildConcept_multiple() {
        TestFixture f = new TestFixture();

        // create two child concepts
        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("child1");
        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("child2");

        f.concept.addConcept(child1);
        f.concept.addConcept(child2);

        ImmutableList<IConceptDefinitionComponentAccessor> children = f.accessor.getChildConcept();

        assertEquals("Two child concepts expected", 2, children.size());

        // ensure that each child accessor wraps the correct underlying model object
        assertEquals("child1", children.get(0).getCode().orElse(null));
        assertEquals("child2", children.get(1).getCode().orElse(null));
    }

    @Test
    public void testGetChildConcept_empty() {
        TestFixture f = new TestFixture(); // no child concepts

        ImmutableList<IConceptDefinitionComponentAccessor> children = f.accessor.getChildConcept();

        assertTrue("Child list should be empty", children.isEmpty());
    }

    /** ---------------------------  Constructor edge cases ---------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructor_nullCache() {
        // The superclass stores the cache and does not guard against null,
        // therefore a NPE is expected when later methods try to use it.
        new ConceptDefinitionComponentAccessorR4B(null, new ConceptDefinitionComponent());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullConcept() {
        // Passing a null concept should cause an NPE when any accessor method
        // accesses the underlying model object.
        new ConceptDefinitionComponentAccessorR4B(new TestAccessorCache(), null);
    }
}
