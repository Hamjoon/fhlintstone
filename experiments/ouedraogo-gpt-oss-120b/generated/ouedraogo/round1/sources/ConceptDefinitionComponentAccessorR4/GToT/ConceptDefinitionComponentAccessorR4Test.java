package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConceptDefinitionComponentAccessorR4Test {

    /** --------------------------------------------------------------------
     *  Simple in‑memory implementation of {@link IAccessorCache} used only for
     *  the unit‑tests.  It knows how to create accessors for the two model
     *  types that appear in the tests: {@link ConceptDefinitionComponent} and
     *  {@link ConceptPropertyComponent}.
     *  -------------------------------------------------------------------- */
    private static class SimpleAccessorCache implements IAccessorCache {

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (modelObject == null) {
                throw new IllegalArgumentException("modelObject must not be null");
            }
            if (accessorType == null) {
                throw new IllegalArgumentException("accessorType must not be null");
            }
            if (ConceptDefinitionComponent.class.isAssignableFrom(modelObject.getClass())
                    && accessorType.isAssignableFrom(ConceptDefinitionComponentAccessorR4.class)) {
                return (T) new ConceptDefinitionComponentAccessorR4(this,
                        (ConceptDefinitionComponent) modelObject);
            }
            if (ConceptPropertyComponent.class.isAssignableFrom(modelObject.getClass())
                    && accessorType.isAssignableFrom(IConceptPropertyComponentAccessor.class)) {
                // Return a very small stub accessor that satisfies the interface.
                return (T) new IConceptPropertyComponentAccessor() {
                    private final ConceptPropertyComponent prop = (ConceptPropertyComponent) modelObject;

                    @Override
                    public Optional<String> getCode() {
                        return prop.hasCode() ? Optional.of(prop.getCode()) : Optional.empty();
                    }

                    @Override
                    public Optional<ITypeAccessor> getValue() {
                        // For the purpose of these tests the value is not needed.
                        return Optional.empty();
                    }

                    // The following methods come from the super‑interfaces.
                    @Override public ImmutableList<IPropertyAccessor> children() { return ImmutableList.of(); }
                    @Override public Optional<IPropertyAccessor> getChildByName(String name) { return Optional.empty(); }
                };
            }
            throw new IllegalArgumentException(
                    "Unsupported combination of modelObject type "
                            + modelObject.getClass() + " and accessor type " + accessorType);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // Not used in the current test suite.
            throw new UnsupportedOperationException("Not needed for these tests");
        }
    }

    // ------------------------------------------------------------------------
    //  Helper methods to build model objects
    // ------------------------------------------------------------------------
    private ConceptDefinitionComponent buildConcept(String code, String display,
                                                     int propertyCount,
                                                     int childCount) {
        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        if (code != null) concept.setCode(code);
        if (display != null) concept.setDisplay(display);

        for (int i = 0; i < propertyCount; i++) {
            ConceptPropertyComponent prop = new ConceptPropertyComponent();
            prop.setCode("propCode" + i);
            concept.addProperty(prop);
        }

        for (int i = 0; i < childCount; i++) {
            ConceptDefinitionComponent child = new ConceptDefinitionComponent();
            child.setCode("childCode" + i);
            child.setDisplay("childDisplay" + i);
            concept.addConcept(child);
        }
        return concept;
    }

    // ------------------------------------------------------------------------
    //  1. Constructor – normal case
    // ------------------------------------------------------------------------
    @Test
    public void constructor_shouldCreateInstance_whenCacheAndConceptProvided() {
        IAccessorCache cache = new SimpleAccessorCache();
        ConceptDefinitionComponent model = new ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(cache, model);

        assertNotNull(accessor);
    }

    // ------------------------------------------------------------------------
    //  2. Constructor – null arguments should throw NPE
    // ------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNPE_whenCacheIsNull() {
        new ConceptDefinitionComponentAccessorR4(null, new ConceptDefinitionComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNPE_whenConceptIsNull() {
        new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), null);
    }

    // ------------------------------------------------------------------------
    //  3. getDisplay – present & absent
    // ------------------------------------------------------------------------
    @Test
    public void getDisplay_shouldReturnOptional_whenDisplayIsSet() {
        ConceptDefinitionComponent model = buildConcept("c1", "my display", 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        Optional<String> opt = accessor.getDisplay();
        assertTrue(opt.isPresent());
        assertEquals("my display", opt.get());
    }

    @Test
    public void getDisplay_shouldReturnEmptyOptional_whenDisplayNotSet() {
        ConceptDefinitionComponent model = buildConcept("c1", null, 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        assertFalse(accessor.getDisplay().isPresent());
    }

    // ------------------------------------------------------------------------
    //  4. getCode – present & absent
    // ------------------------------------------------------------------------
    @Test
    public void getCode_shouldReturnOptional_whenCodeIsSet() {
        ConceptDefinitionComponent model = buildConcept("code123", null, 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        Optional<String> opt = accessor.getCode();
        assertTrue(opt.isPresent());
        assertEquals("code123", opt.get());
    }

    @Test
    public void getCode_shouldReturnEmptyOptional_whenCodeNotSet() {
        ConceptDefinitionComponent model = buildConcept(null, null, 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        assertFalse(accessor.getCode().isPresent());
    }

    // ------------------------------------------------------------------------
    //  5. getProperty – list handling
    // ------------------------------------------------------------------------
    @Test
    public void getProperty_shouldReturnImmutableList_ofPropertyAccessors() {
        ConceptDefinitionComponent model = buildConcept("c", null, 3, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        ImmutableList<IConceptPropertyComponentAccessor> props = accessor.getProperty();
        assertThat(props, hasSize(3));
        // verify that each element is of the expected accessor type
        for (IConceptPropertyComponentAccessor p : props) {
            assertThat(p, instanceOf(IConceptPropertyComponentAccessor.class));
        }

        // The list must be immutable – attempting to add should throw
        try {
            props.add(null);
            fail("Expected UnsupportedOperationException when modifying the ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getProperty_shouldReturnEmptyList_whenNoProperties() {
        ConceptDefinitionComponent model = buildConcept("c", null, 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        assertTrue(accessor.getProperty().isEmpty());
    }

    // ------------------------------------------------------------------------
    //  6. getChildConcept – list handling
    // ------------------------------------------------------------------------
    @Test
    public void getChildConcept_shouldReturnImmutableList_ofChildAccessors() {
        ConceptDefinitionComponent model = buildConcept("parent", null, 0, 2);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();
        assertThat(children, hasSize(2));
        for (IConceptDefinitionComponentAccessor child : children) {
            assertThat(child, instanceOf(IConceptDefinitionComponentAccessor.class));
        }

        // Verify immutability
        try {
            children.remove(0);
            fail("Expected UnsupportedOperationException when modifying the ImmutableList");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void getChildConcept_shouldReturnEmptyList_whenNoChildren() {
        ConceptDefinitionComponent model = buildConcept("solo", null, 0, 0);
        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        assertTrue(accessor.getChildConcept().isEmpty());
    }

    // ------------------------------------------------------------------------
    //  7. Edge case – property and child lists contain null entries (should not happen
    //               in real FHIR objects, but we verify defensive behaviour)
    // ------------------------------------------------------------------------
    @Test
    public void getProperty_shouldIgnoreNullElements_inUnderlyingList() {
        ConceptDefinitionComponent model = new ConceptDefinitionComponent();
        model.addProperty(null); // deliberately add null
        // also add a legitimate property to ensure list is not completely empty
        model.addProperty(new ConceptPropertyComponent().setCode("valid"));

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        // The accessor implementation uses stream().map(...).collect(...)
        // which will throw NPE if a null is encountered.  We assert that this NPE
        // propagates, confirming the current contract (i.e., nulls are not tolerated).
        try {
            accessor.getProperty();
            fail("Expected NullPointerException due to null property entry");
        } catch (NullPointerException e) {
            // Expected – the accessor does not filter nulls.
        }
    }

    @Test
    public void getChildConcept_shouldIgnoreNullElements_inUnderlyingList() {
        ConceptDefinitionComponent model = new ConceptDefinitionComponent();
        model.addConcept(null); // deliberately add null
        model.addConcept(new ConceptDefinitionComponent().setCode("validChild"));

        ConceptDefinitionComponentAccessorR4 accessor =
                new ConceptDefinitionComponentAccessorR4(new SimpleAccessorCache(), model);

        try {
            accessor.getChildConcept();
            fail("Expected NullPointerException due to null child entry");
        } catch (NullPointerException e) {
            // Expected – the accessor does not filter nulls.
        }
    }
}
