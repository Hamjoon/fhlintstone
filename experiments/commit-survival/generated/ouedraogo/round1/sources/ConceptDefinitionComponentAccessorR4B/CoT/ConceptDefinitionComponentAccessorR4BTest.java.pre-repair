package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ConceptDefinitionComponentAccessorR4B}.
 *
 * <p>A small hand written {@link IAccessorCache} stub is used: it records every lookup and
 * synthesises an instance of the requested accessor type, so that the mapping performed by
 * {@code getProperty()} and {@code getChildConcept()} can be observed.</p>
 */
public class ConceptDefinitionComponentAccessorR4BTest {

    // ------------------------------------------------------------------
    // helpers / test doubles
    // ------------------------------------------------------------------

    /** Records one cache lookup. */
    private static class Request {
        final Object modelObject;
        final Class<?> accessorType; // null => untyped lookup

        Request(Object modelObject, Class<?> accessorType) {
            this.modelObject = modelObject;
            this.accessorType = accessorType;
        }
    }

    /** Default answers for methods invoked on a synthesised accessor. */
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        return 0d;
    }

    private static class SynthesisedAccessorHandler implements InvocationHandler {
        private final Object wrappedModelObject;

        SynthesisedAccessorHandler(Object wrappedModelObject) {
            this.wrappedModelObject = wrappedModelObject;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        return proxy == (args == null ? null : args[0]);
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "synthesisedAccessor<"
                                + System.identityHashCode(wrappedModelObject) + ">";
                    default:
                        break;
                }
            }
            return defaultValue(method.getReturnType());
        }
    }

    /** Minimal {@link IAccessorCache} implementation used by the tests. */
    private static class StubAccessorCache implements IAccessorCache {

        private final List<Request> requests = new ArrayList<Request>();
        private final boolean failOnTypedLookup;

        StubAccessorCache() {
            this(false);
        }

        StubAccessorCache(boolean failOnTypedLookup) {
            this.failOnTypedLookup = failOnTypedLookup;
        }

        @Override
        public IAccessor getAccessor(Object modelObject) {
            requests.add(new Request(modelObject, null));
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            requests.add(new Request(modelObject, accessorType));
            if (failOnTypedLookup) {
                throw new IllegalStateException("cache lookup failed for " + accessorType.getName());
            }
            T synthesised = (T) Proxy.newProxyInstance(
                    StubAccessorCache.class.getClassLoader(),
                    new Class<?>[] {accessorType},
                    new SynthesisedAccessorHandler(modelObject));
            return synthesised;
        }

        List<Request> requests() {
            return Collections.unmodifiableList(requests);
        }
    }

    private static ConceptDefinitionComponent newConcept() {
        return new ConceptDefinitionComponent();
    }

    private static ConceptDefinitionComponent concept(String code, String display) {
        ConceptDefinitionComponent result = newConcept();
        result.setCode(code);
        result.setDisplay(display);
        return result;
    }

    private static ConceptPropertyComponent property(String code) {
        ConceptPropertyComponent result = new ConceptPropertyComponent();
        result.setCode(code);
        return result;
    }

    private static ConceptDefinitionComponent childConcept(String code, String display) {
        ConceptDefinitionComponent result = newConcept();
        result.setCode(code);
        result.setDisplay(display);
        return result;
    }

    private static ConceptDefinitionComponentAccessorR4B accessor(
            IAccessorCache cache, ConceptDefinitionComponent definition) {
        return new ConceptDefinitionComponentAccessorR4B(cache, definition);
    }

    // ------------------------------------------------------------------
    // type hierarchy / construction
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWrapperOfTheWholeAccessorHierarchy() {
        ConceptDefinitionComponent definition = concept("code", "display");
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IConceptDefinitionComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4B);
        assertTrue(accessor instanceof ElementAccessorR4B);
        assertTrue(accessor instanceof BaseAccessorR4B);
        assertTrue(accessor instanceof Accessor);
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void testGetDisplayReturnsValueWhenPresent() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", "Acute bronchitis"));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("Acute bronchitis", display.get());
    }

    @Test
    public void testGetDisplayReturnsEmptyOptionalWhenAbsent() {
        ConceptDefinitionComponent definition = newConcept();
        definition.setCode("some-code"); // only the code is set
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        Optional<String> display = accessor.getDisplay();

        assertFalse(display.isPresent());
        assertEquals(Optional.empty(), display);
    }

    @Test
    public void testGetDisplayReturnsEmptyStringAsPresentValue() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", ""));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("", display.get());
    }

    @Test
    public void testGetDisplayReturnsWhitespaceOnlyValueAsPresent() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", "   \t "));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals("   \t ", display.get());
    }

    @Test
    public void testGetDisplayHandlesSpecialCharactersAndUnicode() {
        String value = "Dörflé ✓ 中文 🚑 \"quoted\" \\ back\nnewline\ttab";
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", value));

        assertEquals(Optional.of(value), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayHandlesVeryLongValue() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            builder.append('x');
        }
        String value = builder.toString();
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", value));

        Optional<String> display = accessor.getDisplay();

        assertTrue(display.isPresent());
        assertEquals(value, display.get());
    }

    @Test
    public void testGetDisplayReflectsValuesAssignedAfterConstruction() {
        ConceptDefinitionComponent definition = newConcept();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        assertFalse(accessor.getDisplay().isPresent());

        definition.setDisplay("late display");
        assertEquals(Optional.of("late display"), accessor.getDisplay());

        definition.setDisplay("updated display");
        assertEquals(Optional.of("updated display"), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayTurnsEmptyAgainWhenValueIsCleared() {
        ConceptDefinitionComponent definition = concept("code", "display");
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);
        assertEquals(Optional.of("display"), accessor.getDisplay());

        definition.setDisplay(null);

        assertFalse(accessor.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testGetDisplayDoesNotConsultCache() {
        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, concept("code", "display"));

        accessor.getDisplay();
        accessor.getDisplay();

        assertTrue(cache.requests().isEmpty());
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void testGetCodeReturnsValueWhenPresent() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("acute-bronchitis", "display"));

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("acute-bronchitis", code.get());
    }

    @Test
    public void testGetCodeReturnsEmptyOptionalWhenAbsent() {
        ConceptDefinitionComponent definition = newConcept();
        definition.setDisplay("only display");
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        Optional<String> code = accessor.getCode();

        assertFalse(code.isPresent());
        assertEquals(Optional.empty(), code);
    }

    @Test
    public void testGetCodeReturnsEmptyStringAsPresentValue() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("", "display"));

        Optional<String> code = accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals("", code.get());
    }

    @Test
    public void testGetCodeHandlesSpecialCharacters() {
        String value = "urn:oid:1.2.276.0.7238025.9099#D-80\\Müller";
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept(value, "display"));

        assertEquals(Optional.of(value), accessor.getCode());
    }

    @Test
    public void testGetCodeReflectsValuesAssignedAfterConstruction() {
        ConceptDefinitionComponent definition = newConcept();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        assertFalse(accessor.getCode().isPresent());

        definition.setCode("late-code");
        assertEquals(Optional.of("late-code"), accessor.getCode());

        definition.setCode(null);
        assertFalse(accessor.getCode().isPresent());
    }

    @Test
    public void testGetCodeDoesNotConsultCache() {
        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, concept("code", "display"));

        accessor.getCode();
        accessor.getCode();

        assertTrue(cache.requests().isEmpty());
    }

    @Test
    public void testCodeAndDisplayAreIndependent() {
        ConceptDefinitionComponent definition = newConcept();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        definition.setCode("only-code");
        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertFalse(accessor.getDisplay().isPresent());

        definition.setDisplay("only-display");
        assertEquals(Optional.of("only-code"), accessor.getCode());
        assertEquals(Optional.of("only-display"), accessor.getDisplay());
    }

    // ------------------------------------------------------------------
    // getProperty()
    // ------------------------------------------------------------------

    @Test
    public void testGetPropertyIsEmptyForConceptWithoutProperties() {
        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, concept("code", "display"));

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertNotNull(properties);
        assertTrue(properties.isEmpty());
        assertTrue(cache.requests().isEmpty());
    }

    @Test
    public void testGetPropertyWrapsEveryPropertyComponentInOrder() {
        ConceptDefinitionComponent definition = newConcept();
        ConceptPropertyComponent first = property("first");
        ConceptPropertyComponent second = property("second");
        definition.addProperty(first);
        definition.addProperty(second);

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(2, properties.size());
        assertNotNull(properties.get(0));
        assertNotNull(properties.get(1));
        assertEquals(2, cache.requests().size());
        assertSame(first, cache.requests().get(0).modelObject);
        assertSame(second, cache.requests().get(1).modelObject);
        assertEquals(IConceptPropertyComponentAccessor.class, cache.requests().get(0).accessorType);
        assertEquals(IConceptPropertyComponentAccessor.class, cache.requests().get(1).accessorType);
    }

    @Test
    public void testGetPropertyKeepsDuplicateCodes() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addProperty(property("same"));
        definition.addProperty(property("same"));
        definition.addProperty(property("same"));

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        assertEquals(3, accessor.getProperty().size());
        assertEquals(3, cache.requests().size());
    }

    @Test
    public void testGetPropertyIsRecomputedOnEveryCall() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addProperty(property("one"));

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        ImmutableList<IConceptPropertyComponentAccessor> firstCall = accessor.getProperty();
        ImmutableList<IConceptPropertyComponentAccessor> secondCall = accessor.getProperty();

        assertEquals(1, firstCall.size());
        assertEquals(1, secondCall.size());
        assertNotSame(firstCall, secondCall);
        assertEquals(firstCall, secondCall);
        assertEquals(2, cache.requests().size());
    }

    @Test
    public void testGetPropertyPicksUpPropertiesAddedAfterConstruction() {
        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, newConcept());

        assertTrue(accessor.getProperty().isEmpty());

        ConceptDefinitionComponent definition = newConcept();
        // rebuild against the same (already wrapped) concept
        definition.addProperty(property("added-later"));
        ConceptDefinitionComponentAccessorR4B lateAccessor = accessor(cache, definition);

        assertEquals(1, lateAccessor.getProperty().size());
        assertEquals(1, cache.requests().size());
    }

    @Test
    public void testGetPropertyHandlesManyComponents() {
        ConceptDefinitionComponent definition = newConcept();
        for (int i = 0; i < 500; i++) {
            definition.addProperty(property("property-" + i));
        }

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        assertEquals(500, properties.size());
        assertEquals(500, cache.requests().size());
        for (int i = 0; i < 500; i++) {
            assertNotNull(properties.get(i));
        }
    }

    @Test
    public void testGetPropertyResultIsImmutable() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addProperty(property("one"));
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        ImmutableList<IConceptPropertyComponentAccessor> properties = accessor.getProperty();

        try {
            properties.add(null);
            fail("Expected UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, properties.size());
        assertEquals(1, accessor.getProperty().size());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetPropertyPropagatesCacheFailures() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addProperty(property("one"));

        StubAccessorCache failingCache = new StubAccessorCache(true);
        ConceptDefinitionComponentAccessorR4B accessor = accessor(failingCache, definition);

        try {
            accessor.getProperty();
            fail("Expected the cache failure to propagate");
        } catch (IllegalStateException expected) {
            assertEquals(1, failingCache.requests().size());
            throw expected;
        }
    }

    // ------------------------------------------------------------------
    // getChildConcept()
    // ------------------------------------------------------------------

    @Test
    public void testGetChildConceptIsEmptyForConceptWithoutChildren() {
        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, concept("code", "display"));

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertNotNull(children);
        assertTrue(children.isEmpty());
        assertTrue(cache.requests().isEmpty());
    }

    @Test
    public void testGetChildConceptWrapsEveryChildInOrder() {
        ConceptDefinitionComponent definition = newConcept();
        ConceptDefinitionComponent first = childConcept("child-1", "Child 1");
        ConceptDefinitionComponent second = childConcept("child-2", "Child 2");
        definition.addConcept(first);
        definition.addConcept(second);

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        assertEquals(2, children.size());
        assertNotNull(children.get(0));
        assertNotNull(children.get(1));
        assertEquals(2, cache.requests().size());
        assertSame(first, cache.requests().get(0).modelObject);
        assertSame(second, cache.requests().get(1).modelObject);
        assertEquals(IConceptDefinitionComponentAccessor.class, cache.requests().get(0).accessorType);
        assertEquals(IConceptDefinitionComponentAccessor.class, cache.requests().get(1).accessorType);
    }

    @Test
    public void testGetChildConceptKeepsDuplicateCodes() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addConcept(childConcept("dup", "a"));
        definition.addConcept(childConcept("dup", "b"));

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        assertEquals(2, accessor.getChildConcept().size());
        assertEquals(2, cache.requests().size());
    }

    @Test
    public void testGetPropertyAndGetChildConceptAreIndependent() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addProperty(property("prop-1"));
        definition.addProperty(property("prop-2"));
        definition.addConcept(childConcept("child-1", "Child 1"));

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B accessor = accessor(cache, definition);

        assertEquals(2, accessor.getProperty().size());
        assertEquals(1, accessor.getChildConcept().size());
        assertEquals(3, cache.requests().size());

        // second round: cache is queried again
        assertEquals(2, accessor.getProperty().size());
        assertEquals(1, accessor.getChildConcept().size());
        assertEquals(6, cache.requests().size());
    }

    @Test
    public void testGetChildConceptSupportsDeeplyNestedStructures() {
        ConceptDefinitionComponent root = newConcept();
        ConceptDefinitionComponent level1 = childConcept("level-1", "Level 1");
        ConceptDefinitionComponent level2 = childConcept("level-2", "Level 2");
        level1.addConcept(level2);
        root.addConcept(level1);

        StubAccessorCache cache = new StubAccessorCache();
        ConceptDefinitionComponentAccessorR4B rootAccessor = accessor(cache, root);

        ImmutableList<IConceptDefinitionComponentAccessor> children = rootAccessor.getChildConcept();
        assertEquals(1, children.size());

        ConceptDefinitionComponentAccessorR4B childAccessor = (ConceptDefinitionComponentAccessorR4B) children.get(0);
        assertEquals(Optional.of("level-1"), childAccessor.getCode());
        assertEquals(1, childAccessor.getChildConcept().size());
        assertEquals(Optional.of("level-2"),
                ((ConceptDefinitionComponentAccessorR4B) childAccessor.getChildConcept().get(0)).getCode());
    }

    @Test
    public void testGetChildConceptResultIsImmutable() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addConcept(childConcept("child", "Child"));
        ConceptDefinitionComponentAccessorR4B accessor = accessor(new StubAccessorCache(), definition);

        ImmutableList<IConceptDefinitionComponentAccessor> children = accessor.getChildConcept();

        try {
            children.add(null);
            fail("Expected UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        assertEquals(1, children.size());
    }

    @Test(expected = IllegalStateException.class)
    public void testGetChildConceptPropagatesCacheFailures() {
        ConceptDefinitionComponent definition = newConcept();
        definition.addConcept(childConcept("child", "Child"));

        StubAccessorCache failingCache = new StubAccessorCache(true);
        ConceptDefinitionComponentAccessorR4B accessor = accessor(failingCache, definition);

        try {
            accessor.getChildConcept();
            fail("Expected the cache failure to propagate");
        } catch (IllegalStateException expected) {
            assertEquals(1, failingCache.requests().size());
            throw expected;
        }
    }

    // ------------------------------------------------------------------
    // independence of wrappers
    // ------------------------------------------------------------------

    @Test
    public void testTwoAccessorsWrappingDifferentConceptsAreIndependent() {
        ConceptDefinitionComponent firstConcept = concept("first", "First");
        ConceptDefinitionComponent secondConcept = concept("second", "Second");

        ConceptDefinitionComponentAccessorR4B firstAccessor = accessor(new StubAccessorCache(), firstConcept);
        ConceptDefinitionComponentAccessorR4B secondAccessor = accessor(new StubAccessorCache(), secondConcept);

        assertEquals(Optional.of("first"), firstAccessor.getCode());
        assertEquals(Optional.of("second"), secondAccessor.getCode());

        firstConcept.setCode("changed");
        assertEquals(Optional.of("changed"), firstAccessor.getCode());
        assertEquals(Optional.of("second"), secondAccessor.getCode());
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexiveAndHashCodeIsStable() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", "display"));

        assertEquals(accessor, accessor);
        int hashCode = accessor.hashCode();
        assertEquals(hashCode, accessor.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndForeignTypes() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", "display"));

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());
        assertNotEquals(accessor, "code");
    }

    @Test
    public void testSameInstanceIsOnlyStoredOnceInASet() {
        ConceptDefinitionComponentAccessorR4B accessor =
                accessor(new StubAccessorCache(), concept("code", "display"));

        Set<ConceptDefinitionComponentAccessorR4B> instances = new HashSet<ConceptDefinitionComponentAccessorR4B>();
        assertTrue(instances.add(accessor));
        assertFalse(instances.add(accessor));
        assertEquals(1, instances.size());
        assertTrue(instances.contains(accessor));
    }
}
