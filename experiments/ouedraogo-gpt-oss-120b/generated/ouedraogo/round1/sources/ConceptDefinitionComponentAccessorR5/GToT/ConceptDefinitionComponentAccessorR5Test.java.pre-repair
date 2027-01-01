package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent.PropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link ConceptDefinitionComponentAccessorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of all public methods</li>
 *   <li>edge cases (missing code/display, empty strings)</li>
 *   <li>exceptional situations (null cache)</li>
 * </ul>
 *
 * No external mocking framework is used – a tiny concrete implementation of
 * {@link IAccessorCache} and a minimal {@link IConceptPropertyComponentAccessor}
 * are provided inside the test file.
 */
public class ConceptDefinitionComponentAccessorR5Test {

    /** -----------------------------------------------------------------
     *  Simple concrete {@link IAccessorCache} used for the tests.
     *  It knows how to create:
     *   – {@link ConceptDefinitionComponentAccessorR5} for concept objects
     *   – {@link SimpleConceptPropertyAccessor} for property objects
     *  -----------------------------------------------------------------
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used by the class under test.
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType.equals(IConceptDefinitionComponentAccessor.class)) {
                return (T) new ConceptDefinitionComponentAccessorR5(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (accessorType.equals(IConceptPropertyComponentAccessor.class)) {
                return (T) new SimpleConceptPropertyAccessor(
                        (PropertyComponent) modelObject);
            }
            throw new IllegalArgumentException(
                    "Unsupported accessor type: " + accessorType);
        }
    }

    /** -----------------------------------------------------------------
     *  Minimal implementation of {@link IConceptPropertyComponentAccessor}
     *  required for the {@code getProperty()} test.  All hierarchy‑related
     *  methods return empty collections because they are irrelevant for
     *  the current test scenario.
     *  -----------------------------------------------------------------
     */
    private static class SimpleConceptPropertyAccessor
            implements IConceptPropertyComponentAccessor {

        private final PropertyComponent property;

        SimpleConceptPropertyAccessor(PropertyComponent property) {
            this.property = property;
        }

        @Override
        public Optional<String> getCode() {
            return property.hasCode()
                    ? Optional.of(property.getCode())
                    : Optional.empty();
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            // Value handling is not required for the current tests.
            return Optional.empty();
        }

        // ----- methods from IBaseAccessor ---------------------------------
        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** -----------------------------------------------------------------
     *  Helper to build a fresh accessor with a fresh cache for each test.
     *  -----------------------------------------------------------------
     */
    private ConceptDefinitionComponentAccessorR5 accessorFor(ConceptDefinitionComponent concept) {
        return new ConceptDefinitionComponentAccessorR5(new SimpleAccessorCache(), concept);
    }

    /* ==============================
       Tests for getDisplay()
       ============================== */
    @Test
    public void getDisplay_whenPresent_returnsValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setDisplay("Display‑value");

        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        Optional<String> display = accessor.getDisplay();
        assertTrue("Display should be present", display.isPresent());
        assertEquals("Display‑value", display.get());
    }

    @Test
    public void getDisplay_whenAbsent_returnsEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no display set
        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        assertFalse("Display should be absent", accessor.getDisplay().isPresent());
    }

    /* ==============================
       Tests for getCode()
       ============================== */
    @Test
    public void getCode_whenPresent_returnsValue() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("CODE123");

        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present", code.isPresent());
        assertEquals("CODE123", code.get());
    }

    @Test
    public void getCode_whenAbsent_returnsEmpty() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no code set
        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        assertFalse("Code should be absent", accessor.getCode().isPresent());
    }

    @Test
    public void getCode_whenEmptyString_isTreatedAsAbsent() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("");                     // empty string – FHIR treats this as not set
        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        assertFalse("Empty string code should be reported as absent", accessor.getCode().isPresent());
    }

    /* ==============================
       Tests for getProperty()
       ============================== */
    @Test
    public void getProperty_returnsAllWrappedProperties() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();

        // create two property components
        PropertyComponent p1 = new PropertyComponent();
        p1.setCode("prop1");
        PropertyComponent p2 = new PropertyComponent();
        p2.setCode("prop2");

        concept.addProperty(p1);
        concept.addProperty(p2);

        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat("Two properties expected", props, hasSize(2));

        // verify that the wrapper returns the original codes
        assertThat(props.stream()
                .map(a -> a.getCode().orElse(null))
                .collect(ImmutableList.toImmutableList()),
                containsInAnyOrder("prop1", "prop2"));
    }

    @Test
    public void getProperty_whenNoProperties_returnsEmptyList() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no properties added
        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertTrue("Property list should be empty", props.isEmpty());
    }

    /* ==============================
       Tests for getChildConcept()
       ============================== */
    @Test
    public void getChildConcept_returnsWrappedChildren() {
        ConceptDefinitionComponent parent = new ConceptDefinitionComponent();

        ConceptDefinitionComponent child1 = new ConceptDefinitionComponent();
        child1.setCode("childA");
        ConceptDefinitionComponent child2 = new ConceptDefinitionComponent();
        child2.setCode("childB");

        parent.addConcept(child1);
        parent.addConcept(child2);

        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(parent);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat("Two child concepts expected", children, hasSize(2));

        // verify that each child accessor can retrieve its code
        assertThat(children.stream()
                .map(ca -> ca.getCode().orElse(null))
                .collect(ImmutableList.toImmutableList()),
                containsInAnyOrder("childA", "childB"));
    }

    @Test
    public void getChildConcept_whenNoChildren_returnsEmptyList() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent(); // no child concepts
        ConceptDefinitionComponentAccessorR5 accessor = accessorFor(concept);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertTrue("Child list should be empty", children.isEmpty());
    }

    /* ==============================
       Edge case / error handling
       ============================== */
    @Test(expected = NullPointerException.class)
    public void constructor_withNullCache_throwsNullPointerExceptionOnUse() {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        // deliberately pass null cache – the accessor itself can be created,
        // but any method that needs the cache (e.g., getProperty) will NPE.
        ConceptDefinitionComponentAccessorR5 accessor =
                new ConceptDefinitionComponentAccessorR5(null, concept);
        // trigger cache usage
        accessor.getProperty();
    }
}
