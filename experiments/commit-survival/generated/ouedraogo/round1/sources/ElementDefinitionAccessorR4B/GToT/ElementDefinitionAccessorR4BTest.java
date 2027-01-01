package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.PatternType;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementDefinitionAccessorR4B}.
 *
 * <p>The class under test is exercised with <b>real</b> R4B model objects
 * ({@link ElementDefinition}); only the pure collaborator {@link IAccessorCache} - for which the
 * library ships no public implementation - is stubbed with Mockito.</p>
 */
public class ElementDefinitionAccessorR4BTest {

    private static final String ELEMENT_ID = "StructureDefinition-patient.name";
    private static final String ELEMENT_PATH = "Patient.name";
    private static final String ELEMENT_MAX = "1";
    private static final String ELEMENT_DEFINITION = "The official name of the patient.";
    private static final String ELEMENT_SHORT = "Name of a patient";

    // ----------------------------------------------------------------------
    // fixtures / helpers
    // ----------------------------------------------------------------------

    private static IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    private static ElementDefinition populatedElementDefinition() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId(ELEMENT_ID);
        elementDefinition.setPath(ELEMENT_PATH);
        elementDefinition.setMin(1);
        elementDefinition.setMax(ELEMENT_MAX);
        elementDefinition.setDefinition(ELEMENT_DEFINITION);
        elementDefinition.setShort(ELEMENT_SHORT);
        return elementDefinition;
    }

    private static ElementDefinitionAccessorR4B newAccessor(IAccessorCache cache,
            ElementDefinition elementDefinition) {
        return new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    private static ElementDefinition.TypeRefComponent typeRef(String code) {
        ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
        component.setCode(code);
        return component;
    }

    // ======================================================================
    // 1. constructor + typical use cases (one test per public method)
    // ======================================================================

    @Test
    public void constructorWrapsTheGivenElementDefinitionWithoutError() {
        ElementDefinition elementDefinition = populatedElementDefinition();

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), elementDefinition);

        assertNotNull(accessor);
        // the wrapped definition is observable through the delegating getters
        assertEquals(ELEMENT_PATH, accessor.getPath().get());
        assertEquals(ELEMENT_ID, accessor.getId().get());
    }

    @Test
    public void getIdReturnsTheWrappedIdentifier() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<String> id = accessor.getId();

        assertTrue("getId() must be present when the wrapped definition carries an id", id.isPresent());
        assertEquals(ELEMENT_ID, id.get());
    }

    @Test
    public void getPathReturnsTheWrappedPath() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<String> path = accessor.getPath();

        assertTrue(path.isPresent());
        assertEquals(ELEMENT_PATH, path.get());
    }

    @Test
    public void getMinReturnsTheWrappedMinimumRepetition() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<Integer> min = accessor.getMin();

        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(1), min.get());
    }

    @Test
    public void getMaxReturnsTheWrappedMaximumRepetition() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<String> max = accessor.getMax();

        assertTrue(max.isPresent());
        assertEquals(ELEMENT_MAX, max.get());
    }

    @Test
    public void getDefinitionReturnsTheWrappedDefinition() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<String> definition = accessor.getDefinition();

        assertTrue(definition.isPresent());
        assertEquals(ELEMENT_DEFINITION, definition.get());
    }

    @Test
    public void getShortReturnsTheWrappedShortDescription() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        Optional<String> shortDescription = accessor.getShort();

        assertTrue(shortDescription.isPresent());
        assertEquals(ELEMENT_SHORT, shortDescription.get());
    }

    @Test
    public void getFixedReturnsTheAccessorSuppliedByTheCache() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        StringType fixed = new StringType("male");
        elementDefinition.setFixed(fixed);

        ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(accessor);

        Optional<ITypeAccessor> fixedAccessor = accessor.getFixed();

        assertTrue(fixedAccessor.isPresent());
        assertSame("the cache result must be handed out unchanged", accessor, fixedAccessor.get());
        // the very fixed value must be forwarded to the cache together with the expected accessor type
        Mockito.verify(cache).getAccessor(Mockito.same(fixed), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void getPatternReturnsTheAccessorSuppliedByTheCache() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        PatternType pattern = new PatternType();
        elementDefinition.setPattern(pattern);

        ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class))).thenReturn(accessor);

        Optional<ITypeAccessor> patternAccessor = accessor.getPattern();

        assertTrue(patternAccessor.isPresent());
        assertSame(accessor, patternAccessor.get());
        Mockito.verify(cache).getAccessor(Mockito.same(pattern), Mockito.eq(ITypeAccessor.class));
    }

    @Test
    public void getBindingReturnsTheAccessorSuppliedByTheCache() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        ElementDefinition.BindingComponent binding = elementDefinition.addBinding();
        assertNotNull("addBinding() must create the component", binding);

        ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);
        IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.same(binding),
                Mockito.eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(bindingAccessor);

        Optional<IElementDefinitionBindingComponentAccessor> bindingResult = accessor.getBinding();

        assertTrue(bindingResult.isPresent());
        assertSame(bindingAccessor, bindingResult.get());
    }

    @Test
    public void getTypeMapsEveryTypeComponentThroughTheCacheInOrder() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getType().add(typeRef("string"));
        elementDefinition.getType().add(typeRef("BackboneElement"));

        ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);
        IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(first, second);

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertThat(types, Matchers.hasSize(2));
        assertSame(first, types.get(0));
        assertSame(second, types.get(1));
        Mockito.verify(cache, Mockito.times(2))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    // ======================================================================
    // 2. absent values
    // ======================================================================

    @Test
    public void everyAccessorIsEmptyForABlankElementDefinition() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), new ElementDefinition());

        assertFalse("getId()", accessor.getId().isPresent());
        assertFalse("getPath()", accessor.getPath().isPresent());
        assertFalse("getMin()", accessor.getMin().isPresent());
        assertFalse("getMax()", accessor.getMax().isPresent());
        assertFalse("getDefinition()", accessor.getDefinition().isPresent());
        assertFalse("getShort()", accessor.getShort().isPresent());
        assertFalse("getFixed()", accessor.getFixed().isPresent());
        assertFalse("getPattern()", accessor.getPattern().isPresent());
        assertFalse("getBinding()", accessor.getBinding().isPresent());
        assertThat("getType()", accessor.getType(), Matchers.hasSize(0));
    }

    @Test
    public void getTypeReturnsAnEmptyImmutableListWhenNoTypeIsDefined() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), new ElementDefinition());

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertNotNull(types);
        assertTrue(types.isEmpty());
        assertThat(types, Matchers.<IElementTypeRefComponentAccessor>hasSize(0));
    }

    // ======================================================================
    // 3. edge cases
    // ======================================================================

    @Test
    public void emptyStringsAreReportedAsAbsent() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("");
        elementDefinition.setPath("");
        elementDefinition.setMax("");
        elementDefinition.setDefinition("");
        elementDefinition.setShort("");

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), elementDefinition);

        // HAPI's hasX() means "populated", i.e. non null AND non empty
        assertFalse(accessor.getId().isPresent());
        assertFalse(accessor.getPath().isPresent());
        assertFalse(accessor.getMax().isPresent());
        assertFalse(accessor.getDefinition().isPresent());
        assertFalse(accessor.getShort().isPresent());
    }

    @Test
    public void whitespaceOnlyStringsAreReportedAsPresent() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort(" ");
        elementDefinition.setDefinition("\t\n");

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), elementDefinition);

        assertTrue(accessor.getShort().isPresent());
        assertEquals(" ", accessor.getShort().get());
        assertTrue(accessor.getDefinition().isPresent());
        assertEquals("\t\n", accessor.getDefinition().get());
    }

    @Test
    public void zeroIsAMinimumLikeAnyOtherCardinalityValue() {
        ElementDefinition zero = new ElementDefinition();
        zero.setMin(0);

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), zero);

        assertTrue(accessor.getMin().isPresent());
        assertEquals(Optional.of(0), accessor.getMin());
    }

    @Test
    public void extremeCardinalityValuesAreReturnedVerbatim() {
        ElementDefinition huge = new ElementDefinition();
        huge.setMin(Integer.MAX_VALUE);

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), huge);

        assertEquals(Integer.valueOf(Integer.MAX_VALUE), accessor.getMin().get());
    }

    @Test
    public void longAndUnicodeTextsAreNotAltered() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 512; i++) {
            builder.append('\u00e4').append('\u00fc').append('\u00f6').append('\u00df');
        }
        String longText = builder.toString();

        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setDefinition(longText);
        elementDefinition.setShort(longText);
        elementDefinition.setPath("Patient." + longText.charAt(0));

        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), elementDefinition);

        assertEquals(longText, accessor.getDefinition().get());
        assertEquals(longText, accessor.getShort().get());
        assertEquals("Patient." + longText.charAt(0), accessor.getPath().get());
    }

    @Test
    public void repeatedInvocationsReturnConsistentResults() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        assertEquals(accessor.getId(), accessor.getId());
        assertEquals(accessor.getPath(), accessor.getPath());
        assertEquals(accessor.getMin(), accessor.getMin());
        assertEquals(accessor.getMax(), accessor.getMax());
        assertEquals(accessor.getDefinition(), accessor.getDefinition());
        assertEquals(accessor.getShort(), accessor.getShort());
        assertEquals(accessor.getType(), accessor.getType());
    }

    @Test
    public void accessorExposesTheWholeDeclaredContract() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), new ElementDefinition());

        assertThat(accessor, Matchers.instanceOf(IElementDefinitionAccessor.class));
        assertThat(accessor, Matchers.instanceOf(IBackboneTypeAccessor.class));
        assertThat(accessor, Matchers.instanceOf(ITypeAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void theTypeListReturnedByGetTypeIsImmutable() {
        IAccessorCache cache = newCache();
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getType().add(typeRef("string"));

        ElementDefinitionAccessorR4B accessor = newAccessor(cache, elementDefinition);
        Mockito.when(cache.getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(Mockito.mock(IElementTypeRefComponentAccessor.class));

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        types.add(Mockito.mock(IElementTypeRefComponentAccessor.class));
    }

    // ======================================================================
    // 4. error scenarios - unresolved cache entries
    // ======================================================================

    @Test(expected = NullPointerException.class)
    public void getFixedPropagatesAnUnresolvedCacheEntryAsNullPointerException() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setFixed(new StringType("male"));

        // the cache is not stubbed -> it hands out null
        newAccessor(newCache(), elementDefinition).getFixed();
    }

    @Test(expected = NullPointerException.class)
    public void getPatternPropagatesAnUnresolvedCacheEntryAsNullPointerException() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPattern(new PatternType());

        newAccessor(newCache(), elementDefinition).getPattern();
    }

    @Test(expected = NullPointerException.class)
    public void getBindingPropagatesAnUnresolvedCacheEntryAsNullPointerException() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.addBinding();

        newAccessor(newCache(), elementDefinition).getBinding();
    }

    @Test(expected = NullPointerException.class)
    public void getTypePropagatesAnUnresolvedCacheEntryAsNullPointerException() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.getType().add(typeRef("string"));

        // ImmutableList.toImmutableList() rejects null elements
        newAccessor(newCache(), elementDefinition).getType();
    }

    // ======================================================================
    // 5. generated equals/hashCode basics (Lombok @EqualsAndHashCode(callSuper = true))
    // ======================================================================

    @Test
    public void equalsIsReflexiveAndRejectsForeignInstances() {
        ElementDefinitionAccessorR4B accessor = newAccessor(newCache(), populatedElementDefinition());

        assertEquals(accessor, accessor);
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }
}
