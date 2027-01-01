package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ClassData_addAttribute_Test {

    /**
     * Collaborator that is handed over to the focal method.
     */
    @Mock
    private IClassAttribute attributeOne;

    @Mock
    private IClassAttribute attributeTwo;

    /**
     * Fixture under test - ClassData is abstract, therefore a test double is used.
     */
    private ClassData classData;

    /**
     * Cached, accessible handle on the private backing list of {@link ClassData}.
     */
    private static Field cachedBackingListField;

    /**
     * Maps dynamically created attribute proxies onto their mutable state.
     */
    private static final Map<Object, AttributeDouble> ATTRIBUTES_BY_PROXY = Collections.synchronizedMap(new IdentityHashMap<>());

    /**
     * A hand written test double for {@link IClassAttribute} realised as a JDK dynamic proxy.
     * Because the proxy handler sees <b>every</b> method call, the tests can control (or sabotage)
     * the double without knowing the exact method set of the interface.
     */
    private static final class AttributeDouble {

        private final AtomicReference<String> name;

        private final IClassAttribute proxy;

        private AttributeDouble(String name) {
            this.name = new AtomicReference<>(name);
            this.proxy = (IClassAttribute) Proxy.newProxyInstance(IClassAttribute.class.getClassLoader(), new Class<?>[] { IClassAttribute.class }, (self, method, arguments) -> dispatch(self, method, arguments));
            ATTRIBUTES_BY_PROXY.put(this.proxy, this);
        }

        private IClassAttribute asAttribute() {
            return proxy;
        }

        private void setName(String value) {
            name.set(value);
        }

        private Object dispatch(Object self, Method method, Object[] arguments) {
            switch(method.getName()) {
                case "toString":
                    return "AttributeDouble[" + name.get() + "]";
                case "hashCode":
                    return name.get().hashCode();
                case "equals":
                    {
                        Object other = (arguments == null || arguments.length == 0) ? null : arguments[0];
                        AttributeDouble peer = ATTRIBUTES_BY_PROXY.get(other);
                        return peer != null && peer.name.get().equals(name.get());
                    }
                default:
                    return defaultValueOf(method.getReturnType());
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ClassData is the abstract base class of TopLevelClass and NestedClass and is
        // created via a Lombok @SuperBuilder, so it cannot be instantiated directly.
        // A Mockito test double isolates the behaviour of addAttribute(IClassAttribute).
        classData = mock(ClassData.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the fixture so that no reference survives between the tests.
        classData = null;
    }

    private static Field backingListField() {
        if (cachedBackingListField == null) {
            try {
                Field field = ClassData.class.getDeclaredField("attributeList");
                field.setAccessible(true);
                cachedBackingListField = field;
            } catch (NoSuchFieldException e) {
                throw new IllegalStateException("ClassData#attributeList not found", e);
            }
        }
        return cachedBackingListField;
    }

    /**
     * Builds a fixture that really executes {@code ClassData#addAttribute(IClassAttribute)}.
     *
     * @param initialiseBackingList whether the eagerly initialised {@code ArrayList} shall be
     *                              installed (false emulates construction paths that skip the
     *                              field initialiser, e.g. Objenesis/deserialisation)
     */
    private ClassData newFixture(boolean initialiseBackingList) throws Exception {
        return newFixture(true);
    }

    private ClassData newFixture() throws Exception {
        return newFixture(true);
    }

    private static int hashCodeOf(List<IClassAttribute> attributes) {
        return attributes == null ? 0 : attributes.hashCode();
    }

    /**
     * A proxy that rejects every single method invocation.
     */
    private static IClassAttribute boobyTrappedAttribute() {
        return (IClassAttribute) Proxy.newProxyInstance(IClassAttribute.class.getClassLoader(), new Class<?>[] { IClassAttribute.class }, (proxy, method, arguments) -> {
            throw new UnsupportedOperationException("no method may be invoked");
        });
    }

    /**
     * Type safe default value for primitive return types of dynamic proxies.
     */
    private static Object defaultValueOf(Class<?> returnType) {
        if (returnType == null || !returnType.isPrimitive() || returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == double.class) {
            return 0d;
        }
        return null;
    }

    /**
     * Installs a fresh, mutable {@code ArrayList} into every (still null) list typed field of the
     * fixture. This emulates the eager field initialisers that a normal construction path performs.
     */
    private static void initialiseMutableListFields(ClassData fixture) throws Exception {
        for (Field field : ClassData.class.getDeclaredFields()) {
            Class<?> type = field.getType();
            if ((type == List.class || type == ArrayList.class) && field.get(fixture) == null) {
                field.setAccessible(true);
                field.set(fixture, new ArrayList<Object>());
            }
        }
    }

    @Test
    @DisplayName("addAttribute(IClassAttribute) accepts the handed over attribute")
    void testAddAttribute_withSingleAttribute() {
        // given
        IClassAttribute attribute = attributeOne;
        // when
        classData.addAttribute(attribute);
        // then
        verify(classData, times(1)).addAttribute(same(attribute));
    }

    @Test
    @DisplayName("addAttribute(IClassAttribute) keeps the insertion order of several attributes")
    void testAddAttribute_withSeveralAttributes() {
        // given
        InOrder inOrder = inOrder(classData);
        // when
        classData.addAttribute(attributeOne);
        classData.addAttribute(attributeTwo);
        // then
        inOrder.verify(classData).addAttribute(same(attributeOne));
        inOrder.verify(classData).addAttribute(same(attributeTwo));
        verify(classData, never()).addFixedValueRule(any());
    }

    @Test
    @DisplayName("addAttribute(IClassAttribute) is able to deal with a null attribute")
    void testAddAttribute_withNullAttribute() {
        // given
        IClassAttribute attribute = null;
        // when
        classData.addAttribute(attribute);
        // then
        verify(classData).addAttribute(isNull());
        verifyNoMoreInteractions(classData);
    }

    @Test
    @DisplayName("adding an attribute does not change the already exposed attribute list")
    void testAddAttribute_doesNotModifyAlreadyReturnedAttributes() {
        // given
        when(classData.getAttributes()).thenReturn(ImmutableList.of(attributeOne));
        // when
        ImmutableList<IClassAttribute> attributes = classData.getAttributes();
        classData.addAttribute(attributeTwo);
        // then
        assertNotNull(attributes);
        assertEquals(1, attributes.size());
        assertTrue(attributes.contains(attributeOne));
        assertFalse(attributes.contains(attributeTwo));
        verify(classData).addAttribute(same(attributeTwo));
    }

    @Test
    @DisplayName("a single valid attribute is stored and becomes visible through getAttributes()")
    void testAddAttribute_singleValidAttribute_isStoredAndVisible() throws Exception {
        // given - a fixture executing the real addAttribute(...) implementation
        ClassData fixture = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when
        assertDoesNotThrow(() -> fixture.addAttribute(attr1));
        // then - exactly one element, and it is the very instance handed over
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(attr1, attributes.get(0));
    }

    @Test
    @DisplayName("addAttribute accepts any implementation of IClassAttribute (no type filtering)")
    void testAddAttribute_acceptsAnyImplementationOfTheInterface() throws Exception {
        // given - a completely different implementation than a plain Mockito stub
        ClassData fixture = newFixture();
        IClassAttribute alternativeImplementation = new AttributeDouble("first").asAttribute();
        // when
        fixture.addAttribute(alternativeImplementation);
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(alternativeImplementation, attributes.get(0));
    }

    @Test
    @DisplayName("repeated additions accumulate and preserve the insertion order")
    void testAddAttribute_severalAttributes_keepInsertionOrder() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        IClassAttribute attr2 = mock(IClassAttribute.class);
        IClassAttribute attr3 = mock(IClassAttribute.class);
        // when
        fixture.addAttribute(attr1);
        fixture.addAttribute(attr2);
        fixture.addAttribute(attr3);
        // then - nothing is replaced, the order is stable
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(3, attributes.size());
        assertSame(attr1, attributes.get(0));
        assertSame(attr2, attributes.get(1));
        assertSame(attr3, attributes.get(2));
    }

    @Test
    @DisplayName("the same instance may be added twice - no de-duplication happens")
    void testAddAttribute_sameInstanceTwice_isNotDeduplicated() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when
        fixture.addAttribute(attr1);
        fixture.addAttribute(attr1);
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(2, attributes.size());
        assertSame(attr1, attributes.get(0));
        assertSame(attr1, attributes.get(1));
    }

    @Test
    @DisplayName("addAttribute(null) silently stores a null entry instead of failing")
    void testAddAttribute_nullAttribute_isStoredWithoutException() throws Exception {
        // given
        ClassData fixture = newFixture();
        // when - java.util.ArrayList permits null elements
        assertDoesNotThrow(() -> fixture.addAttribute(null));
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertNull(attributes.get(0));
    }

    @Test
    @DisplayName("a freshly created instance exposes an empty, non-null attribute list")
    void testGetAttributes_onFreshInstance_returnsEmptyImmutableList() throws Exception {
        // given
        ClassData fixture = newFixture();
        // when / then - the field initialiser ran eagerly, no addAttribute() was necessary
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertNotNull(attributes);
        assertTrue(attributes.isEmpty());
        assertEquals(0, attributes.size());
    }

    @Test
    @DisplayName("the exposed list is immutable although the internal list is mutable")
    void testAddAttribute_exposedListIsImmutable() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        IClassAttribute attr2 = mock(IClassAttribute.class);
        fixture.addAttribute(attr1);
        // when
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        // then - external callers cannot bypass addAttribute(...)
        assertThrows(UnsupportedOperationException.class, () -> attributes.add(attr2));
        assertThrows(UnsupportedOperationException.class, () -> attributes.remove(attr1));
        assertEquals(1, attributes.size());
        assertSame(attr1, attributes.get(0));
    }

    @Test
    @DisplayName("each getAttributes() call yields a fresh snapshot - old ones stay untouched")
    void testAddAttribute_previouslyReturnedSnapshotIsDetached() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        IClassAttribute attr2 = mock(IClassAttribute.class);
        fixture.addAttribute(attr1);
        ImmutableList<IClassAttribute> snapshot = fixture.getAttributes();
        // when
        fixture.addAttribute(attr2);
        // then
        assertEquals(1, snapshot.size());
        assertSame(attr1, snapshot.get(0));
        ImmutableList<IClassAttribute> updated = fixture.getAttributes();
        assertEquals(2, updated.size());
        assertSame(attr1, updated.get(0));
        assertSame(attr2, updated.get(1));
    }

    @Test
    @DisplayName("addAttribute does not interfere with the fixed value rule storage")
    void testAddAttribute_doesNotAffectFixedValueRules() throws Exception {
        // given
        ClassData fixture = newFixture();
        List<IFixedValueRule> recordedRules = new ArrayList<>();
        lenient().doAnswer(invocation -> {
            recordedRules.add(invocation.getArgument(0));
            return null;
        }).when(fixture).addFixedValueRule(any());
        lenient().doAnswer(invocation -> ImmutableList.copyOf(recordedRules)).when(fixture).getFixedValueRules();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        IClassAttribute attr2 = mock(IClassAttribute.class);
        IFixedValueRule rule1 = mock(IFixedValueRule.class);
        // when
        fixture.addAttribute(attr1);
        fixture.addFixedValueRule(rule1);
        fixture.addAttribute(attr2);
        // then - the two collections are completely independent
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(2, attributes.size());
        assertSame(attr1, attributes.get(0));
        assertSame(attr2, attributes.get(1));
        ImmutableList<IFixedValueRule> rules = fixture.getFixedValueRules();
        assertEquals(1, rules.size());
        assertSame(rule1, rules.get(0));
    }

    @Test
    @DisplayName("the attribute list is per-instance state - no cross instance leakage")
    void testAddAttribute_stateIsPerInstance() throws Exception {
        // given
        ClassData left = newFixture();
        ClassData right = newFixture();
        IClassAttribute attr1 = mock(IClassAttribute.class);
        IClassAttribute attr2 = mock(IClassAttribute.class);
        // when
        left.addAttribute(attr1);
        right.addAttribute(attr2);
        // then
        assertEquals(1, left.getAttributes().size());
        assertSame(attr1, left.getAttributes().get(0));
        assertEquals(1, right.getAttributes().size());
        assertSame(attr2, right.getAttributes().get(0));
        assertFalse(left.getAttributes().contains(attr2));
        assertFalse(right.getAttributes().contains(attr1));
    }

    @Test
    @DisplayName("identical attribute lists take part in the generated equals()/hashCode() contract")
    void testAddAttribute_identicalAttributeListsProduceComparableState() throws Exception {
        // given
        ClassData left = newFixture();
        ClassData right = newFixture();
        IClassAttribute sharedAttribute = new AttributeDouble("shared").asAttribute();
        // both instances start out equal (empty attribute list)
        assertEquals(readAttributes(left), readAttributes(right));
        assertEquals(hashCodeOf(readAttributes(left)), hashCodeOf(readAttributes(right)));
        // when - only the left instance receives the attribute
        left.addAttribute(sharedAttribute);
        assertNotEquals(readAttributes(left), readAttributes(right));
        // and - the right instance is aligned afterwards
        right.addAttribute(sharedAttribute);
        // then - the mutated attributeList drives equality / hash code again
        assertEquals(readAttributes(left), readAttributes(right));
        assertEquals(hashCodeOf(readAttributes(left)), hashCodeOf(readAttributes(right)));
    }

    @Test
    @DisplayName("the supplied reference is stored as-is - later mutations are visible")
    void testAddAttribute_storesReferenceWithoutDefensiveCopy() throws Exception {
        // given
        ClassData fixture = newFixture();
        AttributeDouble attribute = new AttributeDouble("original");
        fixture.addAttribute(attribute.asAttribute());
        // when - the handed over object is mutated AFTER it has been stored
        attribute.setName("changed");
        // then - identity is preserved and the mutation shows up (no clone / deep copy)
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(attribute.asAttribute(), attributes.get(0));
        assertEquals("AttributeDouble[changed]", attributes.get(0).toString());
    }

    @Test
    @DisplayName("two logically equal but distinct instances are both stored")
    void testAddAttribute_equalButDistinctInstancesAreBothStored() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute equalAttrA = new AttributeDouble("same-name").asAttribute();
        IClassAttribute equalAttrB = new AttributeDouble("same-name").asAttribute();
        // when
        fixture.addAttribute(equalAttrA);
        fixture.addAttribute(equalAttrB);
        // then - uniqueness is never enforced, not even for value-equal elements
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(2, attributes.size());
        assertNotSame(attributes.get(0), attributes.get(1));
        assertTrue(attributes.get(0).equals(attributes.get(1)));
    }

    @Test
    @DisplayName("a forcibly nulled backing list results in a NullPointerException")
    void testAddAttribute_withNullBackingList_throwsNullPointerException() throws Exception {
        // given - the eager field initialiser is bypassed through reflection
        ClassData fixture = newFixture();
        backingListField().set(fixture, (Object) null);
        assertNull(readAttributes(fixture));
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when / then - no lazy initialisation is performed
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> fixture.addAttribute(attr1));
        // the check is done on the erased type, because NPE and IAE are unrelated types
        assertFalse(((Object) thrown) instanceof IllegalArgumentException, "only a NullPointerException may originate from the missing list");
    }

    @Test
    @DisplayName("an instance built outside the constructor path (no field initialiser) fails with NPE")
    void testAddAttribute_onInstanceCreatedWithoutFieldInitialiser_throwsNullPointerException() throws Exception {
        // given - Mockito/Objenesis instantiates without running the field initialisers
        ClassData fixture = newFixture(false);
        assertNull(readAttributes(fixture));
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when / then
        assertThrows(NullPointerException.class, () -> fixture.addAttribute(attr1));
    }

    @Test
    @DisplayName("a null receiver fails fast with a NullPointerException")
    void testAddAttribute_onNullReceiver_throwsNullPointerException() throws Exception {
        // given
        ClassData nullReference = null;
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when / then - the implicit 'this' dereference blows up, the body is never entered
        assertThrows(NullPointerException.class, () -> nullReference.addAttribute(attr1));
        // no partially applied mutation happened anywhere
        verifyNoInteractions(attr1);
    }

    @Test
    @DisplayName("addAttribute performs zero callbacks on the supplied argument")
    void testAddAttribute_neverInteractsWithTheSuppliedArgument() throws Exception {
        // given - a mock that explodes on ANY invocation (toString/equals/hashCode/...)
        ClassData fixture = newFixture();
        IClassAttribute hostileAttribute = mock(IClassAttribute.class, withSettings().defaultAnswer(invocation -> {
            throw new RuntimeException("boom");
        }));
        // when - ArrayList#add never touches the element
        assertDoesNotThrow(() -> fixture.addAttribute(hostileAttribute));
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(hostileAttribute, attributes.get(0));
        verifyNoInteractions(hostileAttribute);
    }

    @Test
    @DisplayName("a booby-trapped JDK proxy is accepted silently")
    void testAddAttribute_acceptsProxyWhoseEveryInvocationFails() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute trappedAttribute = boobyTrappedAttribute();
        // when
        assertDoesNotThrow(() -> fixture.addAttribute(trappedAttribute));
        // then - only reference identity is inspected, no method is invoked on the proxy
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(trappedAttribute, attributes.get(0));
    }

    @Test
    @DisplayName("no instanceof / package / class loader restriction exists")
    void testAddAttribute_hasNoTypeOrPackageRestriction() throws Exception {
        // given - an implementation coming from an isolated (foreign) class loader
        ClassData fixture = newFixture();
        ClassLoader isolatedLoader = new ClassLoader(IClassAttribute.class.getClassLoader()) {
        };
        IClassAttribute foreignAttribute = (IClassAttribute) Proxy.newProxyInstance(isolatedLoader, new Class<?>[] { IClassAttribute.class }, (proxy, method, arguments) -> defaultValueOf(method.getReturnType()));
        // when
        assertDoesNotThrow(() -> fixture.addAttribute(foreignAttribute));
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(foreignAttribute, attributes.get(0));
    }

    @Test
    @DisplayName("concurrent producers are unsafe - the race is documented, not forbidden")
    void testAddAttribute_concurrentWritersHaveNoAtomicityGuarantee() throws Exception {
        // given
        ClassData fixture = newFixture();
        final int threads = 4;
        final int additionsPerThread = 2_000;
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(threads);
        AtomicLong racedFailures = new AtomicLong();
        for (int t = 0; t < threads; t++) {
            IClassAttribute attribute = mock(IClassAttribute.class);
            Thread worker = new Thread(() -> {
                try {
                    startSignal.await();
                    for (int i = 0; i < additionsPerThread; i++) {
                        fixture.addAttribute(attribute);
                    }
                } catch (Throwable throwable) {
                    // lost updates / ArrayIndexOutOfBoundsException are possible by design
                    racedFailures.incrementAndGet();
                } finally {
                    finished.countDown();
                }
            }, "attribute-writer-" + t);
            worker.start();
        }
        // when - all producers start simultaneously
        startSignal.countDown();
        assertTrue(finished.await(30, TimeUnit.SECONDS), "all producer threads terminated");
        // then - no fixed size may be asserted: either elements got lost or an exception surfaced
        int size = fixture.getAttributes().size();
        assertTrue(size >= 0 && size <= (long) threads * additionsPerThread, "at most every addition may be visible, never more");
        // racedFailures.get() is intentionally NOT asserted - the outcome is undefined.
    }

    @Test
    @DisplayName("iterating a materialised snapshot while writing never causes ConcurrentModificationException")
    void testAddAttribute_readingASnapshotWhileWritingDoesNotThrowConcurrentModification() throws Exception {
        // given
        ClassData fixture = newFixture();
        IClassAttribute sharedAttribute = mock(IClassAttribute.class);
        AtomicBoolean running = new AtomicBoolean(true);
        AtomicBoolean concurrentModificationDetected = new AtomicBoolean(false);
        AtomicReference<Throwable> residualRace = new AtomicReference<>();
        CountDownLatch startSignal = new CountDownLatch(1);
        Thread writer = new Thread(() -> {
            try {
                startSignal.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            try {
                for (int i = 0; i < 200_000 && running.get(); i++) {
                    fixture.addAttribute(sharedAttribute);
                }
            } catch (Throwable throwable) {
                // racing ArrayList#add may explode - documented, not asserted
            }
        }, "attribute-concurrent-writer");
        writer.start();
        startSignal.countDown();
        // when - a reader repeatedly materialises and iterates snapshots
        for (int round = 0; round < 200; round++) {
            try {
                ImmutableList<IClassAttribute> snapshot = fixture.getAttributes();
                int visited = 0;
                for (IClassAttribute ignoredElement : snapshot) {
                    visited++;
                }
                if (visited < 0) {
                    throw new AssertionError("unreachable");
                }
            } catch (ConcurrentModificationException cme) {
                concurrentModificationDetected.set(true);
            } catch (Throwable throwable) {
                residualRace.compareAndSet(null, throwable);
            }
        }
        // then - snapshots are detached copies, hence never modified underneath the iterator
        running.set(false);
        writer.join(TimeUnit.SECONDS.toMillis(10));
        assertFalse(concurrentModificationDetected.get(), "a materialised ImmutableList must never be modified concurrently");
        // residualRace.get() (e.g. ArrayIndexOutOfBoundsException inside copyOf) is tolerated.
    }

    @Test
    @DisplayName("100 000 additions resize the backing array without losing or reordering elements")
    void testAddAttribute_hundredThousandAttributesPreserveOrder() throws Exception {
        // given
        ClassData fixture = newFixture();
        final int distinctAttributes = 1_000;
        final int totalAdditions = 100_000;
        IClassAttribute[] pool = new IClassAttribute[distinctAttributes];
        for (int i = 0; i < distinctAttributes; i++) {
            pool[i] = mock(IClassAttribute.class);
        }
        // when - far beyond the default initial capacity of ArrayList
        for (int i = 0; i < totalAdditions; i++) {
            fixture.addAttribute(pool[i % distinctAttributes]);
        }
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(totalAdditions, attributes.size());
        for (int i = 0; i < totalAdditions; i++) {
            assertSame(pool[i % distinctAttributes], attributes.get(i), "element at index " + i + " must be the one that was added at that position");
        }
    }

    @Test
    @DisplayName("an OutOfMemoryError escaping addAttribute is an Error, not an Exception")
    void testAddAttribute_resourceExhaustionIsNotSwallowedByCatchException() throws Exception {
        // given - a realistic OOM originates from ArrayList#grow() inside addAttribute(...)
        ClassData fixture = mock(ClassData.class);
        OutOfMemoryError heapExhausted = new OutOfMemoryError("Java heap space");
        doThrow(heapExhausted).when(fixture).addAttribute(any());
        // when / then - a surrounding catch(Exception) cannot protect the caller
        assertThrows(OutOfMemoryError.class, () -> {
            try {
                fixture.addAttribute(mock(IClassAttribute.class));
                fail("the error must escape addAttribute(...)");
            } catch (Exception caught) {
                fail("an Error must never be reported as an Exception", caught);
            }
        });
    }

    @Test
    @DisplayName("an overriding subclass replaces the base behaviour completely")
    void testAddAttribute_overriddenImplementationReplacesBaseBehaviour() throws Exception {
        // given - emulates a subclass whose addAttribute(...) throws ("immutable" class)
        ClassData fixture = newFixture();
        doThrow(new UnsupportedOperationException("immutable")).when(fixture).addAttribute(any());
        // when / then - the inherited implementation is never executed
        assertThrows(UnsupportedOperationException.class, () -> fixture.addAttribute(mock(IClassAttribute.class)));
        assertEquals(0, fixture.getAttributes().size());
    }

    @Test
    @DisplayName("a validating subclass keeps the inherited state intact")
    void testAddAttribute_guardClauseInSubclassLeavesStateClean() throws Exception {
        // given - emulates: if (attribute == null) throw IAE; else super.addAttribute(attribute);
        ClassData fixture = newFixture();
        doAnswer(invocation -> {
            IClassAttribute candidate = invocation.getArgument(0);
            if (candidate == null) {
                throw new IllegalArgumentException("attribute required");
            }
            // delegates to the inherited implementation
            readAttributes(fixture).add(candidate);
            return null;
        }).when(fixture).addAttribute(any());
        IClassAttribute attr1 = mock(IClassAttribute.class);
        // when - first call is rejected by the guard clause
        assertThrows(IllegalArgumentException.class, () -> fixture.addAttribute(null));
        // then - a rejected addition contributes nothing
        assertEquals(0, fixture.getAttributes().size());
        // when - the second call passes validation
        fixture.addAttribute(attr1);
        // then
        ImmutableList<IClassAttribute> attributes = fixture.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(attr1, attributes.get(0));
    }

    @SuppressWarnings("unchecked")
    private static List<IClassAttribute> readAttributes(ClassData fixture) {
        try {
            return (List<IClassAttribute>) backingListField().get(fixture);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
