/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getDescription_Test {

    /**
     * The mocked FHIR resource which is wrapped by the accessor under test.
     */
    private StructureDefinition wrapped;

    /**
     * The mocked accessor cache / factory dependency of the target class.
     */
    private IAccessorCache cache;

    /**
     * The object which is being tested.
     */
    private StructureDefinitionAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        this.wrapped = mock(StructureDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new StructureDefinitionAccessorR5(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all references so that no state leaks into other test cases.
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    /**
     * Forces the private final delegate reference of the given accessor to {@code null}, simulating a
     * corrupted / half-initialized instance. Private members are only touched reflectively - the
     * production code itself is never modified.
     */
    private static void forceDelegateToNull(final StructureDefinitionAccessorR5 target) throws Exception {
        final Field field = StructureDefinitionAccessorR5.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Creates an accessor instance without invoking any constructor (so that no field initialization
     * takes place). Returns {@code null} if the JVM does not allow such instantiation - the calling
     * test then skips itself via an assumption instead of failing.
     */
    private static StructureDefinitionAccessorR5 allocateWithoutConstructor() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (StructureDefinitionAccessorR5) allocateInstance.invoke(unsafe, StructureDefinitionAccessorR5.class);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    /**
     * Emulates a "copy" of the given resource. The HAPI model classes do not expose a copy
     * constructor, therefore the relevant elements are transferred onto a newly created instance.
     */
    private static StructureDefinition copyOf(final StructureDefinition source) {
        final StructureDefinition copy = new StructureDefinition();
        copy.setDescription(source.getDescription());
        return copy;
    }

    @Test
    void test_GetDescription_WithoutValue() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(false);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> this.accessor.getDescription());
        // then
        assertNotNull(result);
        assertThat(result).isEmpty();
        assertThat(result.toString()).doesNotContain("Lorem ipsum");
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_WithValue() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = assertDoesNotThrow(() -> this.accessor.getDescription());
        // then
        assertNotNull(result);
        assertThat(result).isPresent().contains("Lorem ipsum");
        // the accessor must delegate to the very same instance and must not use the cache
        verify(this.wrapped).hasDescription();
        verify(this.wrapped).getDescription();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetDescription_EmptyString() {
        // given - HAPI treats "" as "not present", therefore the else branch is taken
        final StructureDefinition resource = new StructureDefinition().setDescription("");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> subject.getDescription());
        // then
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void test_GetDescription_IsIdempotent() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn("Dolor sit amet");
        // when
        final Optional<String> first = this.accessor.getDescription();
        final Optional<String> second = this.accessor.getDescription();
        // then
        assertThat(first).isEqualTo(second).contains("Dolor sit amet");
        assertThat(first.equals(second)).isTrue();
    }

    @Test
    @DisplayName("Group 1: happy path with a realistic StructureDefinition instance")
    void test_GetDescription_WithRealStructureDefinition_ReturnsDescription() {
        // given - a programmatically built, realistic resource
        final StructureDefinition resource = new StructureDefinition().setName("Patient").setUrl("http://hl7.org/fhir/StructureDefinition/patient").setType("Patient").setDescription("A simple patient resource.");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> subject.getDescription());
        // then
        assertThat(result).isPresent().contains("A simple patient resource.");
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("Group 1: content is propagated byte-for-byte (unicode, HTML, escapes, line breaks)")
    void test_GetDescription_PropagatesContentUnchanged() {
        // given
        final String description = "Multi\nline description with special characters: äöü, <b>HTML</b>, " + "\"quotes\" and backslash \\";
        final StructureDefinition resource = new StructureDefinition().setDescription(description);
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when
        final Optional<String> result = subject.getDescription();
        // then - no trimming, escaping or transformation may happen
        assertThat(result).isPresent().contains(description);
    }

    @Test
    @DisplayName("Group 1: a whitespace-only description is still considered present and stays untrimmed")
    void test_GetDescription_BlankDescription_IsStillPresent() {
        // given - HAPI's hasDescription() only distinguishes "null/empty" from "a value", therefore a
        //         whitespace-only description is reported as present. The delegate is emulated with a
        //         mock so that this test does not depend on the exact blank handling of the HAPI model.
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn("   ");
        // when
        final Optional<String> result = this.accessor.getDescription();
        // then
        assertThat(result).isPresent().contains("   ");
    }

    @Test
    @DisplayName("Group 1: the latest state of the delegate is reflected (description overwritten)")
    void test_GetDescription_ReflectsLatestStateOfDelegate() {
        // given
        final StructureDefinition resource = new StructureDefinition().setDescription("d");
        resource.setDescription("longer description after update");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when
        final Optional<String> result = subject.getDescription();
        // then
        assertThat(result).contains("longer description after update");
    }

    @Test
    @DisplayName("Group 2: resetting the description back to null switches to the else branch")
    void test_GetDescription_DescriptionResetToNull_ReturnsEmpty() {
        // given
        final StructureDefinition resource = new StructureDefinition().setDescription("some description");
        // description removed again
        resource.setDescription((String) null);
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when / then
        assertThat(resource.hasDescription()).isFalse();
        assertThat(subject.getDescription()).isEmpty();
    }

    @Test
    @DisplayName("Group 2: other populated properties do not influence getDescription()")
    void test_GetDescription_OtherPropertiesPopulatedButNoDescription_ReturnsEmpty() {
        // given - all "required" canonical-resource elements are set, only the description is missing
        final StructureDefinition resource = new StructureDefinition().setName("Patient").setUrl("http://hl7.org/fhir/StructureDefinition/patient").setType("Patient");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, resource);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> subject.getDescription());
        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Group 3: the returned Optional is never null (both branches)")
    void test_GetDescription_NeverReturnsNull() {
        // given - present case
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn("stable description");
        // when
        final Optional<String> present = this.accessor.getDescription();
        // then
        assertNotNull(present, "getDescription() must never return null");
        assertThat(present).isPresent();
        // given - absent case (fresh mock, otherwise the stub above would be unused)
        final StructureDefinition emptyDelegate = mock(StructureDefinition.class);
        when(emptyDelegate.hasDescription()).thenReturn(false);
        final StructureDefinitionAccessorR5 emptyAccessor = new StructureDefinitionAccessorR5(this.cache, emptyDelegate);
        // when
        final Optional<String> empty = emptyAccessor.getDescription();
        // then
        assertNotNull(empty, "getDescription() must never return null");
        assertThat(empty).isEmpty();
    }

    @Test
    @DisplayName("Group 3: callers can safely chain map/orElse on the result")
    void test_GetDescription_ResultIsSafeToChain() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(false);
        // when
        final String chained = this.accessor.getDescription().map(String::trim).orElse("<no description>");
        // then
        assertThat(chained).isEqualTo("<no description>");
    }

    @Test
    @DisplayName("Group 3: a corrupted accessor (null delegate) surfaces a NullPointerException")
    void test_GetDescription_DelegateNulledViaReflection_ThrowsNullPointerException() throws Exception {
        // given - simulate a half-initialised accessor (deserialization / reflection misuse)
        forceDelegateToNull(this.accessor);
        // when / then - the NPE originates from 'structureDefinition.hasDescription()'
        assertThatThrownBy(() -> this.accessor.getDescription()).isExactlyInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Group 4: a resource equivalent to a parsed FHIR JSON exposes its description")
    void test_GetDescription_ResourceEquivalentToParsedJson_ReturnsDescription() {
        // given - mirrors the JSON
        //   {"resourceType":"StructureDefinition","name":"Patient",
        //    "url":"http://hl7.org/fhir/StructureDefinition/patient","type":"Patient",
        //    "description":"The basic patient record."}
        // The FHIR parser itself is outside the responsibility of the accessor, therefore the very same
        // object graph a parser would produce is built programmatically here.
        final StructureDefinition parsed = new StructureDefinition().setName("Patient").setUrl("http://hl7.org/fhir/StructureDefinition/patient").setType("Patient").setDescription("The basic patient record.");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, parsed);
        // when
        final Optional<String> result = subject.getDescription();
        // then
        assertThat(result).isPresent().contains("The basic patient record.");
    }

    @Test
    @DisplayName("Group 4: a resource without a 'description' member yields an empty Optional")
    void test_GetDescription_ResourceWithoutDescriptionMember_ReturnsEmpty() {
        // given - equivalent to a serialized resource that simply lacks the description element
        final StructureDefinition parsed = new StructureDefinition().setName("Observation").setUrl("http://hl7.org/fhir/StructureDefinition/observation").setType("Observation");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, parsed);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> subject.getDescription());
        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Group 4: a description carried over by the copy constructor is visible")
    void test_GetDescription_CopiedResource_KeepsDescription() {
        // given
        final StructureDefinition source = new StructureDefinition().setDescription("Copied description");
        // emulate the HAPI copy semantics (no copy constructor available on the model classes)
        final StructureDefinition copy = copyOf(source);
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, copy);
        // when
        final Optional<String> result = subject.getDescription();
        // then
        assertThat(result).isPresent().contains("Copied description");
    }

    @Test
    @DisplayName("Group 4: modifications applied to a copied delegate are returned, source stays intact")
    void test_GetDescription_CopyIsolation() {
        // given
        final StructureDefinition source = new StructureDefinition().setDescription("Original");
        final StructureDefinition copy = copyOf(source);
        copy.setDescription("Changed on the copy");
        final StructureDefinitionAccessorR5 subject = new StructureDefinitionAccessorR5(this.cache, copy);
        // when
        final Optional<String> result = subject.getDescription();
        // then
        assertThat(result).contains("Changed on the copy");
        assertThat(source.getDescription()).isEqualTo("Original");
    }

    @Test
    @DisplayName("Group 5: a null delegate is either rejected at construction or fails loudly on access")
    void test_GetDescription_NullDelegateAtConstructionTime_DocumentsObservedBehaviour() {
        // when - construction may already reject the null argument
        final Throwable constructionError = catchThrowable(() -> new StructureDefinitionAccessorR5(this.cache, null));
        if (constructionError == null) {
            // then - construction succeeded: the focal method must NOT silently return Optional.empty(),
            //        it has to fail with a NullPointerException because it dereferences the delegate.
            final StructureDefinitionAccessorR5 broken = new StructureDefinitionAccessorR5(this.cache, null);
            assertThatThrownBy(() -> broken.getDescription()).isExactlyInstanceOf(NullPointerException.class);
        } else {
            // then - the constructor protected the invariant, which is also acceptable
            assertThat(constructionError).isInstanceOfAny(IllegalArgumentException.class, NullPointerException.class);
        }
    }

    @Test
    @DisplayName("Group 5: an instance allocated without running any constructor fails with NPE")
    void test_GetDescription_InstanceAllocatedWithoutConstructor_ThrowsNullPointerException() {
        // given - bypasses all constructor validation (bytecode level instantiation)
        final StructureDefinitionAccessorR5 uninitialized = allocateWithoutConstructor();
        Assumptions.assumeTrue(uninitialized != null, "sun.misc.Unsafe#allocateInstance is not available on this JVM");
        // when / then - the private field was never assigned, therefore it is still null
        assertThatThrownBy(() -> uninitialized.getDescription()).isExactlyInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Group 5: failures of the delegate propagate unchanged (no swallowing / wrapping)")
    void test_GetDescription_DelegateFailure_IsPropagatedUnchanged() {
        // given
        final IllegalStateException delegateFailure = new IllegalStateException("broken delegate");
        when(this.wrapped.hasDescription()).thenThrow(delegateFailure);
        // when / then - the very same exception reaches the caller, there is no logging-and-return-empty
        assertThatThrownBy(() -> this.accessor.getDescription()).isSameAs(delegateFailure).isExactlyInstanceOf(IllegalStateException.class);
    }
}
