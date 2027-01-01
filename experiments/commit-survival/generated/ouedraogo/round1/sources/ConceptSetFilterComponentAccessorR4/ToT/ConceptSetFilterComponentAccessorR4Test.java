package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptSetFilterComponentAccessorR4}.
 *
 * <p>All FHIR model objects used here are real instances created through their public
 * constructors; only the {@link IAccessorCache} collaborator - which none of the methods
 * under test ever consults and for which the library ships no implementation - is stubbed.
 */
public class ConceptSetFilterComponentAccessorR4Test {

    private static final String PROPERTY = "code";
    private static final String VALUE = "http://snomed.info/sct#123456004";

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private static ValueSet.ConceptSetFilterComponent newFilter() {
        return new ValueSet.ConceptSetFilterComponent();
    }

    private ConceptSetFilterComponentAccessorR4 accessorFor(ValueSet.ConceptSetFilterComponent filter) {
        return new ConceptSetFilterComponentAccessorR4(this.cache, filter);
    }

    // ------------------------------------------------------------------
    // constructor / declared contract
    // ------------------------------------------------------------------

    @Test
    public void testConstructor_wrapsComponentAndExposesFullContract() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertThat(accessor, is(notNullValue()));
        assertThat(accessor, instanceOf(IConceptSetFilterComponentAccessor.class));
        assertThat(accessor, instanceOf(IBackboneElementAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(BackboneElementAccessorR4.class));
        assertThat(accessor, instanceOf(ElementAccessorR4.class));
        assertThat(accessor, instanceOf(BaseAccessorR4.class));
        assertThat(accessor, instanceOf(Accessor.class));
    }

    // ------------------------------------------------------------------
    // getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOp_returnsEmptyWhenNoOperatorIsSet() {
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(newFilter());

        assertEquals(Optional.empty(), accessor.getOp());
    }

    @Test
    public void testGetOp_isNotInfluencedByPropertyOrValue() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        filter.setValue(VALUE);

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        // sanity: the surrounding accessors DO see the data
        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
        assertEquals(Optional.of(VALUE), accessor.getValue());
    }

    @Test
    public void testGetOp_isIdempotentAndLeavesWrappedComponentUntouched() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getOp());
        assertEquals(Optional.empty(), accessor.getOp());

        assertThat(filter.hasOp(), is(false));
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetProperty_returnsWrappedValueWhenPresent() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        assertThat(filter.hasProperty(), is(true));

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
    }

    @Test
    public void testGetProperty_returnsEmptyWhenAbsent() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setValue(VALUE);
        assertThat(filter.hasProperty(), is(false));

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getProperty());
    }

    @Test
    public void testGetProperty_tracksLaterChangesAndOverwrites() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getProperty());

        filter.setProperty(PROPERTY);
        assertEquals(Optional.of(PROPERTY), accessor.getProperty());

        filter.setProperty("system");
        assertEquals(Optional.of("system"), accessor.getProperty());
    }

    @Test
    public void testGetProperty_preservesContentVerbatim() {
        String property = "http://hl7.org/fhir/concept-properties#status";
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(property);

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.of(property), accessor.getProperty());
        assertEquals(property, accessor.getProperty().get());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValue_returnsWrappedValueWhenPresent() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setValue(VALUE);
        assertThat(filter.hasValue(), is(true));

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.of(VALUE), accessor.getValue());
    }

    @Test
    public void testGetValue_returnsEmptyWhenAbsent() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        assertThat(filter.hasValue(), is(false));

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getValue());
    }

    @Test
    public void testGetValue_keepsLastAssignedValue() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.empty(), accessor.getValue());

        filter.setValue(VALUE);
        assertEquals(Optional.of(VALUE), accessor.getValue());

        filter.setValue("1234");
        assertEquals(Optional.of("1234"), accessor.getValue());
    }

    @Test
    public void testGetValue_andGetProperty_doNotInterfere() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
        assertEquals(Optional.empty(), accessor.getValue());

        filter.setValue(VALUE);

        assertEquals(Optional.of(PROPERTY), accessor.getProperty());
        assertEquals(Optional.of(VALUE), accessor.getValue());
    }

    @Test
    public void testTwoAccessorsOverSameComponentAgree() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        filter.setValue(VALUE);

        ConceptSetFilterComponentAccessorR4 first = accessorFor(filter);
        ConceptSetFilterComponentAccessorR4 second = accessorFor(filter);

        assertEquals(first.getOp(), second.getOp());
        assertEquals(first.getProperty(), second.getProperty());
        assertEquals(first.getValue(), second.getValue());
    }

    // ------------------------------------------------------------------
    // side effects on the wrapped model
    // ------------------------------------------------------------------

    @Test
    public void testAccessorsDoNotModifyWrappedComponent() {
        ValueSet.ConceptSetFilterComponent filter = newFilter();
        filter.setProperty(PROPERTY);
        filter.setValue(VALUE);

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(filter);

        accessor.getOp();
        accessor.getProperty();
        accessor.getValue();

        assertThat(filter.hasOp(), is(false));
        assertThat(filter.hasProperty(), is(true));
        assertThat(filter.hasValue(), is(true));
        assertEquals(PROPERTY, filter.getProperty());
        assertEquals(VALUE, filter.getValue());
    }

    // ------------------------------------------------------------------
    // @EqualsAndHashCode(callSuper = true)
    // ------------------------------------------------------------------

    @Test
    public void testEquals_isReflexiveWithStableHashCode() {
        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(newFilter());

        assertEquals(accessor, accessor);

        int firstHash = accessor.hashCode();
        assertEquals(firstHash, accessor.hashCode());
    }

    @Test
    public void testEquals_distinguishesDifferentWrappedComponents() {
        ValueSet.ConceptSetFilterComponent firstFilter = newFilter();
        firstFilter.setValue(VALUE);

        ValueSet.ConceptSetFilterComponent otherFilter = newFilter();
        otherFilter.setValue("something-else");

        ConceptSetFilterComponentAccessorR4 accessor = accessorFor(firstFilter);

        assertNotEquals(accessor, accessorFor(otherFilter));
        assertNotEquals(accessor, (Object) null);
        assertNotEquals(accessor, new Object());
    }
}
