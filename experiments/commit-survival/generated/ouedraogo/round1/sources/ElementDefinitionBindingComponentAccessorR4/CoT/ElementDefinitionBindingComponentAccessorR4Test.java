package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.Before;
import org.junit.Test;

/**
 * JUnit 4 test suite for {@link ElementDefinitionBindingComponentAccessorR4}.
 *
 * <p>The class under test declares exactly four public members:</p>
 * <ul>
 *   <li>{@code ElementDefinitionBindingComponentAccessorR4(IAccessorCache, ElementDefinitionBindingComponent)}</li>
 *   <li>{@code Optional<Boolean> isRequired()}</li>
 *   <li>{@code Optional<BindingStrength> getStrength()}</li>
 *   <li>{@code Optional<String> getValueSet()}</li>
 * </ul>
 *
 * <p>Inherited members ({@code children()}, {@code getChildByName(String)}, {@code toString()}) are
 * implemented by {@code ElementAccessorR4} / {@code BaseAccessorR4} and are exercised by the
 * corresponding test classes of those super types.</p>
 */
public class ElementDefinitionBindingComponentAccessorR4Test {

    /** Cache stub required by the super constructor (never used by the methods under test). */
    private IAccessorCache cache;

    /** The wrapped HAPI model object. */
    private ElementDefinitionBindingComponent component;

    /** The accessor under test. */
    private ElementDefinitionBindingComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = mock(IAccessorCache.class);
        component = new ElementDefinitionBindingComponent();
        accessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinitionBindingComponent componentWithStrength(
            org.hl7.fhir.r4.model.Enumerations.BindingStrength strength) {
        ElementDefinitionBindingComponent c = new ElementDefinitionBindingComponent();
        c.setStrength(strength);
        return c;
    }

    private ElementDefinitionBindingComponentAccessorR4 accessorFor(
            ElementDefinitionBindingComponent c) {
        return new ElementDefinitionBindingComponentAccessorR4(cache, c);
    }

    // ==================================================================
    // Constructor
    // ==================================================================

    @Test
    public void testConstructorCreatesAccessorImplementingAllExpectedTypes() {
        assertNotNull(accessor);
        assertTrue("accessor must implement the binding component accessor contract",
                accessor instanceof IElementDefinitionBindingComponentAccessor);
        assertTrue("accessor must implement the element accessor contract",
                accessor instanceof IElementAccessor);
        assertTrue("accessor must implement the base accessor contract",
                accessor instanceof IBaseAccessor);
        assertTrue("accessor must implement the generic accessor contract",
                accessor instanceof IAccessor);
        assertTrue("accessor must be built on the R4 element accessor",
                accessor instanceof ElementAccessorR4);
        assertTrue("accessor must be built on the R4 base accessor",
                accessor instanceof BaseAccessorR4);
        assertTrue("accessor must be built on the generic accessor",
                accessor instanceof Accessor);
    }

    @Test
    public void testConstructorAcceptsFullyPopulatedComponent() {
        ElementDefinitionBindingComponent populated = new ElementDefinitionBindingComponent();
        populated.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        populated.setValueSet("http://www.hl7.org/fhir/ValueSet/administrative-gender");

        ElementDefinitionBindingComponentAccessorR4 a = accessorFor(populated);

        assertNotNull(a);
        assertEquals(Optional.of(Boolean.TRUE), a.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), a.getStrength());
        assertEquals(Optional.of("http://www.hl7.org/fhir/ValueSet/administrative-gender"),
                a.getValueSet());
    }

    // ==================================================================
    // isRequired()
    // ==================================================================

    @Test
    public void testIsRequiredReturnsEmptyWhenNoStrengthIsSet() {
        Optional<Boolean> result = accessor.isRequired();

        assertNotNull("the Optional itself must never be null", result);
        assertFalse("an unset strength must yield an empty Optional", result.isPresent());
    }

    @Test
    public void testIsRequiredReturnsTrueForRequiredStrength() {
        ElementDefinitionBindingComponent required =
                componentWithStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);

        assertEquals(Optional.of(Boolean.TRUE), accessorFor(required).isRequired());
    }

    @Test
    public void testIsRequiredReturnsFalseForExtensibleStrength() {
        ElementDefinitionBindingComponent extensible =
                componentWithStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);

        assertEquals(Optional.of(Boolean.FALSE), accessorFor(extensible).isRequired());
    }

    @Test
    public void testIsRequiredReturnsFalseForPreferredStrength() {
        ElementDefinitionBindingComponent preferred =
                componentWithStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);

        assertEquals(Optional.of(Boolean.FALSE), accessorFor(preferred).isRequired());
    }

    @Test
    public void testIsRequiredReturnsFalseForExampleStrength() {
        ElementDefinitionBindingComponent example =
                componentWithStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);

        assertEquals(Optional.of(Boolean.FALSE), accessorFor(example).isRequired());
    }

    @Test
    public void testIsRequiredIsConsistentWithGetStrength() {
        for (org.hl7.fhir.r4.model.Enumerations.BindingStrength s
                : new org.hl7.fhir.r4.model.Enumerations.BindingStrength[] {
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED,
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE,
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED,
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE }) {
            ElementDefinitionBindingComponentAccessorR4 a =
                    accessorFor(componentWithStrength(s));

            Optional<Boolean> isRequired = a.isRequired();
            Optional<BindingStrength> strength = a.getStrength();

            assertTrue("every real strength must be resolvable", strength.isPresent());
            assertTrue("every real strength must answer isRequired()", isRequired.isPresent());
            assertEquals(BindingStrength.REQUIRED == strength.get(), isRequired.get());
        }
    }

    // ==================================================================
    // getStrength()
    // ==================================================================

    @Test
    public void testGetStrengthReturnsEmptyWhenNoStrengthIsSet() {
        Optional<BindingStrength> result = accessor.getStrength();

        assertNotNull("the Optional itself must never be null", result);
        assertFalse("an unset strength must yield an empty Optional", result.isPresent());
    }

    @Test
    public void testGetStrengthMapsRequired() {
        assertEquals(Optional.of(BindingStrength.REQUIRED),
                accessorFor(componentWithStrength(
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED)).getStrength());
    }

    @Test
    public void testGetStrengthMapsExtensible() {
        assertEquals(Optional.of(BindingStrength.EXTENSIBLE),
                accessorFor(componentWithStrength(
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE)).getStrength());
    }

    @Test
    public void testGetStrengthMapsPreferred() {
        assertEquals(Optional.of(BindingStrength.PREFERRED),
                accessorFor(componentWithStrength(
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED)).getStrength());
    }

    @Test
    public void testGetStrengthMapsExample() {
        assertEquals(Optional.of(BindingStrength.EXAMPLE),
                accessorFor(componentWithStrength(
                        org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE)).getStrength());
    }

    /**
     * Edge case: HAPI models expose a {@code NULL} sentinel for coded enumerations. Such a value
     * must never be translated into the wrapper enum - either {@code hasStrength()} is false or
     * the {@code default:} branch of the switch is taken, in both cases the result must be empty.
     */
    @Test
    public void testGetStrengthReturnsEmptyForFhirNullSentinel() {
        ElementDefinitionBindingComponent nullSentinel =
                componentWithStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.NULL);

        Optional<BindingStrength> result = accessorFor(nullSentinel).getStrength();

        assertNotNull(result);
        assertFalse("the HAPI NULL sentinel must not be mapped to a wrapper enum value",
                result.isPresent());
    }

    // ==================================================================
    // getValueSet()
    // ==================================================================

    @Test
    public void testGetValueSetReturnsEmptyWhenNoValueSetIsSet() {
        Optional<String> result = accessor.getValueSet();

        assertNotNull("the Optional itself must never be null", result);
        assertFalse("an unset value set must yield an empty Optional", result.isPresent());
    }

    @Test
    public void testGetValueSetReturnsConfiguredCanonicalUri() {
        String uri = "http://www.hl7.org/fhir/ValueSet/administrative-gender";
        component.setValueSet(uri);

        assertEquals(Optional.of(uri), accessor.getValueSet());
    }

    /**
     * Edge case: whether an empty string counts as "present" is decided by HAPI's
     * {@code hasValueSet()}. The accessor must simply forward whatever the model reports and
     * must never return a mismatching payload.
     */
    @Test
    public void testGetValueSetHandlesEmptyStringConsistently() {
        component.setValueSet("");

        Optional<String> result = accessor.getValueSet();

        assertNotNull(result);
        if (result.isPresent()) {
            assertEquals("a present value must be forwarded verbatim", "", result.get());
        }
    }

    /**
     * Edge case: the accessor must not modify (trim, lower-case, …) the wrapped canonical URI.
     */
    @Test
    public void testGetValueSetForwardsValueVerbatimWithoutTrimming() {
        String uri = "  http://example.org/ValueSet/spaced  ";
        component.setValueSet(uri);

        Optional<String> result = accessor.getValueSet();

        assertNotNull(result);
        if (result.isPresent()) {
            assertEquals("the raw URI must be returned unchanged", uri, result.get());
        }
    }

    @Test
    public void testGetValueSetAndStrengthAreIndependent() {
        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);
        component.setValueSet("http://example.org/ValueSet/only-strength");

        assertEquals(Optional.of(BindingStrength.PREFERRED), accessor.getStrength());
        assertEquals(Optional.of("http://example.org/ValueSet/only-strength"),
                accessor.getValueSet());

        ElementDefinitionBindingComponent onlyValueSet = new ElementDefinitionBindingComponent();
        onlyValueSet.setValueSet("http://example.org/ValueSet/only-valueset");
        ElementDefinitionBindingComponentAccessorR4 a = accessorFor(onlyValueSet);

        assertFalse(a.getStrength().isPresent());
        assertEquals(Optional.of("http://example.org/ValueSet/only-valueset"), a.getValueSet());
    }

    // ==================================================================
    // Behavioural / state edge cases
    // ==================================================================

    @Test
    public void testChangesToWrappedComponentAreVisibleThroughAccessor() {
        assertFalse(accessor.isRequired().isPresent());
        assertFalse(accessor.getStrength().isPresent());
        assertFalse(accessor.getValueSet().isPresent());

        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        component.setValueSet("http://example.org/ValueSet/late-bound");

        assertEquals(Optional.of(Boolean.TRUE), accessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of("http://example.org/ValueSet/late-bound"),
                accessor.getValueSet());
    }

    @Test
    public void testRepeatedInvocationsReturnStableResults() {
        component.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);
        component.setValueSet("http://example.org/ValueSet/stable");

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(Boolean.FALSE), accessor.isRequired());
            assertEquals(Optional.of(BindingStrength.EXTENSIBLE), accessor.getStrength());
            assertEquals(Optional.of("http://example.org/ValueSet/stable"),
                    accessor.getValueSet());
        }
    }

    @Test
    public void testAccessorsWrappingDifferentComponentsAreIndependent() {
        ElementDefinitionBindingComponent first = new ElementDefinitionBindingComponent();
        first.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        first.setValueSet("http://example.org/ValueSet/first");

        ElementDefinitionBindingComponent second = new ElementDefinitionBindingComponent();
        second.setValueSet("http://example.org/ValueSet/second");

        ElementDefinitionBindingComponentAccessorR4 firstAccessor = accessorFor(first);
        ElementDefinitionBindingComponentAccessorR4 secondAccessor = accessorFor(second);

        assertEquals(Optional.of(Boolean.TRUE), firstAccessor.isRequired());
        assertEquals(Optional.of(BindingStrength.REQUIRED), firstAccessor.getStrength());
        assertEquals(Optional.of("http://example.org/ValueSet/first"), firstAccessor.getValueSet());

        assertFalse(secondAccessor.isRequired().isPresent());
        assertFalse(secondAccessor.getStrength().isPresent());
        assertEquals(Optional.of("http://example.org/ValueSet/second"), secondAccessor.getValueSet());
    }

    /**
     * Exception scenario: the contract does not specify a behaviour for a {@code null} wrapped
     * component. Acceptable outcomes are a fail-fast {@link NullPointerException} (propagated from
     * the super constructor) or a successfully created accessor - any other exception type is a bug.
     */
    @Test
    public void testConstructorWithNullComponentFailsFastOnly() {
        try {
            ElementDefinitionBindingComponentAccessorR4 a =
                    new ElementDefinitionBindingComponentAccessorR4(cache, null);
            assertNotNull("if construction succeeds the instance must not be null", a);
        } catch (NullPointerException expectedFailFast) {
            // acceptable: fail fast on a null model object
        } catch (RuntimeException unexpected) {
            fail("unexpected exception type for a null component: " + unexpected);
        }
    }
}

###Test END##
