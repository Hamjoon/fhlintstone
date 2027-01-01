package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BindingStrength;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementDefinitionBindingComponentAccessorR4B}.
 *
 * <p>Covers
 * <ul>
 *   <li>the constructor / interface contract,</li>
 *   <li>{@code isRequired()},</li>
 *   <li>{@code getStrength()} (including the unmapped {@code default:} branch),</li>
 *   <li>{@code getValueSet()},</li>
 *   <li>typical use cases, boundary values and error scenarios.</li>
 * </ul>
 *
 * <p>All wrapped models are real HAPI R4B objects; no library type is mocked or subclassed.
 */
public class ElementDefinitionBindingComponentAccessorR4BTest {

    /** Canonical FHIR ValueSet URI used by most tests. */
    private static final String VALUE_SET_URI =
            "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * None of the three accessors under test reads the cache, and the library publishes no
     * concrete {@link IAccessorCache} implementation that could be instantiated here (mocking
     * library types is out of scope), therefore {@code null} is handed to the constructor.
     */
    private static final IAccessorCache NO_CACHE = null;

    /** The model object wrapped by the accessor under test. */
    private ElementDefinitionBindingComponent component;

    @Before
    public void setUp() {
        component = new ElementDefinitionBindingComponent();
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ElementDefinitionBindingComponentAccessorR4B accessorUnderTest() {
        return new ElementDefinitionBindingComponentAccessorR4B(NO_CACHE, component);
    }

    private ElementDefinitionBindingComponentAccessorR4B accessorFor(
            ElementDefinitionBindingComponent model) {
        return new ElementDefinitionBindingComponentAccessorR4B(NO_CACHE, model);
    }

    private static void expectNullPointerException(Runnable action) {
        try {
            action.run();
            fail("Expected a NullPointerException to be thrown");
        } catch (NullPointerException expected) {
            // the wanted outcome
        }
    }

    // ==================================================================
    // Constructor / object contract
    // ==================================================================

    @Test
    public void testConstructorCreatesAccessorImplementingFullInterfaceHierarchy() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        assertNotNull(accessor);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
        assertThat(accessor, instanceOf(IElementDefinitionBindingComponentAccessor.class));
        assertThat(accessor, instanceOf(IElementAccessor.class));
        assertThat(accessor, instanceOf(IBaseAccessor.class));
        assertThat(accessor, instanceOf(IAccessor.class));
    }

    @Test
    public void testConstructorStoresTheGivenComponentIndependentlyPerInstance() {
        ElementDefinitionBindingComponent other = new ElementDefinitionBindingComponent();
        other.setValueSet("http://example.org/ValueSet/other");
        other.setStrength(Enumerations.BindingStrength.EXAMPLE);

        ElementDefinitionBindingComponentAccessorR4B emptyView = accessorUnderTest();
        ElementDefinitionBindingComponentAccessorR4B otherView = accessorFor(other);

        assertThat(emptyView.getValueSet(), equalTo(Optional.<String>empty()));
        assertThat(emptyView.getStrength(), equalTo(Optional.<BindingStrength>empty()));

        assertThat(otherView.getValueSet(),
                equalTo(Optional.of("http://example.org/ValueSet/other")));
        assertThat(otherView.getStrength(), equalTo(Optional.of(BindingStrength.EXAMPLE)));
    }

    @Test
    public void testGeneratedEqualityContractIsSelfConsistent() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        // only implementation agnostic properties are asserted (@EqualsAndHashCode(callSuper = true))
        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
    }

    // ==================================================================
    // isRequired()
    // ==================================================================

    @Test
    public void testIsRequiredIsEmptyWhenNoStrengthIsDeclared() {
        assertFalse("precondition: the model reports no strength", component.hasStrength());

        Optional<Boolean> result = accessorUnderTest().isRequired();

        assertThat(result, equalTo(Optional.<Boolean>empty()));
        assertFalse(result.isPresent());
    }

    @Test
    public void testIsRequiredIsTrueForRequiredStrength() {
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        assertThat(accessorUnderTest().isRequired(), equalTo(Optional.of(Boolean.TRUE)));
    }

    @Test
    public void testIsRequiredIsFalseForAllNonRequiredStrengths() {
        Enumerations.BindingStrength[] nonRequired = {
            Enumerations.BindingStrength.EXTENSIBLE,
            Enumerations.BindingStrength.PREFERRED,
            Enumerations.BindingStrength.EXAMPLE
        };

        for (Enumerations.BindingStrength strength : nonRequired) {
            ElementDefinitionBindingComponent model = new ElementDefinitionBindingComponent();
            model.setStrength(strength);

            assertThat("isRequired() for strength " + strength,
                    accessorFor(model).isRequired(), equalTo(Optional.of(Boolean.FALSE)));
        }
    }

    @Test
    public void testIsRequiredIsFalseButStrengthIsEmptyForUnmappedNullConstant() {
        // HAPI always provides a NULL enum constant; the field is then "present" ...
        component.setStrength(Enumerations.BindingStrength.NULL);
        assertTrue("precondition: HAPI reports the field as present", component.hasStrength());

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        // ... but the switch has no matching case, so the default branch yields empty() ...
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        // ... while isRequired() simply compares against REQUIRED and answers false.
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
    }

    // ==================================================================
    // getStrength()
    // ==================================================================

    @Test
    public void testGetStrengthIsEmptyWhenNoStrengthIsDeclared() {
        assertFalse(component.hasStrength());

        Optional<BindingStrength> result = accessorUnderTest().getStrength();

        assertThat(result, equalTo(Optional.<BindingStrength>empty()));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetStrengthMapsEveryKnownFhirStrength() {
        assertStrengthMapping(Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED);
        assertStrengthMapping(Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE);
        assertStrengthMapping(Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED);
        assertStrengthMapping(Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE);
    }

    @Test
    public void testGetStrengthIsEmptyForUnmappedNullConstantAndNeverReturnsLibraryNull() {
        component.setStrength(Enumerations.BindingStrength.NULL);

        Optional<BindingStrength> result = accessorUnderTest().getStrength();

        assertThat(result, equalTo(Optional.<BindingStrength>empty()));
        // the library's own BindingStrength.NULL must not leak out of the accessor
        assertThat(result.orElse(BindingStrength.NULL), equalTo(BindingStrength.NULL));
    }

    @Test
    public void testGetStrengthAndIsRequiredStayConsistentAcrossMutations() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.PREFERRED)));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));

        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));

        component.setStrength(null); // clearing the field again
        assertFalse(component.hasStrength());
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
    }

    // ==================================================================
    // getValueSet()
    // ==================================================================

    @Test
    public void testGetValueSetIsEmptyWhenNoValueSetIsDeclared() {
        assertFalse(component.hasValueSet());

        Optional<String> result = accessorUnderTest().getValueSet();

        assertThat(result, equalTo(Optional.<String>empty()));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetValueSetReturnsConfiguredUriVerbatim() {
        String uriWithVersionQualifier = "http://example.org/ValueSet/lab-observes|4.0.0";
        component.setValueSet(uriWithVersionQualifier);

        Optional<String> result = accessorUnderTest().getValueSet();

        assertThat(result, equalTo(Optional.of(uriWithVersionQualifier)));
        // no trimming, parsing or normalisation happens
        assertEquals(uriWithVersionQualifier, result.get());
    }

    @Test
    public void testGetValueSetReportsBlankValuesAsPresent() {
        component.setValueSet("");
        assertTrue("precondition: an empty string is still 'set'", component.hasValueSet());
        assertThat(accessorUnderTest().getValueSet(), equalTo(Optional.of("")));

        component.setValueSet("   ");
        assertThat(accessorUnderTest().getValueSet(), equalTo(Optional.of("   ")));
    }

    @Test
    public void testGetValueSetIsEmptyAgainAfterBeingCleared() {
        component.setValueSet(VALUE_SET_URI);
        assertThat(accessorUnderTest().getValueSet(), equalTo(Optional.of(VALUE_SET_URI)));

        component.setValueSet(null);
        assertFalse("precondition: the model no longer reports a value set",
                component.hasValueSet());

        assertThat(accessorUnderTest().getValueSet(), equalTo(Optional.<String>empty()));
    }

    // ==================================================================
    // Cross cutting behaviour / error scenarios
    // ==================================================================

    @Test
    public void testAllThreeAccessorsAreEmptyForAFreshlyCreatedComponent() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        assertThat(accessor.isRequired(), equalTo(Optional.<Boolean>empty()));
        assertThat(accessor.getStrength(), equalTo(Optional.<BindingStrength>empty()));
        assertThat(accessor.getValueSet(), equalTo(Optional.<String>empty()));
    }

    @Test
    public void testAccessorIsALiveProjectionOfTheWrappedModel() {
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        // mutate the model *after* the accessor was created
        component.setValueSet(VALUE_SET_URI);
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        assertThat(accessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URI)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));

        // reading the accessors must not modify the model
        assertTrue(component.hasValueSet());
        assertTrue(component.hasStrength());
    }

    @Test
    public void testRepeatedCallsAreIdempotent() {
        component.setValueSet(VALUE_SET_URI);
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        for (int i = 0; i < 5; i++) {
            assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.FALSE)));
            assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.EXTENSIBLE)));
            assertThat(accessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URI)));
        }
    }

    @Test
    public void testFullyConfiguredComponentIsExposedCorrectly() {
        component.setValueSet(VALUE_SET_URI);
        component.setStrength(Enumerations.BindingStrength.REQUIRED);

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorUnderTest();

        assertThat(accessor.getValueSet(), equalTo(Optional.of(VALUE_SET_URI)));
        assertThat(accessor.getStrength(), equalTo(Optional.of(BindingStrength.REQUIRED)));
        assertThat(accessor.isRequired(), equalTo(Optional.of(Boolean.TRUE)));
    }

    @Test
    public void testNullWrappedComponentSurfacesAsNullPointerException() {
        final ElementDefinitionBindingComponentAccessorR4B[] created =
                new ElementDefinitionBindingComponentAccessorR4B[1];

        try {
            created[0] = new ElementDefinitionBindingComponentAccessorR4B(NO_CACHE, null);
        } catch (NullPointerException rejectedEarly) {
            // A rejecting constructor (inside one of the super calls) is equally acceptable,
            // so the test must not depend on *where* the NPE is raised.
            return;
        }

        expectNullPointerException(new Runnable() {
            @Override
            public void run() {
                created[0].isRequired();
            }
        });
        expectNullPointerException(new Runnable() {
            @Override
            public void run() {
                created[0].getStrength();
            }
        });
        expectNullPointerException(new Runnable() {
            @Override
            public void run() {
                created[0].getValueSet();
            }
        });
    }

    // ------------------------------------------------------------------
    // shared assertion helper for the enum mapping table
    // ------------------------------------------------------------------

    private void assertStrengthMapping(Enumerations.BindingStrength fhirStrength,
            BindingStrength expected) {
        ElementDefinitionBindingComponent model = new ElementDefinitionBindingComponent();
        model.setStrength(fhirStrength);
        assertThat(model.hasStrength(), equalTo(true));

        ElementDefinitionBindingComponentAccessorR4B accessor = accessorFor(model);

        assertThat(accessor.getStrength(), notNullValue());
        assertThat(accessor.getStrength(), equalTo(Optional.of(expected)));
        assertThat(accessor.isRequired(),
                equalTo(Optional.of(expected == BindingStrength.REQUIRED)));
    }
}
