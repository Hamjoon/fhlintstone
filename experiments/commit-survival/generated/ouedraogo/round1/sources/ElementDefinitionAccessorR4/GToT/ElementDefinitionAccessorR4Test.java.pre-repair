/*
 * JUnit 4 test suite for de.fhlintstone.accessors.model.ElementDefinitionAccessorR4.
 *
 * Strategy notes (agreed by the review group):
 *  - No library interface is mocked or subclassed and no concrete IAccessorCache is part of the
 *    allowed API surface, therefore the accessors under test are wired with a null cache.
 *    This is used as an observable property:
 *      * "absent" branches must never touch the cache  -> they succeed with a null cache,
 *      * "present" branches delegate to the cache       -> they fail with NullPointerException.
 *  - The Lombok generated getElementDefinition() is private and is therefore covered indirectly
 *    through the public getters and the "live view" test.
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for {@link ElementDefinitionAccessorR4}.
 */
public class ElementDefinitionAccessorR4Test {

    private static final String ID = "Patient.name.family";
    private static final String PATH = "Patient.name.family";
    private static final String DEFINITION = "http://hl7.org/fhir/StructureDefinition/Patient#Patient.name.family";
    private static final String SHORT = "Family name";
    private static final String MAX = "1..1";
    private static final int MIN = 1;

    private ElementDefinition elementDefinition;
    private ElementDefinitionAccessorR4 accessor;

    @Before
    public void setUp() {
        this.elementDefinition = new ElementDefinition();
        this.elementDefinition.setId(ID);
        this.elementDefinition.setPath(PATH);
        this.elementDefinition.setMin(MIN);
        this.elementDefinition.setMax(MAX);
        this.elementDefinition.setDefinition(DEFINITION);
        this.elementDefinition.setShort(SHORT);

        this.accessor = new ElementDefinitionAccessorR4(null, this.elementDefinition);
    }

    // -----------------------------------------------------------------------------------------
    // Constructor / type contract
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAnAccessorForTheWholeInheritanceChain() {
        assertNotNull(this.accessor);
        assertTrue("must expose the R4 element definition contract",
                this.accessor instanceof IElementDefinitionAccessor);
        assertTrue(this.accessor instanceof IBackboneTypeAccessor);
        assertTrue(this.accessor instanceof ITypeAccessor);
        assertTrue(this.accessor instanceof IElementAccessor);
        assertTrue(this.accessor instanceof IBaseAccessor);
        assertTrue(this.accessor instanceof BackboneTypeAccessorR4);
        assertTrue(this.accessor instanceof TypeAccessorR4);
        assertTrue(this.accessor instanceof ElementAccessorR4);
        assertTrue(this.accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testSimpleGettersNeverTouchTheAccessorCache() {
        ElementDefinitionAccessorR4 cacheFree = new ElementDefinitionAccessorR4(null, this.elementDefinition);

        assertEquals(Optional.of(ID), cacheFree.getId());
        assertEquals(Optional.of(PATH), cacheFree.getPath());
        assertEquals(Optional.of(MIN), cacheFree.getMin());
        assertEquals(Optional.of(MAX), cacheFree.getMax());
        assertEquals(Optional.of(DEFINITION), cacheFree.getDefinition());
        assertEquals(Optional.of(SHORT), cacheFree.getShort());
    }

    // -----------------------------------------------------------------------------------------
    // getId()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetIdReturnsTheWrappedIdWhenItIsDeclared() {
        Optional<String> id = this.accessor.getId();

        assertTrue(id.isPresent());
        assertEquals(ID, id.get());
        assertThat(this.accessor.getId(), equalTo(Optional.of(ID)));
    }

    // -----------------------------------------------------------------------------------------
    // getPath()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetPathReturnsTheWrappedPathWhenItIsDeclared() {
        Optional<String> path = this.accessor.getPath();

        assertTrue(path.isPresent());
        assertEquals(PATH, path.get());
        assertThat(this.accessor.getPath(), equalTo(Optional.of(PATH)));
    }

    // -----------------------------------------------------------------------------------------
    // getMin()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetMinReturnsTheWrappedCardinalityWhenItIsDeclared() {
        Optional<Integer> min = this.accessor.getMin();

        assertTrue(min.isPresent());
        assertEquals(MIN, min.get().intValue());
        assertThat(this.accessor.getMin(), equalTo(Optional.of(MIN)));
    }

    // -----------------------------------------------------------------------------------------
    // getMax()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetMaxReturnsTheWrappedMaxCardinalityWhenItIsDeclared() {
        Optional<String> max = this.accessor.getMax();

        assertTrue(max.isPresent());
        assertEquals(MAX, max.get());
        assertThat(this.accessor.getMax(), equalTo(Optional.of(MAX)));
    }

    // -----------------------------------------------------------------------------------------
    // getDefinition()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetDefinitionReturnsTheWrappedDefinitionUrlWhenItIsDeclared() {
        Optional<String> definition = this.accessor.getDefinition();

        assertTrue(definition.isPresent());
        assertEquals(DEFINITION, definition.get());
        assertThat(this.accessor.getDefinition(), equalTo(Optional.of(DEFINITION)));
    }

    // -----------------------------------------------------------------------------------------
    // getShort()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetShortReturnsTheWrappedShortDescriptionWhenItIsDeclared() {
        Optional<String> shortDescription = this.accessor.getShort();

        assertTrue(shortDescription.isPresent());
        assertEquals(SHORT, shortDescription.get());
        assertThat(this.accessor.getShort(), equalTo(Optional.of(SHORT)));
    }

    // -----------------------------------------------------------------------------------------
    // getFixed()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetFixedIsEmptyWhenNoFixedValueIsDeclared() {
        Optional<ITypeAccessor> fixed = this.accessor.getFixed();

        assertFalse(fixed.isPresent());
        assertEquals(Optional.empty(), fixed);
    }

    @Test
    public void testGetFixedResolvesThroughTheAccessorCacheWhenAFixedValueIsDeclared() {
        this.elementDefinition.setFixed(new StringType("family"));
        assertTrue("precondition: the model must report a fixed value", this.elementDefinition.hasFixed());

        try {
            this.accessor.getFixed();
            fail("Without an IAccessorCache the wrapped Type cannot be resolved, so a failure is expected");
        } catch (NullPointerException expected) {
            // documented behaviour: the wrapped Type is handed over to the cache
        }
    }

    // -----------------------------------------------------------------------------------------
    // getPattern()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetPatternIsEmptyWhenNoPatternIsDeclared() {
        Optional<ITypeAccessor> pattern = this.accessor.getPattern();

        assertFalse(pattern.isPresent());
        assertEquals(Optional.empty(), pattern);
    }

    @Test
    public void testGetPatternResolvesThroughTheAccessorCacheWhenAPatternIsDeclared() {
        this.elementDefinition.setPattern(new StringType("family"));
        assertTrue("precondition: the model must report a pattern", this.elementDefinition.hasPattern());

        try {
            this.accessor.getPattern();
            fail("Without an IAccessorCache the wrapped Type cannot be resolved, so a failure is expected");
        } catch (NullPointerException expected) {
            // documented behaviour: the wrapped Type is handed over to the cache
        }
    }

    // -----------------------------------------------------------------------------------------
    // getBinding()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetBindingIsEmptyWhenNoBindingIsDeclared() {
        Optional<IElementDefinitionBindingComponentAccessor> binding = this.accessor.getBinding();

        assertFalse(binding.isPresent());
        assertEquals(Optional.empty(), binding);
    }

    @Test
    public void testGetBindingResolvesThroughTheAccessorCacheWhenABindingIsDeclared() {
        this.elementDefinition.setBinding(new ElementDefinition.BindingComponent());
        assertTrue("precondition: the model must report a binding", this.elementDefinition.hasBinding());

        try {
            this.accessor.getBinding();
            fail("Without an IAccessorCache the binding component cannot be resolved, so a failure is expected");
        } catch (NullPointerException expected) {
            // documented behaviour: the wrapped component is handed over to the cache
        }
    }

    // -----------------------------------------------------------------------------------------
    // getType()
    // -----------------------------------------------------------------------------------------

    @Test
    public void testGetTypeReturnsAnEmptyImmutableListWhenNoTypesAreDeclared() {
        assertNotNull(this.accessor.getType());
        assertTrue(this.accessor.getType().isEmpty());
        assertEquals(0, this.accessor.getType().size());
        assertThat(this.accessor.getType().size(), equalTo(0));

        try {
            this.accessor.getType().add(null);
            fail("The returned list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // ImmutableList - mutation is rejected
        }
    }

    @Test
    public void testGetTypeResolvesEveryTypeRefComponentThroughTheAccessorCache() {
        this.elementDefinition.addType(new ElementDefinition.TypeRefComponent());
        assertEquals("precondition: exactly one type component", 1, this.elementDefinition.getType().size());

        try {
            this.accessor.getType();
            fail("Without an IAccessorCache the type components cannot be resolved, so a failure is expected");
        } catch (NullPointerException expected) {
            // documented behaviour: every component is handed over to the cache
        }
    }

    // -----------------------------------------------------------------------------------------
    // Boundary values
    // -----------------------------------------------------------------------------------------

    @Test
    public void testMinOfZeroIsReportedAsAPresentValue() {
        this.elementDefinition.setMin(0);
        assertEquals(Optional.of(0), this.accessor.getMin());

        this.elementDefinition.setMin(Integer.MAX_VALUE);
        assertEquals(Optional.of(Integer.MAX_VALUE), this.accessor.getMin());
    }

    @Test
    public void testWildcardMaxIsReportedAsPresent() {
        this.elementDefinition.setMax("*");
        assertEquals(Optional.of("*"), this.accessor.getMax());
    }

    @Test
    public void testWhitespaceOnlyValuesAreStillReportedAsPresent() {
        this.elementDefinition.setId(" ");
        this.elementDefinition.setPath("\t");
        this.elementDefinition.setDefinition(" ");
        this.elementDefinition.setShort(" ");

        assertEquals(Optional.of(" "), this.accessor.getId());
        assertEquals(Optional.of("\t"), this.accessor.getPath());
        assertEquals(Optional.of(" "), this.accessor.getDefinition());
        assertEquals(Optional.of(" "), this.accessor.getShort());
    }

    @Test
    public void testUnicodeAndVeryLongValuesArePassedThroughUnchanged() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            builder.append("Gr\u00fc\u00dfe \u2013 \u4f60\u597d ");
        }
        String longValue = builder.toString();

        this.elementDefinition.setShort(longValue);
        this.elementDefinition.setDefinition("http://example.org/StructureDefinition/x");

        assertEquals(Optional.of(longValue), this.accessor.getShort());
        assertEquals(Optional.of("http://example.org/StructureDefinition/x"), this.accessor.getDefinition());
    }

    // -----------------------------------------------------------------------------------------
    // Wrapper semantics / statelessness
    // -----------------------------------------------------------------------------------------

    @Test
    public void testAccessorAlwaysReadsTheCurrentStateOfTheWrappedElementDefinition() {
        ElementDefinition fresh = new ElementDefinition();
        ElementDefinitionAccessorR4 freshAccessor = new ElementDefinitionAccessorR4(null, fresh);

        assertFalse(freshAccessor.getPath().isPresent());

        fresh.setPath("Observation.value[x]");
        assertEquals(Optional.of("Observation.value[x]"), freshAccessor.getPath());

        fresh.setPath("Observation.component");
        assertEquals(Optional.of("Observation.component"), freshAccessor.getPath());

        fresh.setMin(0);
        assertEquals(Optional.of(0), freshAccessor.getMin());
    }

    @Test
    public void testGettersAreRepeatableAndHaveNoSideEffectsOnTheWrappedModel() {
        assertEquals(Optional.of(PATH), this.accessor.getPath());
        assertEquals(Optional.of(PATH), this.accessor.getPath());
        assertEquals(Optional.of(PATH), this.accessor.getPath());

        assertFalse(this.accessor.getFixed().isPresent());
        assertFalse(this.accessor.getFixed().isPresent());

        assertTrue(this.accessor.getType().isEmpty());
        assertTrue(this.accessor.getType().isEmpty());

        // the wrapped model is untouched
        assertEquals(PATH, this.elementDefinition.getPath());
        assertEquals(MIN, this.elementDefinition.getMin().intValue());
        assertEquals(MAX, this.elementDefinition.getMax());
    }

    @Test
    public void testEachConstructionYieldsADistinctWrapperInstance() {
        ElementDefinitionAccessorR4 other = new ElementDefinitionAccessorR4(null, this.elementDefinition);

        assertNotSame(this.accessor, other);
        assertEquals(this.accessor.getPath(), other.getPath());
        assertEquals(this.accessor.getMin(), other.getMin());
    }

    @Test
    public void testEqualityIsReflexiveAndHashCodeIsStable() {
        assertEquals(this.accessor, this.accessor);
        assertEquals(this.accessor.hashCode(), this.accessor.hashCode());
        assertNotEquals(this.accessor, null);
        assertNotEquals(this.accessor, PATH);
    }

    // -----------------------------------------------------------------------------------------
    // Error scenarios
    // -----------------------------------------------------------------------------------------

    @Test
    public void testConstructingWithANullElementDefinitionIsNotSupported() {
        ElementDefinitionAccessorR4 broken = null;

        try {
            broken = new ElementDefinitionAccessorR4(null, null);
        } catch (NullPointerException rejectedEarly) {
            return; // the constructor chain already refuses a null model
        }

        assertNotNull(broken);
        try {
            broken.getPath();
            fail("A wrapper without a model object must not answer queries");
        } catch (NullPointerException expected) {
            // documented failure mode
        }
    }
}
