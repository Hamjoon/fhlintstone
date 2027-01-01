package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent.ConceptPropertyComponent;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptDefinitionComponentAccessorR4BTest {

    /** Simple in‑memory cache that returns the accessor we previously registered. */
    private static class TestAccessorCache implements IAccessorCache {
        private final Map<Object, IAccessor> map = new HashMap<>();

        void register(Object modelObject, IAccessor accessor) {
            map.put(modelObject, accessor);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            return map.get(modelObject);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return (T) map.get(modelObject);
        }
    }

    /** Minimal stub for a concept‑property accessor – only the methods required by the interface are implemented. */
    private static class DummyConceptPropertyAccessor implements IConceptPropertyComponentAccessor {
        private final ConceptPropertyComponent wrapped;

        DummyConceptPropertyAccessor(ConceptPropertyComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getCode() {
            return wrapped.hasCode() ? Optional.of(wrapped.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            return Optional.empty(); // not needed for the tests
        }

        // ==== IBaseAccessor contract (empty implementation – not needed for the current tests) ====
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Minimal stub for a concept‑definition accessor – used when testing child‑concept handling. */
    private static class DummyConceptDefinitionAccessor implements IConceptDefinitionComponentAccessor {
        private final ConceptDefinitionComponent wrapped;

        DummyConceptDefinitionAccessor(ConceptDefinitionComponent wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getDisplay() {
            return wrapped.hasDisplay() ? Optional.of(wrapped.getDisplay()) : Optional.empty();
        }

        @Override
        public Optional<String> getCode() {
            return wrapped.hasCode() ? Optional.of(wrapped.getCode()) : Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.of(); // not needed for child‑concept tests
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.of(); // not needed for child‑concept tests
        }

        // ==== IBaseAccessor contract (empty implementation) ====
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Helper that creates a fully‑functional accessor under test with a given cache and model object. */
    private ConceptDefinitionComponentAccessorR4B createAccessor(TestAccessorCache cache,
                                                                 ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR4B(cache, concept);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getDisplay()                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDisplay_present_returnsOptionalWithValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("display‑value");
        concept.setCode("code‑value"); // irrelevant for this test

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("display‑value", display.get());
    }

    @Test
    public void getDisplay_absent_returnsEmptyOptional() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        Optional<String> display = accessor.getDisplay();
        assertFalse("Display should be empty", display.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getCode()                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getCode_present_returnsOptionalWithValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("myCode");

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("myCode", code.get());
    }

    @Test
    public void getCode_absent_returnsEmptyOptional() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        Optional<String> code = accessor.getCode();
        assertFalse("Code should be empty", code.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getProperty() – list handling and cache delegation          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getProperty_multipleProperties_delegatesToCacheAndPreservesOrder() {
        // Build a concept with two distinct property components
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        ConceptPropertyComponent propA = new ConceptPropertyComponent();
        propA.setCode("propA");
        ConceptPropertyComponent propB = new ConceptPropertyComponent();
        propB.setCode("propB");

        concept.addProperty(propA);
        concept.addProperty(propB);

        // Prepare a cache that returns a dedicated dummy accessor for each property
        TestAccessorCache cache = new TestAccessorCache();
        DummyConceptPropertyAccessor accessorA = new DummyConceptPropertyAccessor(propA);
        DummyConceptPropertyAccessor accessorB = new DummyConceptPropertyAccessor(propB);
        cache.register(propA, accessorA);
        cache.register(propB, accessorB);

        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        assertEquals("Exactly two property accessors expected", 2, result.size());
        // Verify order is the same as the underlying list
        assertSame("First accessor should be the one registered for propA", accessorA, result.get(0));
        assertSame("Second accessor should be the one registered for propB", accessorB, result.get(1));
    }

    @Test
    public void getProperty_noProperties_returnsEmptyImmutableList() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no property added

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, concept);

        ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();

        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when no properties are present", result.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getChildConcept() – list handling and cache delegation       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getChildConcept_multipleChildren_delegatesToCacheAndPreservesOrder() {
        // Build parent concept with two child concepts
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("child1");
        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("child2");

        parent.addConcept(child1);
        parent.addConcept(child2);

        // Prepare cache with dummy child accessors
        TestAccessorCache cache = new TestAccessorCache();
        DummyConceptDefinitionAccessor childAcc1 = new DummyConceptDefinitionAccessor(child1);
        DummyConceptDefinitionAccessor childAcc2 = new DummyConceptDefinitionAccessor(child2);
        cache.register(child1, childAcc1);
        cache.register(child2, childAcc2);

        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();

        assertEquals("Exactly two child accessors expected", 2, result.size());
        assertSame("First child accessor should correspond to child1", childAcc1, result.get(0));
        assertSame("Second child accessor should correspond to child2", childAcc2, result.get(1));
    }

    @Test
    public void getChildConcept_noChildren_returnsEmptyImmutableList() {
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent(); // no child concepts

        TestAccessorCache cache = new TestAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = createAccessor(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();

        assertNotNull("Result must never be null", result);
        assertTrue("Result should be empty when no child concepts are present", result.isEmpty());
    }
}
