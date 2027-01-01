/*
 * JUnit 4 tests for de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
 *
 * Real HAPI FHIR R4 model objects are used; the accessor cache is provided by a small
 * hand written test double so that no library interface is mocked.
 */
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Type;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ConceptPropertyComponentAccessorR4Test {

    private static final String CODE = "code-a";
    private static final String MARKER_EXTENSION_URL = "http://example.org/fhir/StructureDefinition/test-marker";

    private RecordingAccessorCache cache;
    private CodeSystem.ConceptPropertyComponent property;
    private ConceptPropertyComponentAccessorR4 accessor;

    @Before
    public void setUp() {
        cache = new RecordingAccessorCache();
        property = new CodeSystem.ConceptPropertyComponent();
        accessor = new ConceptPropertyComponentAccessorR4(cache, property);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorWrapsPropertyAndImplementsExpectedInterfaces() {
        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptPropertyComponentAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testConstructorProducesIndependentInstancesWrappingTheSameProperty() {
        property.setCode(CODE);
        ConceptPropertyComponentAccessorR4 other =
                new ConceptPropertyComponentAccessorR4(cache, property);

        assertNotNull(other);
        assertEquals(accessor.getCode(), other.getCode());
        assertEquals(accessor.getValue(), other.getValue());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        assertFalse("precondition: no code set", property.hasCode());

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
        assertThat(code, is(Optional.<String>empty()));
    }

    @Test
    public void testGetCodeReturnsCodeWhenCodeIsSet() {
        property.setCode(CODE);
        assertTrue("precondition: code present", property.hasCode());

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, is(Optional.of(CODE)));
    }

    @Test
    public void testGetCodeReturnsCodeVerbatimIncludingSpecialCharacters() {
        String code = "urn:oid:1.2.3.4#/a b_c";
        property.setCode(code);

        assertEquals(code, accessor.getCode().get());
    }

    @Test
    public void testGetCodeDoesNotQueryTheCache() {
        property.setCode(CODE);

        accessor.getCode();

        assertTrue("getCode() must not touch the cache", cache.getRequests().isEmpty());
    }

    // ------------------------------------------------------------------
    // getValue()
    // ------------------------------------------------------------------

    @Test
    public void testGetValueReturnsEmptyOptionalWhenNoValueIsSet() {
        assertFalse("precondition: no value set", property.hasValue());

        Optional<ITypeAccessor> value = accessor.getValue();

        assertNotNull(value);
        assertFalse(value.isPresent());
        assertEquals(Optional.empty(), value);
        assertEquals("getValue() must short circuit without touching the cache",
                0, cache.getRequests().size());
    }

    @Test
    public void testGetValueReturnsAccessorResolvedByTheCache() {
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        assertTrue("precondition: HAPI reports the value as present", property.hasValue());

        StubTypeAccessor expected = new StubTypeAccessor();
        cache.register(typeValue, expected);

        Optional<ITypeAccessor> actual = accessor.getValue();

        assertTrue(actual.isPresent());
        assertSame(expected, actual.get());
        assertEquals(Collections.singletonList(typeValue), cache.getRequests());
    }

    @Test
    public void testGetValueResolvesTheLatestPropertyValueOnEveryCall() {
        Type first = newNonEmptyType();
        Type second = newNonEmptyType();
        StubTypeAccessor firstAccessor = new StubTypeAccessor();
        StubTypeAccessor secondAccessor = new StubTypeAccessor();
        cache.register(first, firstAccessor);
        cache.register(second, secondAccessor);

        property.setValue(first);
        assertSame(firstAccessor, accessor.getValue().get());

        property.setValue(second);
        assertSame(secondAccessor, accessor.getValue().get());

        assertEquals(Arrays.asList(first, second), cache.getRequests());
    }

    @Test
    public void testGetValueDoesNotModifyTheWrappedProperty() {
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        cache.register(typeValue, new StubTypeAccessor());

        accessor.getValue();

        assertSame(typeValue, property.getValue());
        assertTrue(property.hasValue());
    }

    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        property.setCode(CODE);
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        StubTypeAccessor stub = new StubTypeAccessor();
        cache.register(typeValue, stub);

        assertEquals(accessor.getCode(), accessor.getCode());
        assertEquals(accessor.getValue(), accessor.getValue());
        assertEquals(Optional.of(stub), accessor.getValue());
    }

    @Test
    public void testAccessorExposesCodeAndValueTogether() {
        Type typeValue = newNonEmptyType();
        property.setCode(CODE);
        property.setValue(typeValue);
        StubTypeAccessor stub = new StubTypeAccessor();
        cache.register(typeValue, stub);

        assertEquals(CODE, accessor.getCode().get());
        assertSame(stub, accessor.getValue().get());
    }

    // ------------------------------------------------------------------
    // equals / hashCode contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        assertTrue(accessor.equals(accessor));
        assertEquals(accessor, accessor);
    }

    @Test
    public void testHashCodeIsStable() {
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testEqualsReturnsFalseForNull() {
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testEqualsReturnsFalseForForeignObjects() {
        assertFalse(accessor.equals(new Object()));
        assertFalse(accessor.equals(CODE));
        assertFalse(accessor.equals(property));
    }

    // ------------------------------------------------------------------
    // Edge cases / exception handling
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeAlwaysMirrorsHasCodeOfTheWrappedProperty() {
        // no code at all
        assertEquals(property.hasCode(), accessor.getCode().isPresent());

        // empty string
        property.setCode("");
        assertEquals(property.hasCode(), accessor.getCode().isPresent());
        if (property.hasCode()) {
            assertEquals("", accessor.getCode().get());
        }

        // blank string
        property.setCode("   ");
        assertEquals(property.hasCode(), accessor.getCode().isPresent());

        // cleared again
        property.setCode(null);
        assertFalse(property.hasCode());
        assertFalse(accessor.getCode().isPresent());
    }

    @Test
    public void testGetValueThrowsNullPointerExceptionWhenCacheHasNoEntryForTheValue() {
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        assertTrue("precondition: value present", property.hasValue());
        // nothing registered -> the cache returns null -> Optional.of(null) fails

        try {
            accessor.getValue();
            fail("expected a NullPointerException because Optional.of(..) rejects null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetValueThrowsClassCastExceptionWhenCacheReturnsAnIncompatibleAccessor() {
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        cache.register(typeValue, new MarkerAccessor()); // not an ITypeAccessor

        try {
            accessor.getValue();
            fail("expected a ClassCastException for a wrongly typed cache entry");
        } catch (ClassCastException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testGetValueStillShortCircuitsAfterTheValueWasRemovedAgain() {
        Type typeValue = newNonEmptyType();
        property.setValue(typeValue);
        cache.register(typeValue, new StubTypeAccessor());
        assertTrue(accessor.getValue().isPresent());

        property.setValue(null);
        assertFalse(property.hasValue());
        assertFalse(accessor.getValue().isPresent());
    }

    // ------------------------------------------------------------------
    // Helpers / test doubles (hand written, no mocking of library types)
    // ------------------------------------------------------------------

    /**
     * Builds a {@link Type} instance that the HAPI model treats as "present".
     */
    private static Type newNonEmptyType() {
        Type type = new Type();
        type.addExtension(new Extension(MARKER_EXTENSION_URL));
        return type;
    }

    /** Minimal {@link IAccessorCache} that records every lookup. */
    private static final class RecordingAccessorCache implements IAccessorCache {

        private final Map<Object, IAccessor> accessors = new IdentityHashMap<Object, IAccessor>();
        private final List<Object> requests = new ArrayList<Object>();

        void register(Object modelObject, IAccessor modelAccessor) {
            accessors.put(modelObject, modelAccessor);
        }

        List<Object> getRequests() {
            return Collections.unmodifiableList(requests);
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requests.add(modelObject);
            return accessors.get(modelObject);
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requests.add(modelObject);
            return accessorType.cast(accessors.get(modelObject));
        }
    }

    /** Minimal {@link ITypeAccessor} used only as a cached result. */
    private static final class StubTypeAccessor implements ITypeAccessor {

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(String name) {
            return Optional.empty();
        }
    }

    /** Plain marker accessor that is deliberately NOT an {@link ITypeAccessor}. */
    private static final class MarkerAccessor implements IAccessor {
    }
}
