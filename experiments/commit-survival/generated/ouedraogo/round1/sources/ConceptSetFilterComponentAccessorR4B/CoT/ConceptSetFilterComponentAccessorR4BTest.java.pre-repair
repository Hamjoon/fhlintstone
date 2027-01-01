package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ConceptSetFilterComponentAccessorR4B}.
 *
 * <p>All fixtures are real objects: the wrapped model is a genuine
 * {@link ValueSet.ConceptSetFilterComponent} of the R4B model, only the
 * collaborating {@link IAccessorCache} (an opaque infrastructure component that
 * is not touched by the accessors under test) is supplied as a stub.</p>
 */
public class ConceptSetFilterComponentAccessorR4BTest {

    private IAccessorCache cache;
    private ValueSet.ConceptSetFilterComponent filter;
    private ConceptSetFilterComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        filter = new ValueSet.ConceptSetFilterComponent();
        accessor = new ConceptSetFilterComponentAccessorR4B(cache, filter);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static String repeat(String unit, int times) {
        StringBuilder builder = new StringBuilder(unit.length() * times);
        for (int i = 0; i < times; i++) {
            builder.append(unit);
        }
        return builder.toString();
    }

    // ------------------------------------------------------------------
    // 1) constructor / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessor() {
        assertNotNull("the constructor must return a usable accessor", accessor);
    }

    @Test
    public void testAccessorImplementsFullInterfaceHierarchy() {
        assertTrue(accessor instanceof IConceptSetFilterComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4B);
    }

    @Test
    public void testClassIsDeclaredFinal() {
        assertTrue("the wrapper class must stay final",
                Modifier.isFinal(ConceptSetFilterComponentAccessorR4B.class.getModifiers()));
    }

    @Test
    public void testConstructorToleratesNullOrRejectsNullCache() {
        ValueSet.ConceptSetFilterComponent localFilter = new ValueSet.ConceptSetFilterComponent();
        localFilter.setProperty("code");
        try {
            ConceptSetFilterComponentAccessorR4B localAccessor =
                    new ConceptSetFilterComponentAccessorR4B(null, localFilter);
            assertNotNull(localAccessor);
            assertEquals(Optional.of("code"), localAccessor.getProperty());
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Fail-fast on a missing cache is an equally valid contract; both
            // outcomes are accepted, an unexpected exception is not.
        }
    }

    @Test
    public void testAccessorIsUsableThroughItsInterface() {
        IConceptSetFilterComponentAccessor typed = accessor;
        filter.setProperty("code");
        filter.setValue("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        assertThat(typed.getProperty(), is(Optional.of("code")));
        assertThat(typed.getValue(), is(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode")));
        assertFalse(typed.getOp().isPresent());
    }

    // ------------------------------------------------------------------
    // 2) getOp()
    // ------------------------------------------------------------------

    @Test
    public void testGetOpIsEmptyWhenOpIsNotSet() {
        Optional<FilterOperator> op = accessor.getOp();
        assertNotNull("getOp() must never return null", op);
        assertFalse("a filter without op must yield an empty Optional", op.isPresent());
    }

    @Test
    public void testGetOpStaysEmptyWhenOnlyPropertyAndValueAreSet() {
        filter.setProperty("code");
        filter.setValue("abc");

        assertFalse(accessor.getOp().isPresent());
        assertTrue(accessor.getProperty().isPresent());
        assertTrue(accessor.getValue().isPresent());
    }

    @Test
    public void testGetOpReturnsEqualResultOnRepeatedInvocation() {
        Optional<FilterOperator> first = accessor.getOp();
        Optional<FilterOperator> second = accessor.getOp();

        assertEquals(first, second);
        assertFalse(first.isPresent());
    }

    // ------------------------------------------------------------------
    // 3) getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyWhenNotSet() {
        Optional<String> property = accessor.getProperty();
        assertNotNull(property);
        assertFalse(property.isPresent());
        assertThat(property, is(Optional.empty()));
    }

    @Test
    public void testGetPropertyReturnsWrappedValue() {
        filter.setProperty("code");
        assertThat(accessor.getProperty(), is(Optional.of("code")));
        assertEquals(Optional.of("code"), accessor.getProperty());
    }

    @Test
    public void testGetPropertyTreatsEmptyStringAsPresent() {
        filter.setProperty("");
        Optional<String> property = accessor.getProperty();

        assertTrue("an empty string is a value, not 'absent'", property.isPresent());
        assertEquals("", property.get());
    }

    @Test
    public void testGetPropertyPreservesWhitespace() {
        filter.setProperty("  \t code \n ");
        assertThat(accessor.getProperty(), is(Optional.of("  \t code \n ")));
    }

    @Test
    public void testGetPropertyPreservesSpecialCharactersAndUnicode() {
        String value = "äöüß/\\\"'<>{}[]|=、✅‡";
        filter.setProperty(value);
        assertEquals(Optional.of(value), accessor.getProperty());
    }

    @Test
    public void testGetPropertyHandlesVeryLongValue() {
        String longValue = repeat("x", 10_000);
        filter.setProperty(longValue);

        Optional<String> property = accessor.getProperty();
        assertTrue(property.isPresent());
        assertEquals(longValue, property.get());
        assertEquals(longValue.length(), property.get().length());
    }

    @Test
    public void testGetPropertyIsEmptyAfterResetToNull() {
        filter.setProperty("code");
        assertTrue(accessor.getProperty().isPresent());

        filter.setProperty(null);
        assertFalse("resetting the field to null must clear the flag", accessor.getProperty().isPresent());
    }

    @Test
    public void testGetPropertyIsReadThroughOnTheWrappedModel() {
        assertFalse(accessor.getProperty().isPresent());

        filter.setProperty("system");
        assertEquals(Optional.of("system"), accessor.getProperty());

        filter.setProperty("version");
        assertEquals(Optional.of("version"), accessor.getProperty());
    }

    @Test
    public void testGetPropertyIsIdempotent() {
        filter.setProperty("code");
        assertEquals(accessor.getProperty(), accessor.getProperty());
        assertEquals(accessor.getProperty(), accessor.getProperty());
    }

    // ------------------------------------------------------------------
    // 4) getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueIsEmptyWhenNotSet() {
        Optional<String> value = accessor.getValue();
        assertNotNull(value);
        assertFalse(value.isPresent());
        assertThat(value, is(equalTo(Optional.empty())));
    }

    @Test
    public void testGetValueReturnsWrappedValue() {
        filter.setValue("inpatient");
        assertThat(accessor.getValue(), is(Optional.of("inpatient")));
    }

    @Test
    public void testGetValueTreatsEmptyStringAsPresent() {
        filter.setValue("");
        Optional<String> value = accessor.getValue();

        assertTrue(value.isPresent());
        assertEquals("", value.get());
    }

    @Test
    public void testGetValuePreservesSpecialCharactersAndUnicode() {
        String value = "=regex^abc.*\\d+ ✅ 、";
        filter.setValue(value);
        assertEquals(Optional.of(value), accessor.getValue());
    }

    @Test
    public void testGetValueHandlesVeryLongValue() {
        String longValue = repeat("ab", 5_000);
        filter.setValue(longValue);

        Optional<String> value = accessor.getValue();
        assertTrue(value.isPresent());
        assertEquals(longValue, value.get());
    }

    @Test
    public void testGetValueIsEmptyAfterResetToNull() {
        filter.setValue("inpatient");
        assertTrue(accessor.getValue().isPresent());

        filter.setValue(null);
        assertFalse(accessor.getValue().isPresent());
    }

    @Test
    public void testGetValueIsIndependentFromProperty() {
        filter.setProperty("code");
        assertFalse(accessor.getValue().isPresent());

        filter.setValue("abc");
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertEquals(Optional.of("abc"), accessor.getValue());

        filter.setValue(null);
        assertEquals(Optional.of("code"), accessor.getProperty());
        assertFalse(accessor.getValue().isPresent());
    }

    // ------------------------------------------------------------------
    // 5) instance isolation / shared model semantics
    // ------------------------------------------------------------------

    @Test
    public void testAccessorsWrapTheirOwnModelIndependently() {
        ValueSet.ConceptSetFilterComponent other = new ValueSet.ConceptSetFilterComponent();
        other.setProperty("other-property");
        other.setValue("other-value");

        filter.setProperty("property");

        ConceptSetFilterComponentAccessorR4B otherAccessor =
                new ConceptSetFilterComponentAccessorR4B(cache, other);

        assertEquals(Optional.of("property"), accessor.getProperty());
        assertFalse(accessor.getValue().isPresent());
        assertEquals(Optional.of("other-property"), otherAccessor.getProperty());
        assertEquals(Optional.of("other-value"), otherAccessor.getValue());
    }

    @Test
    public void testTwoAccessorsOnTheSameModelReportIdenticalData() {
        filter.setProperty("code");
        filter.setValue("1.0");

        ConceptSetFilterComponentAccessorR4B duplicate =
                new ConceptSetFilterComponentAccessorR4B(cache, filter);

        assertEquals(accessor.getProperty(), duplicate.getProperty());
        assertEquals(accessor.getValue(), duplicate.getValue());
        assertEquals(accessor.getOp(), duplicate.getOp());
    }

    // ------------------------------------------------------------------
    // 6) Object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsRejectsNullAndForeignTypes() {
        assertFalse(accessor.equals(null));
        assertNotEquals(accessor, null);
        assertFalse(accessor.equals("not-an-accessor"));
        assertFalse(accessor.equals(new ValueSet.ConceptSetFilterComponent()));
    }

    @Test
    public void testHashCodeIsStable() {
        int first = accessor.hashCode();
        int second = accessor.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testToStringIsAvailable() {
        assertNotNull(accessor.toString());
    }
}
