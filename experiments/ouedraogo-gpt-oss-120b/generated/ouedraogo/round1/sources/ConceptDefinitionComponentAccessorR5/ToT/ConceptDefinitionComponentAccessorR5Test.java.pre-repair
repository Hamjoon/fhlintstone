package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConceptDefinitionComponentAccessorR5}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal and absent {@code display} values</li>
 *   <li>normal and absent {@code code} values</li>
 *   <li>property list handling (including empty list)</li>
 *   <li>child‑concept list handling (including empty list)</li>
 * </ul>
 *
 * <p>All objects are created via their public constructors – no Mockito
 * or other mocking frameworks are used, in accordance with the
 * specification.  A tiny in‑memory {@link IAccessorCache} implementation
 * supplies the required accessor objects for nested components.
 */
public class ConceptDefinitionComponentAccessorR5Test {

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /**
     * Very small {@link IAccessorCache} implementation that knows how to
     * create accessors for {@link ConceptDefinitionComponent} and
     * {@link ConceptPropertyComponent} objects.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends de.fhlintstone.accessors.IAccessor> T getAccessor(Object modelObject,
                                                                          Class<T> accessorType) {
            if (accessorType == IConceptDefinitionComponentAccessor.class) {
                return (T) new ConceptDefinitionComponentAccessorR5(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (accessorType == IConceptPropertyComponentAccessor.class) {
                return (T) new SimpleConceptPropertyAccessor(this,
                        (ConceptPropertyComponent) modelObject);
            }
            // Fallback – not expected in this test suite
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }

        @Override
        public de.fhlintstone.accessors.IAccessor getAccessor(Object modelObject) {
            // Not used in this test suite
            throw new UnsupportedOperationException("Not required for the tests");
        }
    }

    /**
     * Minimal implementation of {@link IConceptPropertyComponentAccessor}
     * that simply forwards to the underlying {@link ConceptPropertyComponent}.
     */
    private static class SimpleConceptPropertyAccessor implements IConceptPropertyComponentAccessor {

        private final ConceptPropertyComponent property;
        private final IAccessorCache cache;

        SimpleConceptPropertyAccessor(IAccessorCache cache, ConceptPropertyComponent property) {
            this.cache = cache;
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode() ? Optional.of(property.getCode()) : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // The test does not need a concrete value – return empty.
            return Optional.empty();
        }

        // ----- Methods from super‑interfaces (returning empty defaults) -----

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }

        // The remaining super‑interface methods are inherited from the
        // marker interfaces and do not require implementation for the test.
    }

    /* ----------------------------------------------------------------------
     * Test data factories
     * ---------------------------------------------------------------------- */

    private static ConceptDefinitionComponent createConcept(String code, String display) {
        ConceptDefinitionComponent c = new ConceptDefinitionComponent();
        if (code != null) {
            c.setCode(code);
        }
        if (display != null) {
            c.setDisplay(display);
        }
        return c;
    }

    private static ConceptPropertyComponent createProperty(String code) {
        ConceptPropertyComponent p = new ConceptPropertyComponent();
        p.setCode(code);
        return p;
    }

    /* ----------------------------------------------------------------------
     * Actual test cases
     * ---------------------------------------------------------------------- */

    @Test
    public void getDisplay_present_returnsOptionalWithValue() {
        ConceptDefinitionComponent model = createConcept("ABC", "Human readable");
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        Optional<String> opt = accessor.getDisplay();
        assertTrue("Display should be present", opt.isPresent());
        assertEquals("Human readable", opt.get());
    }

    @Test
    public void getDisplay_absent_returnsEmptyOptional() {
        ConceptDefinitionComponent model = createConcept("ABC", null); // no display set
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        assertFalse("Display should be absent", accessor.getDisplay().isPresent());
    }

    @Test
    public void getCode_present_returnsOptionalWithValue() {
        ConceptDefinitionComponent model = createConcept("XYZ", "Some display");
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        Optional<String> opt = accessor.getCode();
        assertTrue("Code should be present", opt.isPresent());
        assertEquals("XYZ", opt.get());
    }

    @Test
    public void getCode_absent_returnsEmptyOptional() {
        ConceptDefinitionComponent model = createConcept(null, "Display only");
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        assertFalse("Code should be absent", accessor.getCode().isPresent());
    }

    @Test
    public void getProperty_nonEmpty_returnsWrappedAccessors() {
        ConceptDefinitionComponent model = createConcept("C1", "Parent");
        ConceptPropertyComponent property = createProperty("propCode");
        model.addProperty(property); // add one property

        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertEquals("Exactly one property expected", 1, props.size());

        IConceptPropertyComponentAccessor wrapped = props.get(0);
        assertTrue("Property code should be present", wrapped.getCode().isPresent());
        assertEquals("propCode", wrapped.getCode().get());
    }

    @Test
    public void getProperty_empty_returnsEmptyImmutableList() {
        ConceptDefinitionComponent model = createConcept("C2", null); // no properties added
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertTrue("Property list should be empty", props.isEmpty());
    }

    @Test
    public void getChildConcept_nonEmpty_returnsWrappedAccessors() {
        ConceptDefinitionComponent parent = createConcept("parent", null);
        ConceptDefinitionComponent child = createConcept("childCode", "Child display");
        parent.addConcept(child); // add one child concept

        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertEquals("Exactly one child expected", 1, children.size());

        IConceptDefinitionComponentAccessor childAccessor = children.get(0);
        assertTrue("Child code should be present", childAccessor.getCode().isPresent());
        assertEquals("childCode", childAccessor.getCode().get());
        assertTrue("Child display should be present", childAccessor.getDisplay().isPresent());
        assertEquals("Child display", childAccessor.getDisplay().get());
    }

    @Test
    public void getChildConcept_empty_returnsEmptyImmutableList() {
        ConceptDefinitionComponent model = createConcept("solo", null); // no child concepts
        IAccessorCache cache = new SimpleAccessorCache();

        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(cache, model);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertTrue("Child concept list should be empty", children.isEmpty());
    }
}
