import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.hl7.fhir.r5.model.CodeSystem;
// import org.hl7.fhir.r5.model.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR5_getConcept_Test {

    /**
     * Mocked accessor cache (accessor factory) - the only collaborator of the focal method.
     */
    @Mock
//     private IAccessorCache cache;

    /**
     * Mocked FHIR R5 resource that is wrapped by the class under test.
     */
    @Mock
    private CodeSystem codeSystem;

    /**
     * The object under test.
     */
//     private CodeSystemAccessorR5 accessor;

    /**
     * Iterator that structurally modifies / breaks the traversal of the backing list.
     */
//     private final class FaultyIterator implements Iterator<ConceptDefinitionComponent> {

        /**
         * Iterator over the real storage.
         */
//         private final Iterator<ConceptDefinitionComponent> delegate = FaultyConceptList.this.backing.iterator();

        /**
         * Number of {@code next()} invocations so far.
         */
        private int calls = 0;

        @Override
        public boolean hasNext() {
            return this.delegate.hasNext();
        }

//         @Override
//         public ConceptDefinitionComponent next() {
//             this.calls++;
//             if ((FaultyConceptList.this.fault == Fault.CONCURRENT_MODIFICATION) && (this.calls == 1)) {
//                 // Structural modification while the list is being traversed: the delegate
//                 // iterator detects the changed modCount and raises a ConcurrentModificationException.
//                 FaultyConceptList.this.backing.remove(FaultyConceptList.this.backing.size() - 1);
//             }
//             if ((FaultyConceptList.this.fault == Fault.NO_SUCH_ELEMENT) && (this.calls == 2)) {
//                 throw new NoSuchElementException("faulty concept list iterator");
//             }
//             return this.delegate.next();
//         }
    }

    /**
     * A {@link List} test double whose iterator misbehaves on purpose. It simulates a corrupted
     * concept collection which terminates abnormally while the stream of
     * {@link CodeSystemAccessorR5#getConcept()} reads it.
     */
//     private static final class FaultyConceptList extends AbstractList<ConceptDefinitionComponent> {

        /**
         * The kind of failure the iterator should raise.
         */
        enum Fault {

            /**
             * Removes an element from the backing list during traversal.
             */
            CONCURRENT_MODIFICATION,
            /**
             * Raises a {@link NoSuchElementException} on the second {@code next()} call.
             */
            NO_SUCH_ELEMENT
        }

        /**
         * The real storage of the concept components.
         */
//         private final List<ConceptDefinitionComponent> backing;

        /**
         * The failure mode of the iterator.
         */
        private final Fault fault;

//         FaultyConceptList(final List<ConceptDefinitionComponent> backing, final Fault fault) {
            this.backing = new ArrayList<>(backing);
            this.fault = fault;
        }

//         @Override
//         public ConceptDefinitionComponent get(final int index) {
//             return this.backing.get(index);
//         }

        @Override
        public int size() {
            return this.backing.size();
        }

//         @Override
//         public Iterator<ConceptDefinitionComponent> iterator() {
//             return new FaultyIterator();
//         }

        /**
         * Iterator that structurally modifies / breaks the traversal of the backing list.
         */
//         private final class FaultyIterator implements Iterator<ConceptDefinitionComponent> {

            /**
             * Iterator over the real storage.
             */
//             private final Iterator<ConceptDefinitionComponent> delegate = FaultyConceptList.this.backing.iterator();

            /**
             * Number of {@code next()} invocations so far.
             */
            private int calls = 0;

            @Override
            public boolean hasNext() {
                return this.delegate.hasNext();
            }

//             @Override
//             public ConceptDefinitionComponent next() {
//                 this.calls++;
//                 if ((FaultyConceptList.this.fault == Fault.CONCURRENT_MODIFICATION) && (this.calls == 1)) {
//                     // Structural modification while the list is being traversed: the delegate
//                     // iterator detects the changed modCount and raises a ConcurrentModificationException.
//                     FaultyConceptList.this.backing.remove(FaultyConceptList.this.backing.size() - 1);
//                 }
//                 if ((FaultyConceptList.this.fault == Fault.NO_SUCH_ELEMENT) && (this.calls == 2)) {
//                     throw new NoSuchElementException("faulty concept list iterator");
//                 }
//                 return this.delegate.next();
//             }
        }
    }

    /**
     * Iterator that structurally modifies / breaks the traversal of the backing list.
     */
//     private final class FaultyIterator implements Iterator<ConceptDefinitionComponent> {

        /**
         * Iterator over the real storage.
         */
        private final Iterator<ConceptDefinitionComponent> delegate = FaultyConceptList.this.backing.iterator();

        /**
         * Number of {@code next()} invocations so far.
         */
        private int calls = 0;

        @Override
        public boolean hasNext() {
            return this.delegate.hasNext();
        }

        @Override
        public ConceptDefinitionComponent next() {
            this.calls++;
            if ((FaultyConceptList.this.fault == Fault.CONCURRENT_MODIFICATION) && (this.calls == 1)) {
                // Structural modification while the list is being traversed: the delegate
                // iterator detects the changed modCount and raises a ConcurrentModificationException.
                FaultyConceptList.this.backing.remove(FaultyConceptList.this.backing.size() - 1);
            }
            if ((FaultyConceptList.this.fault == Fault.NO_SUCH_ELEMENT) && (this.calls == 2)) {
                throw new NoSuchElementException("faulty concept list iterator");
            }
            return this.delegate.next();
        }
    }

    /**
     * Iterator that structurally modifies / breaks the traversal of the backing list.
     */
//     private final class FaultyIterator implements Iterator<ConceptDefinitionComponent> {

        /**
         * Iterator over the real storage.
         */
        private final Iterator<ConceptDefinitionComponent> delegate = FaultyConceptList.this.backing.iterator();

        /**
         * Number of {@code next()} invocations so far.
         */
        private int calls = 0;

        @Override
        public boolean hasNext() {
            return this.delegate.hasNext();
        }

        @Override
        public ConceptDefinitionComponent next() {
            this.calls++;
            if ((FaultyConceptList.this.fault == Fault.CONCURRENT_MODIFICATION) && (this.calls == 1)) {
                // Structural modification while the list is being traversed: the delegate
                // iterator detects the changed modCount and raises a ConcurrentModificationException.
                FaultyConceptList.this.backing.remove(FaultyConceptList.this.backing.size() - 1);
            }
            if ((FaultyConceptList.this.fault == Fault.NO_SUCH_ELEMENT) && (this.calls == 2)) {
                throw new NoSuchElementException("faulty concept list iterator");
            }
            return this.delegate.next();
        }
    }

    // iterator detects the changed modCount and raises a ConcurrentModificationException.
    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the accessor under test, wired with the mocked cache and the wrapped CodeSystem.
//         this.accessor = new CodeSystemAccessorR5(this.cache, this.codeSystem);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test; the mocks are managed by Mockito.
        this.accessor = null;
    }

    /**
     * Forces the value of the (possibly private and final) field with the given name of the given
     * declaring type. Used to build deliberately broken instances under test without touching the
     * production API.
     *
     * @param target
     * 		the object whose field shall be modified
     * @param declaringType
     * 		the type declaring the field
     * @param fieldName
     * 		the name of the field
     * @param value
     * 		the new field value (may be {@code null})
     */
    private static void forceFieldValue(final Object target, final Class<?> declaringType, final String fieldName, final Object value) {
        try {
            final Field field = declaringType.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException(("Unable to force the field '" + fieldName) + "'.", e);
        }
    }

//     @Test
//     @DisplayName("getConcept() returns an empty list if the wrapped CodeSystem has no concepts")
//     void testGetConceptWithoutConcepts() {
//         // GIVEN
//         when(this.codeSystem.getConcept()).thenReturn(List.of());
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertNotNull(result, "The returned concept list must never be null.");
//         assertTrue(result.isEmpty(), "The returned concept list must be empty.");
//         verify(this.codeSystem).getConcept();
//         verifyNoMoreInteractions(this.codeSystem);
//     }

//     @Test
//     @DisplayName("getConcept() returns an empty list if the wrapped CodeSystem contains an empty concept list")
//     void testGetConceptWithEmptyConceptList() {
//         // GIVEN
//         when(this.codeSystem.getConcept()).thenReturn(List.of());
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertThat(result).isEmpty();
//         verify(this.codeSystem).getConcept();
//         verifyNoMoreInteractions(this.codeSystem);
//     }

//     @Test
//     @DisplayName("getConcept() maps a single concept to its accessor")
//     void testGetConceptWithSingleConcept() {
//         // GIVEN
//         final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
//         final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
//         when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertThat(result).containsExactly(conceptAccessor);
//         verify(this.cache).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
//         verifyNoMoreInteractions(this.cache);
//     }

//     @Test
//     @DisplayName("getConcept() maps all concepts to their accessors preserving the original order")
//     void testGetConceptWithMultipleConcepts() {
//         // GIVEN
//         final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
//         final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
//         final ConceptDefinitionComponent concept3 = mock(ConceptDefinitionComponent.class);
//         final IConceptDefinitionComponentAccessor wrappedConcept1 = mock(IConceptDefinitionComponentAccessor.class);
//         final IConceptDefinitionComponentAccessor wrappedConcept2 = mock(IConceptDefinitionComponentAccessor.class);
//         final IConceptDefinitionComponentAccessor wrappedConcept3 = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
//         when(this.cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept1);
//         when(this.cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept2);
//         when(this.cache.getAccessor(concept3, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept3);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
//         verify(this.cache).getAccessor(concept1, IConceptDefinitionComponentAccessor.class);
//         verify(this.cache).getAccessor(concept2, IConceptDefinitionComponentAccessor.class);
//         verify(this.cache).getAccessor(concept3, IConceptDefinitionComponentAccessor.class);
//         verifyNoMoreInteractions(this.cache);
//     }

//     @Test
//     @DisplayName("getConcept() returns the very accessors provided by the accessor cache")
//     void testGetConceptReturnsAccessorsFromCache() {
//         // GIVEN
//         final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
//         final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
//         when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertThat(result).hasSize(1);
//         assertSame(conceptAccessor, result.get(0), "The accessor cache result must be passed through unchanged.");
//     }

//     @Test
//     @DisplayName("getConcept() never touches the accessor cache when there is no concept at all")
//     void testGetConceptWithEmptyConceptListNeverUsesCache() {
//         // GIVEN: an empty source list means the stream has no element to map.
//         when(this.codeSystem.getConcept()).thenReturn(List.of());
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN: the mapping step (and therefore the cache) is skipped entirely.
//         assertThat(result).hasSize(0);
//         verifyNoInteractions(this.cache);
//     }

//     @Test
//     @DisplayName("getConcept() forwards the very wrapped concept component to the accessor cache")
//     void testGetConceptForwardsOriginalComponentToCache() {
//         // GIVEN: a realistic concept component with code "abc" and display "Abc".
//         final ConceptDefinitionComponent concept = new ConceptDefinitionComponent().setCode("abc").setDisplay("Abc");
//         final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
//         when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN: exactly this component instance (identity) is handed to the cache ...
//         verify(this.cache).getAccessor(same(concept), eq(IConceptDefinitionComponentAccessor.class));
//         // ... and the accessor resolved for it is passed through unchanged.
//         assertThat(result).hasSize(1);
//         assertThat(result.get(0)).isInstanceOf(IConceptDefinitionComponentAccessor.class);
//         assertSame(conceptAccessor, result.get(0));
//     }

//     @Test
//     @DisplayName("getConcept() maps every concept one-to-one, independently of the number of concepts")
//     void testGetConceptMapsEveryConceptOneToOne() {
//         // GIVEN: a larger amount of concepts (many-element path of the stream collection).
//         final int conceptCount = 10;
//         final List<ConceptDefinitionComponent> concepts = new ArrayList<>();
//         final List<IConceptDefinitionComponentAccessor> expectedAccessors = new ArrayList<>();
//         for (int index = 0; index < conceptCount; index++) {
//             final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
//             final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//             concepts.add(concept);
//             expectedAccessors.add(conceptAccessor);
//             when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         }
//         when(this.codeSystem.getConcept()).thenReturn(concepts);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN: size and one-to-one correspondence with the source components.
//         assertThat(result).hasSize(conceptCount);
//         assertThat(result).containsExactlyElementsOf(expectedAccessors);
//         for (final ConceptDefinitionComponent concept : concepts) {
//             verify(this.cache).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
//         }
//         verifyNoMoreInteractions(this.cache);
//     }

//     @Test
//     @DisplayName("getConcept() works for a concept whose optional display element is absent")
//     void testGetConceptWithConceptWithoutDisplay() {
//         // GIVEN: only the code is set, the display stays null.
//         final ConceptDefinitionComponent concept = new ConceptDefinitionComponent().setCode("only-code");
//         final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
//         when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN: no NullPointerException - the method does not inspect the component contents.
//         assertThat(result).containsExactly(conceptAccessor);
//     }

//     @Test
//     @DisplayName("getConcept() works for a concept whose optional code element is absent")
//     void testGetConceptWithConceptWithoutCode() {
//         // GIVEN: only the display is set, the code stays null.
//         final ConceptDefinitionComponent concept = new ConceptDefinitionComponent().setDisplay("display only");
//         final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
//         when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN
//         assertThat(result).hasSize(1);
//         assertSame(conceptAccessor, result.get(0));
//     }

//     @Test
//     @DisplayName("getConcept() returns only top level concepts and does not flatten nested child concepts")
//     void testGetConceptDoesNotFlattenNestedChildConcepts() {
//         // GIVEN: a parent concept with two nested child concepts.
//         final ConceptDefinitionComponent parent = new ConceptDefinitionComponent().setCode("parent");
//         parent.addConcept(new ConceptDefinitionComponent().setCode("child-1"));
//         parent.addConcept(new ConceptDefinitionComponent().setCode("child-2"));
//         final IConceptDefinitionComponentAccessor parentAccessor = mock(IConceptDefinitionComponentAccessor.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(parent));
//         when(this.cache.getAccessor(parent, IConceptDefinitionComponentAccessor.class)).thenReturn(parentAccessor);
//         // WHEN
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
//         // THEN: only the single top level concept is mapped.
//         assertThat(result).hasSize(1);
//         assertThat(result).containsExactly(parentAccessor);
//         verify(this.cache, times(1)).getAccessor(same(parent), eq(IConceptDefinitionComponentAccessor.class));
//         verifyNoMoreInteractions(this.cache);
//     }

//     @Test
//     @DisplayName("getConcept() looks up every concept component exactly once in the accessor cache")
//     void testGetConceptUsesCacheOncePerComponent() {
//         // GIVEN
//         final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
//         final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
//         when(this.codeSystem.getConcept()).thenReturn(List.of(concept1, concept2));
//         when(this.cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
//         when(this.cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
//         // WHEN
//         this.accessor.getConcept();
//         // THEN: two lookups, each with the matching component and the accessor type token.
//         verify(this.cache, times(1)).getAccessor(same(concept1), eq(IConceptDefinitionComponentAccessor.class));
//         verify(this.cache, times(1)).getAccessor(same(concept2), eq(IConceptDefinitionComponentAccessor.class));
//         verifyNoMoreInteractions(this.cache);
//     }

    @Test
    @DisplayName("getConcept() propagates a NullPointerException if the cache cannot resolve an accessor")
    void testGetConceptWithCacheReturningNull() {
        // GIVEN: the cache answers with null for the only concept component.
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(null);
        // WHEN / THEN: Guava's ImmutableList.toImmutableList() rejects null elements, so the
        // terminal collector fails - no list containing null is ever observable.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() lets a RuntimeException of the accessor cache propagate unchanged")
    void testGetConceptPropagatesRuntimeExceptionFromCache() {
        // GIVEN
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenThrow(new RuntimeException("accessor cache exploded"));
        // WHEN
        final RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> this.accessor.getConcept());
        // THEN: no wrapping, no message adaptation.
        assertThat(thrown).hasMessage("accessor cache exploded");
    }

    @Test
    @DisplayName("getConcept() returns an immutable list that rejects add() and remove() operations")
    void testReturnedConceptListIsImmutable() {
        // GIVEN
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
        // THEN: ImmutableList.toImmutableList() was used -> modifications are rejected.
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(conceptAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).containsExactly(conceptAccessor);
    }

    @Test
    @DisplayName("getConcept() is repeatable and side effect free: two calls return equal lists")
    void testGetConceptIsRepeatable() {
        // GIVEN
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(conceptAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> first = this.accessor.getConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = this.accessor.getConcept();
        // THEN
        assertThat(second).isEqualTo(first).hasSameSizeAs(first);
        verify(this.cache, times(2)).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getConcept() reads the live concept list instead of a cached snapshot")
    void testGetConceptReflectsLaterChangesOfTheUnderlyingResource() {
        // GIVEN: a mutable concept list which is handed out by the wrapped resource.
        final ConceptDefinitionComponent firstConcept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor firstAccessor = mock(IConceptDefinitionComponentAccessor.class);
        final List<ConceptDefinitionComponent> liveConcepts = new ArrayList<>(List.of(firstConcept));
        when(this.codeSystem.getConcept()).thenReturn(liveConcepts);
        when(this.cache.getAccessor(firstConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        final ImmutableList<IConceptDefinitionComponentAccessor> beforeChange = this.accessor.getConcept();
        assertThat(beforeChange).containsExactly(firstAccessor);
        // WHEN: a further concept is added to the underlying resource afterwards.
        final ConceptDefinitionComponent secondConcept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor secondAccessor = mock(IConceptDefinitionComponentAccessor.class);
        liveConcepts.add(secondConcept);
        when(this.cache.getAccessor(secondConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);
        final ImmutableList<IConceptDefinitionComponentAccessor> afterChange = this.accessor.getConcept();
        // THEN
        assertThat(afterChange).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    @DisplayName("getConcept() keeps duplicated entries of the very same component instance")
    void testGetConceptKeepsSharedComponentInstances() {
        // GIVEN: the SAME component instance is added twice to the concept list.
        final ConceptDefinitionComponent sharedConcept = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor sharedAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(Arrays.asList(sharedConcept, sharedConcept));
        when(this.cache.getAccessor(sharedConcept, IConceptDefinitionComponentAccessor.class)).thenReturn(sharedAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
        // THEN: no de-duplication, one entry per list element, identical accessor instances.
        assertThat(result).hasSize(2);
        assertSame(result.get(0), result.get(1));
        verify(this.cache, times(2)).getAccessor(sharedConcept, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getConcept() does not de-duplicate concepts that share the same code value")
    void testGetConceptDoesNotDeduplicateByIdentifier() {
        // GIVEN: two DIFFERENT components carrying the same code "DUP" but different displays.
        final ConceptDefinitionComponent firstConcept = new ConceptDefinitionComponent().setCode("DUP").setDisplay("first");
        final ConceptDefinitionComponent secondConcept = new ConceptDefinitionComponent().setCode("DUP").setDisplay("second");
        final IConceptDefinitionComponentAccessor firstAccessor = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor secondAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(firstConcept, secondConcept));
        when(this.cache.getAccessor(same(firstConcept), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(firstAccessor);
        when(this.cache.getAccessor(same(secondConcept), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(secondAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
        // THEN: both components are mapped separately in insertion order.
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    @DisplayName("getConcept() throws a NullPointerException when the wrapped CodeSystem reference is null")
    void testGetConceptWithNullWrappedCodeSystem() {
        // GIVEN: a deliberately broken accessor whose backing resource reference is null.
        forceFieldValue(this.accessor, CodeSystemAccessorR5.class, "codeSystem", null);
        // WHEN / THEN: 'this.codeSystem.getConcept()' dereferences null - no null guard exists.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("the constructor does not validate a null CodeSystem - the failure surface is getConcept()")
    void testConstructorDefersNullCodeSystemFailureToGetConcept() {
        // WHEN / THEN: construction succeeds without validation and the failure is deferred to the
        // read method (either form of failure is a NullPointerException).
        assertThatThrownBy(() -> {
            final CodeSystemAccessorR5 brokenAccessor = new CodeSystemAccessorR5(this.cache, null);
            brokenAccessor.getConcept();
        }).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() throws a NullPointerException when the resource exposes a null concept list")
    void testGetConceptWithNullConceptCollection() {
        // GIVEN: a corrupted/incomplete model whose getConcept() answers with null.
        when(this.codeSystem.getConcept()).thenReturn(null);
        // WHEN / THEN: the '.stream()' call dereferences null.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() propagates an exception raised while reading the concept collection")
    void testGetConceptPropagatesExceptionRaisedByConceptAccess() {
        // GIVEN
        when(this.codeSystem.getConcept()).thenThrow(new IllegalStateException("resource not initialized"));
        // WHEN
        final IllegalStateException thrown = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> this.accessor.getConcept());
        // THEN: the source-list access step is unprotected (no try/catch, no wrapping).
        assertThat(thrown).hasMessage("resource not initialized");
    }

    @Test
    @DisplayName("getConcept() throws a NullPointerException when no accessor cache is registered")
    void testGetConceptWithNullAccessorCache() {
        // GIVEN: an accessor without cache and a resource holding exactly one concept.
        final CodeSystemAccessorR5 cachelessAccessor = new CodeSystemAccessorR5(null, this.codeSystem);
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        // WHEN / THEN: 'getCache()' is dereferenced inside the mapping lambda without a null check.
        assertThatThrownBy(cachelessAccessor::getConcept).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() propagates an IllegalStateException of the cache lookup unmodified")
    void testGetConceptPropagatesIllegalStateExceptionFromCache() {
        // GIVEN
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalStateException("accessor cache closed"));
        // WHEN
        final IllegalStateException thrown = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () -> this.accessor.getConcept());
        // THEN
        assertThat(thrown).hasMessage("accessor cache closed");
    }

    @Test
    @DisplayName("getConcept() propagates an Error raised by the cache lookup unchanged")
    void testGetConceptPropagatesErrorFromCache() {
        // GIVEN
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenThrow(new AssertionError("fatal cache failure"));
        // WHEN
        final AssertionError thrown = org.junit.jupiter.api.Assertions.assertThrows(AssertionError.class, () -> this.accessor.getConcept());
        // THEN: the stream pipeline adds no catch/finally handling around the mapping function.
        assertThat(thrown).hasMessage("fatal cache failure");
    }

    @Test
    @DisplayName("getConcept() fails fast: the first cache failure aborts the whole operation")
    void testGetConceptFailsFastOnFirstCacheFailure() {
        // GIVEN: three concepts, the cache fails on the second lookup.
        final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept3 = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(this.cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(this.cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenThrow(new RuntimeException("second lookup failed"));
        // WHEN
        final RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> this.accessor.getConcept());
        // THEN: no partial list is returned and the third component is never looked up.
        assertThat(thrown).hasMessage("second lookup failed");
        verify(this.cache, times(1)).getAccessor(concept1, IConceptDefinitionComponentAccessor.class);
        verify(this.cache, times(1)).getAccessor(concept2, IConceptDefinitionComponentAccessor.class);
        verify(this.cache, never()).getAccessor(concept3, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    @DisplayName("getConcept() rejects a null accessor produced by the cache (all-or-nothing collection)")
    void testGetConceptRejectsNullAccessorFromCache() {
        // GIVEN: the cache returns null for the single concept component.
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(null);
        // WHEN / THEN: the NPE is raised by ImmutableList.toImmutableList(), not by the mapping.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() fails completely if one of several components maps to null")
    void testGetConceptRejectsSingleNullAmongValidMappings() {
        // GIVEN: three concepts, the middle one resolves to null (the third is never reached).
        final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept3 = mock(ConceptDefinitionComponent.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(this.cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(this.cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenReturn(null);
        // WHEN / THEN: no partially populated list is observable.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getConcept() blindly forwards a null list entry to the accessor cache")
    void testGetConceptForwardsNullComponentToCache() {
        // GIVEN: a source list containing a single null element.
        final List<ConceptDefinitionComponent> concepts = Arrays.asList(((ConceptDefinitionComponent) (null)));
        final IConceptDefinitionComponentAccessor conceptAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(concepts);
        when(this.cache.getAccessor(isNull(), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(conceptAccessor);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
        // THEN: no filtering/skipping of null entries occurs.
        assertThat(result).hasSize(1);
        verify(this.cache).getAccessor(isNull(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() completes for a wrongly typed cache result - the ClassCastException appears at the usage site")
    void testGetConceptWithWronglyTypedCacheResult() {
        // GIVEN: the cache answers with an object that is not an IConceptDefinitionComponentAccessor.
        final ConceptDefinitionComponent concept = mock(ConceptDefinitionComponent.class);
        doReturn(new Object()).when(this.cache).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
        when(this.codeSystem.getConcept()).thenReturn(List.of(concept));
        // WHEN: the mapping itself succeeds because of generic type erasure ...
        final ImmutableList<IConceptDefinitionComponentAccessor> result = this.accessor.getConcept();
        // THEN ... but consuming the element as the declared type fails outside of getConcept().
        assertThat(result).hasSize(1);
        assertThatThrownBy(() -> {
            final IConceptDefinitionComponentAccessor typedAccessor = result.get(0);
            assertThat(typedAccessor).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getConcept() propagates a ConcurrentModificationException of the streamed concept list")
    void testGetConceptPropagatesConcurrentModificationException() {
        // GIVEN: a concept list which is structurally modified while it is being traversed.
        final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
        final FaultyConceptList faultyList = new FaultyConceptList(List.of(concept1, concept2), FaultyConceptList.Fault.CONCURRENT_MODIFICATION);
        when(this.codeSystem.getConcept()).thenReturn(faultyList);
        // WHEN / THEN: the method streams the live list without copying it defensively.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(java.util.ConcurrentModificationException.class);
    }

    @Test
    @DisplayName("getConcept() propagates a NoSuchElementException raised by a faulty list iterator")
    void testGetConceptPropagatesNoSuchElementException() {
        // GIVEN: a concept list whose iterator breaks on the second next() call.
        final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
        final FaultyConceptList faultyList = new FaultyConceptList(List.of(concept1, concept2), FaultyConceptList.Fault.NO_SUCH_ELEMENT);
        when(this.codeSystem.getConcept()).thenReturn(faultyList);
        // WHEN / THEN: abnormal termination of the stream source is propagated unchanged.
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NoSuchElementException.class);
    }
}