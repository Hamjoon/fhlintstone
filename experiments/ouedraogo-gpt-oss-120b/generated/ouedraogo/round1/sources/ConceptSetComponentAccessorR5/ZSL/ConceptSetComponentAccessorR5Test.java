package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptSetComponentAccessorR5Test {

    /**
     * Simple in‑memory implementation of {@link IAccessorCache} that creates
     * minimal stub accessor objects for the model types required by the tests.
     */
    private static class SimpleAccessorCache implements IAccessorCache {

        @Override
        public IAccessor getAccessor(Object modelObject) {
            // not used in this test suite
            throw new UnsupportedOperationException("Not needed");
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            if (accessorType == IConceptReferenceComponentAccessor.class) {
                return (T) new StubConceptReferenceAccessor(this, (ConceptReferenceComponent) modelObject);
            }
            if (accessorType == IConceptSetFilterComponentAccessor.class) {
                return (T) new StubConceptSetFilterAccessor(this, (ConceptSetFilterComponent) modelObject);
            }
            if (accessorType == ICanonicalTypeAccessor.class) {
                return (T) new StubCanonicalTypeAccessor(this, (UriType) modelObject);
            }
            throw new IllegalArgumentException("Unsupported accessor type: " + accessorType);
        }
    }

    /** Minimal stub for {@link IConceptReferenceComponentAccessor}. */
    private static class StubConceptReferenceAccessor extends Accessor implements IConceptReferenceComponentAccessor {
        private final ConceptReferenceComponent wrapped;

        StubConceptReferenceAccessor(IAccessorCache cache, ConceptReferenceComponent wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.ofNullable(wrapped.getDisplay());
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(wrapped.getCode());
        }

        /** Helper for assertions – returns the underlying model object. */
        ConceptReferenceComponent getWrapped() {
            return wrapped;
        }
    }

    /** Minimal stub for {@link IConceptSetFilterComponentAccessor}. */
    private static class StubConceptSetFilterAccessor extends Accessor implements IConceptSetFilterComponentAccessor {
        private final ConceptSetFilterComponent wrapped;

        StubConceptSetFilterAccessor(IAccessorCache cache, ConceptSetFilterComponent wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        @Override
        public Optional<FilterOperator> getOp() {
            return Optional.ofNullable(wrapped.getOp());
        }

        @Override
        public Optional<String> getProperty() {
            return Optional.ofNullable(wrapped.getProperty());
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(wrapped.getValue());
        }

        ConceptSetFilterComponent getWrapped() {
            return wrapped;
        }
    }

    /** Minimal stub for {@link ICanonicalTypeAccessor}. */
    private static class StubCanonicalTypeAccessor extends Accessor implements ICanonicalTypeAccessor {
        private final UriType wrapped;

        StubCanonicalTypeAccessor(IAccessorCache cache, UriType wrapped) {
            super(cache);
            this.wrapped = wrapped;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(wrapped.getValue());
        }

        UriType getWrapped() {
            return wrapped;
        }
    }

    @Test
    public void testGetConceptReturnsWrappedAccessorsInOrder() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptReferenceComponent c1 = new ConceptReferenceComponent().setCode("codeA");
        ConceptReferenceComponent c2 = new ConceptReferenceComponent().setCode("codeB");
        component.addConcept(c1);
        component.addConcept(c2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act
        ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();

        // Assert
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getCode(), is(Optional.of("codeA")));
        assertThat(result.get(1).getCode(), is(Optional.of("codeB")));

        // Verify that the underlying model objects are the ones we added
        assertTrue(result.get(0) instanceof StubConceptReferenceAccessor);
        assertTrue(result.get(1) instanceof StubConceptReferenceAccessor);
        assertSame(c1, ((StubConceptReferenceAccessor) result.get(0)).getWrapped());
        assertSame(c2, ((StubConceptReferenceAccessor) result.get(1)).getWrapped());
    }

    @Test
    public void testGetFilterReturnsWrappedAccessorsInOrder() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        ConceptSetFilterComponent f1 = new ConceptSetFilterComponent()
                .setProperty("prop1")
                .setOp(FilterOperator.EQUAL)
                .setValue("val1");
        ConceptSetFilterComponent f2 = new ConceptSetFilterComponent()
                .setProperty("prop2")
                .setOp(FilterOperator.NOT_EQUAL)
                .setValue("val2");
        component.addFilter(f1);
        component.addFilter(f2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act
        ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();

        // Assert
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getProperty(), is(Optional.of("prop1")));
        assertThat(result.get(0).getOp(), is(Optional.of(FilterOperator.EQUAL)));
        assertThat(result.get(0).getValue(), is(Optional.of("val1")));

        assertThat(result.get(1).getProperty(), is(Optional.of("prop2")));
        assertThat(result.get(1).getOp(), is(Optional.of(FilterOperator.NOT_EQUAL)));
        assertThat(result.get(1).getValue(), is(Optional.of("val2")));

        // Verify underlying objects
        assertTrue(result.get(0) instanceof StubConceptSetFilterAccessor);
        assertTrue(result.get(1) instanceof StubConceptSetFilterAccessor);
        assertSame(f1, ((StubConceptSetFilterAccessor) result.get(0)).getWrapped());
        assertSame(f2, ((StubConceptSetFilterAccessor) result.get(1)).getWrapped());
    }

    @Test
    public void testGetValueSetReturnsWrappedAccessorsInOrder() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        UriType u1 = new UriType("http://example.org/vs1");
        UriType u2 = new UriType("http://example.org/vs2");
        component.addValueSet(u1);
        component.addValueSet(u2);

        SimpleAccessorCache cache = new SimpleAccessorCache();
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act
        ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();

        // Assert
        assertThat(result, hasSize(2));
        assertThat(result.get(0).getValue(), is(Optional.of("http://example.org/vs1")));
        assertThat(result.get(1).getValue(), is(Optional.of("http://example.org/vs2")));

        // Verify underlying objects
        assertTrue(result.get(0) instanceof StubCanonicalTypeAccessor);
        assertTrue(result.get(1) instanceof StubCanonicalTypeAccessor);
        assertSame(u1, ((StubCanonicalTypeAccessor) result.get(0)).getWrapped());
        assertSame(u2, ((StubCanonicalTypeAccessor) result.get(1)).getWrapped());
    }

    @Test
    public void testGetSystemWhenPresent() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.setSystem("http://loinc.org");
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act
        Optional<String> system = accessor.getSystem();

        // Assert
        assertTrue(system.isPresent());
        assertEquals("http://loinc.org", system.get());
    }

    @Test
    public void testGetSystemWhenAbsent() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent(); // no system set
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act
        Optional<String> system = accessor.getSystem();

        // Assert
        assertFalse(system.isPresent());
    }

    @Test
    public void testEmptyListsReturnEmptyImmutableLists() {
        // Arrange
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent(); // all lists empty
        SimpleAccessorCache cache = new SimpleAccessorCache();

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(cache, component);

        // Act & Assert
        assertThat(accessor.getConcept(), is(empty()));
        assertThat(accessor.getFilter(), is(empty()));
        assertThat(accessor.getValueSet(), is(empty()));
    }
}
