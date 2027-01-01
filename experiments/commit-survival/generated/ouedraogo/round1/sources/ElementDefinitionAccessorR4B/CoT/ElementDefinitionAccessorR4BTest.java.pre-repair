package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.hl7.fhir.r4b.model.BooleanType;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.Type;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementDefinitionAccessorR4B}.
 *
 * <p>The only test double used is the {@link IAccessorCache} collaborator, because no concrete
 * implementation of that SPI is part of the API under test. All model objects are real HAPI R4B
 * objects created through their public constructors and setters.</p>
 */
public class ElementDefinitionAccessorR4BTest {

    private IAccessorCache cache;
    private ElementDefinition elementDefinition;
    private ElementDefinitionAccessorR4B accessor;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
        elementDefinition = new ElementDefinition();
        accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static ElementDefinition.TypeRefComponent typeRef(String code) {
        ElementDefinition.TypeRefComponent component = new ElementDefinition.TypeRefComponent();
        component.setCode(code);
        return component;
    }

    private static void setTypes(ElementDefinition definition, String... codes) {
        List<ElementDefinition.TypeRefComponent> types = new ArrayList<>();
        for (String code : codes) {
            types.add(typeRef(code));
        }
        definition.setType(types);
    }

    // ==================================================================
    // constructor / wiring
    // ==================================================================

    @Test
    public void testConstructorWrapsTheGivenElementDefinition() throws Exception {
        Field field = ElementDefinitionAccessorR4B.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        assertSame(elementDefinition, field.get(accessor));
    }

    @Test
    public void testPrivateLombokGetterReturnsTheWrappedElementDefinition() throws Exception {
        Method getter = ElementDefinitionAccessorR4B.class.getDeclaredMethod("getElementDefinition");
        getter.setAccessible(true);
        assertSame(elementDefinition, getter.invoke(accessor));
    }

    @Test
    public void testConstructorKeepsTheSuppliedCacheReferenceUsable() {
        ElementDefinition other = new ElementDefinition();
        ElementDefinitionAccessorR4B second = new ElementDefinitionAccessorR4B(cache, other);

        assertNotNull(second);
        assertFalse(second.getId().isPresent());
        // both accessors share the very same cache instance
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testImplementsTheCompleteAccessorHierarchy() {
        assertTrue(accessor instanceof IElementDefinitionAccessor);
        assertTrue(accessor instanceof IBackboneTypeAccessor);
        assertTrue(accessor instanceof ITypeAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneTypeAccessorR4B);
        assertTrue(accessor instanceof TypeAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
    }

    // ==================================================================
    // getId()
    // ==================================================================

    @Test
    public void testGetIdReturnsValueWhenPresent() {
        elementDefinition.setId("ElementDefinition.id");

        Optional<String> id = accessor.getId();

        assertTrue(id.isPresent());
        assertEquals("ElementDefinition.id", id.get());
        assertThat(id, is(Optional.of("ElementDefinition.id")));
    }

    @Test
    public void testGetIdReturnsEmptyWhenAbsent() {
        Optional<String> id = accessor.getId();

        assertFalse(id.isPresent());
        assertThat(id, is(Optional.empty()));
        assertEquals(Optional.empty(), id);
    }

    // ==================================================================
    // getPath()
    // ==================================================================

    @Test
    public void testGetPathReturnsValueWhenPresent() {
        elementDefinition.setPath("Patient.name.family");

        Optional<String> path = accessor.getPath();

        assertTrue(path.isPresent());
        assertEquals("Patient.name.family", path.get());
    }

    @Test
    public void testGetPathReturnsEmptyWhenAbsent() {
        assertThat(accessor.getPath(), is(Optional.empty()));
    }

    // ==================================================================
    // getMin()
    // ==================================================================

    @Test
    public void testGetMinReturnsValueWhenPresent() {
        elementDefinition.setMin(3);

        Optional<Integer> min = accessor.getMin();

        assertTrue(min.isPresent());
        assertEquals(Integer.valueOf(3), min.get());
    }

    @Test
    public void testGetMinReturnsEmptyWhenAbsent() {
        assertThat(accessor.getMin(), is(Optional.empty()));
    }

    @Test
    public void testGetMinSupportsZeroAsAValidValue() {
        elementDefinition.setMin(0);

        Optional<Integer> min = accessor.getMin();

        assertTrue("min == 0 must not be reported as absent", min.isPresent());
        assertEquals(Integer.valueOf(0), min.get());
    }

    @Test
    public void testGetMinSupportsBoundaryValues() {
        elementDefinition.setMin(-1);
        assertEquals(Integer.valueOf(-1), accessor.getMin().get());

        elementDefinition.setMin(Integer.MAX_VALUE);
        assertEquals(Integer.valueOf(Integer.MAX_VALUE), accessor.getMin().get());
    }

    // ==================================================================
    // getMax()
    // ==================================================================

    @Test
    public void testGetMaxReturnsValueWhenPresent() {
        elementDefinition.setMax("1");

        Optional<String> max = accessor.getMax();

        assertTrue(max.isPresent());
        assertEquals("1", max.get());
    }

    @Test
    public void testGetMaxReturnsEmptyWhenAbsent() {
        assertThat(accessor.getMax(), is(Optional.empty()));
    }

    @Test
    public void testGetMaxSupportsCardinalityStrings() {
        elementDefinition.setMax("*");
        assertEquals("*", accessor.getMax().get());

        elementDefinition.setMax("0..*");
        assertEquals("0..*", accessor.getMax().get());
    }

    // ==================================================================
    // getDefinition()
    // ==================================================================

    @Test
    public void testGetDefinitionReturnsValueWhenPresent() {
        elementDefinition.setDefinition("The name of a patient.");

        Optional<String> definition = accessor.getDefinition();

        assertTrue(definition.isPresent());
        assertEquals("The name of a patient.", definition.get());
    }

    @Test
    public void testGetDefinitionReturnsEmptyWhenAbsent() {
        assertThat(accessor.getDefinition(), is(Optional.empty()));
    }

    // ==================================================================
    // getShort()
    // ==================================================================

    @Test
    public void testGetShortReturnsValueWhenPresent() {
        elementDefinition.setShort("Name of a patient");

        Optional<String> shortValue = accessor.getShort();

        assertTrue(shortValue.isPresent());
        assertEquals("Name of a patient", shortValue.get());
    }

    @Test
    public void testGetShortReturnsEmptyWhenAbsent() {
        assertThat(accessor.getShort(), is(Optional.empty()));
    }

    // ==================================================================
    // getFixed()
    // ==================================================================

    @Test
    public void testGetFixedReturnsCachedAccessorWhenPresent() {
        Type fixed = new StringType("fixed-value");
        elementDefinition.setFixed(fixed);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.eq(fixed), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        Optional<ITypeAccessor> result = accessor.getFixed();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(fixed, ITypeAccessor.class);
    }

    @Test
    public void testGetFixedReturnsEmptyWhenAbsent() {
        Optional<ITypeAccessor> result = accessor.getFixed();

        assertFalse(result.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void testGetFixedPropagatesMissingCacheEntryAsNullPointer() {
        elementDefinition.setFixed(new StringType("fixed-value"));
        // the cache is not stubbed -> it returns null -> Optional.of(null) throws
        accessor.getFixed();
    }

    // ==================================================================
    // getPattern()
    // ==================================================================

    @Test
    public void testGetPatternReturnsCachedAccessorWhenPresent() {
        Type pattern = new BooleanType(Boolean.TRUE);
        elementDefinition.setPattern(pattern);

        ITypeAccessor expected = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.eq(pattern), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(expected);

        Optional<ITypeAccessor> result = accessor.getPattern();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache).getAccessor(pattern, ITypeAccessor.class);
    }

    @Test
    public void testGetPatternReturnsEmptyWhenAbsent() {
        Optional<ITypeAccessor> result = accessor.getPattern();

        assertFalse(result.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(ITypeAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void testGetPatternPropagatesMissingCacheEntryAsNullPointer() {
        elementDefinition.setPattern(new BooleanType(Boolean.FALSE));
        accessor.getPattern();
    }

    @Test
    public void testFixedAndPatternAreResolvedIndependently() {
        Type fixed = new StringType("fixed");
        Type pattern = new BooleanType(Boolean.TRUE);
        elementDefinition.setFixed(fixed);
        elementDefinition.setPattern(pattern);

        ITypeAccessor fixedAccessor = Mockito.mock(ITypeAccessor.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);
        Mockito.when(cache.getAccessor(Mockito.eq(fixed), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(fixedAccessor);
        Mockito.when(cache.getAccessor(Mockito.eq(pattern), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(patternAccessor);

        assertSame(fixedAccessor, accessor.getFixed().get());
        assertSame(patternAccessor, accessor.getPattern().get());
    }

    // ==================================================================
    // getBinding()
    // ==================================================================

    @Test
    public void testGetBindingReturnsCachedAccessorWhenPresent() {
        ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        elementDefinition.setBinding(binding);

        IElementDefinitionBindingComponentAccessor expected =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        Mockito.when(cache.getAccessor(
                        Mockito.eq(binding), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(expected);

        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
        Mockito.verify(cache)
                .getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    }

    @Test
    public void testGetBindingReturnsEmptyWhenAbsent() {
        Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();

        assertFalse(result.isPresent());
        Mockito.verify(cache, Mockito.never())
                .getAccessor(Mockito.any(), Mockito.eq(IElementDefinitionBindingComponentAccessor.class));
    }

    // ==================================================================
    // getType()
    // ==================================================================

    @Test
    public void testGetTypeReturnsEmptyListWhenNoTypesAreDefined() {
        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertNotNull(types);
        assertThat(types, is(empty()));
        assertEquals(0, types.size());
        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGetTypeMapsASingleComponent() {
        setTypes(elementDefinition, "http://hl7.org/fhir/resource-types#Patient");

        IElementTypeRefComponentAccessor expected = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(expected);

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(1, types.size());
        assertSame(expected, types.get(0));
    }

    @Test
    public void testGetTypeMapsAllComponentsInDeclarationOrder() {
        setTypes(elementDefinition, "Patient", "RelatedPerson", "Group");

        IElementTypeRefComponentAccessor first = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor second = Mockito.mock(IElementTypeRefComponentAccessor.class);
        IElementTypeRefComponentAccessor third = Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(first, second, third);

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();

        assertEquals(3, types.size());
        assertSame(first, types.get(0));
        assertSame(second, types.get(1));
        assertSame(third, types.get(2));
        Mockito.verify(cache, Mockito.times(3))
                .getAccessor(Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetTypeResultIsImmutable() {
        setTypes(elementDefinition, "Patient");
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(Mockito.mock(IElementTypeRefComponentAccessor.class));

        ImmutableList<IElementTypeRefComponentAccessor> types = accessor.getType();
        types.add(Mockito.mock(IElementTypeRefComponentAccessor.class));
    }

    @Test(expected = NullPointerException.class)
    public void testGetTypePropagatesMissingCacheEntryAsNullPointer() {
        setTypes(elementDefinition, "Patient");
        // the cache is not stubbed -> ImmutableList.toImmutableList() rejects null
        accessor.getType();
    }

    // ==================================================================
    // cross cutting / behavioural edge cases
    // ==================================================================

    @Test
    public void testSimpleGettersNeverTouchTheCache() {
        elementDefinition.setId("id");
        elementDefinition.setPath("path");
        elementDefinition.setMin(1);
        elementDefinition.setMax("1");
        elementDefinition.setDefinition("definition");
        elementDefinition.setShort("short");

        accessor.getId();
        accessor.getPath();
        accessor.getMin();
        accessor.getMax();
        accessor.getDefinition();
        accessor.getShort();

        Mockito.verifyNoMoreInteractions(cache);
    }

    @Test
    public void testGettersAreRepeatableAndConsistent() {
        elementDefinition.setId("stable-id");
        elementDefinition.setPath("stable.path");
        elementDefinition.setMin(7);

        assertEquals(accessor.getId(), accessor.getId());
        assertEquals(accessor.getPath(), accessor.getPath());
        assertEquals(accessor.getMin(), accessor.getMin());
        assertEquals(Optional.of("stable-id"), accessor.getId());
        assertEquals(Optional.of("stable.path"), accessor.getPath());
        assertEquals(Optional.of(7), accessor.getMin());
        assertEquals(Optional.empty(), accessor.getFixed());
        assertEquals(Optional.empty(), accessor.getPattern());
        assertEquals(Optional.empty(), accessor.getBinding());
    }

    @Test
    public void testAccessorReflectsLateChangesOfTheWrappedElementDefinition() {
        assertFalse(accessor.getPath().isPresent());

        elementDefinition.setPath("Patient.name.family");
        elementDefinition.setMin(2);
        elementDefinition.setMax("*");

        assertEquals("Patient.name.family", accessor.getPath().get());
        assertEquals(Integer.valueOf(2), accessor.getMin().get());
        assertEquals("*", accessor.getMax().get());
    }

    @Test
    public void testSpecialCharactersAndLongTextValues() {
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            longText.append('ä').append('\n').append("\"'\\");
        }
        elementDefinition.setDefinition(longText.toString());
        elementDefinition.setShort("<b>&amp;</b> \"quoted\" \\\\ slash");

        assertEquals(longText.toString(), accessor.getDefinition().get());
        assertEquals("<b>&amp;</b> \"quoted\" \\\\ slash", accessor.getShort().get());
    }

    @Test
    public void testFullyPopulatedElementDefinitionIsMappedCorrectly() {
        elementDefinition.setId("Patient.name");
        elementDefinition.setPath("Patient.name");
        elementDefinition.setMin(0);
        elementDefinition.setMax("1..*");
        elementDefinition.setDefinition("The name of a patient.");
        elementDefinition.setShort("Name");
        setTypes(elementDefinition, "http://hl7.org/fhir/types#String");

        Type fixed = new StringType("fixed");
        Type pattern = new BooleanType(Boolean.TRUE);
        elementDefinition.setFixed(fixed);
        elementDefinition.setPattern(pattern);
        ElementDefinition.BindingComponent binding = new ElementDefinition.BindingComponent();
        elementDefinition.setBinding(binding);

        ITypeAccessor fixedAccessor = Mockito.mock(ITypeAccessor.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);
        IElementDefinitionBindingComponentAccessor bindingAccessor =
                Mockito.mock(IElementDefinitionBindingComponentAccessor.class);
        IElementTypeRefComponentAccessor typeAccessor = Mockito.mock(IElementTypeRefComponentAccessor.class);

        Mockito.when(cache.getAccessor(Mockito.eq(fixed), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(fixedAccessor);
        Mockito.when(cache.getAccessor(Mockito.eq(pattern), Mockito.eq(ITypeAccessor.class)))
                .thenReturn(patternAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.eq(binding), Mockito.eq(IElementDefinitionBindingComponentAccessor.class)))
                .thenReturn(bindingAccessor);
        Mockito.when(cache.getAccessor(
                        Mockito.any(), Mockito.eq(IElementTypeRefComponentAccessor.class)))
                .thenReturn(typeAccessor);

        assertEquals(Optional.of("Patient.name"), accessor.getId());
        assertEquals(Optional.of("Patient.name"), accessor.getPath());
        assertEquals(Optional.of(0), accessor.getMin());
        assertEquals(Optional.of("1..*"), accessor.getMax());
        assertEquals(Optional.of("The name of a patient."), accessor.getDefinition());
        assertEquals(Optional.of("Name"), accessor.getShort());
        assertSame(fixedAccessor, accessor.getFixed().get());
        assertSame(patternAccessor, accessor.getPattern().get());
        assertSame(bindingAccessor, accessor.getBinding().get());
        assertEquals(1, accessor.getType().size());
        assertSame(typeAccessor, accessor.getType().get(0));
    }

    @Test
    public void testTwoAccessorsSharingACacheStayIndependent() {
        ElementDefinition firstDefinition = new ElementDefinition();
        firstDefinition.setPath("first");
        ElementDefinition secondDefinition = new ElementDefinition();
        secondDefinition.setPath("second");

        ElementDefinitionAccessorR4B firstAccessor = new ElementDefinitionAccessorR4B(cache, firstDefinition);
        ElementDefinitionAccessorR4B secondAccessor = new ElementDefinitionAccessorR4B(cache, secondDefinition);

        assertEquals(Optional.of("first"), firstAccessor.getPath());
        assertEquals(Optional.of("second"), secondAccessor.getPath());
        assertEquals(Collections.singletonList(Optional.of("first")),
                Collections.singletonList(firstAccessor.getPath()));
    }

    @Test
    public void testEqualsIsReflexive() {
        assertTrue(accessor.equals(accessor));
        assertTrue(accessor.equals(new ElementDefinitionAccessorR4B(cache, elementDefinition)));
    }

    @Test
    public void testEqualsRejectsNullAndForeignObjects() {
        assertFalse(accessor.equals(null));
        assertFalse(accessor.equals("not an accessor"));
        assertFalse(accessor.equals(new ElementDefinition()));
    }

    @Test
    public void testHashCodeIsStableAndComparable() {
        int first = accessor.hashCode();
        assertEquals(first, accessor.hashCode());
        assertEquals(first, new ElementDefinitionAccessorR4B(cache, elementDefinition).hashCode());
    }
}
