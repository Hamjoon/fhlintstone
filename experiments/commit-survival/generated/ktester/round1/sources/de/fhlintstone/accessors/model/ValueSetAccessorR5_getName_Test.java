package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import de.fhlintstone.accessors.IAccessorCache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR5_getName_Test{

    /** Dependency of the class under test (accessor cache / factory). */
    private IAccessorCache cache;

    /** Wrapped FHIR resource. */
    private ValueSet valueSet;

    /** Class under test. */
    private ValueSetAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing has to be prepared globally for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        this.cache = mock(IAccessorCache.class);
        this.valueSet = mock(ValueSet.class);
        this.accessor = new ValueSetAccessorR5(this.cache, this.valueSet);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks so that no state leaks into other test cases.
        reset(this.cache, this.valueSet);
        this.accessor = null;
        this.valueSet = null;
        this.cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing has to be released globally after all tests have run.
    }

    @Test
    @DisplayName("getName() returns an empty Optional if the wrapped ValueSet has no name")
    void testGetNameWithoutName() {
        // given
        when(this.valueSet.hasName()).thenReturn(false);

        // when
        final Optional<String> result = this.accessor.getName();

        // then
        assertThat(result).isEmpty();
        verify(this.valueSet).hasName();
        verify(this.valueSet, never()).getName();
    }

    @Test
    @DisplayName("getName() returns the name of the wrapped ValueSet if present")
    void testGetNameWithName() {
        // given
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("Lorem ipsum");

        // when
        final Optional<String> result = this.accessor.getName();

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Lorem ipsum");
        verify(this.valueSet).hasName();
        verify(this.valueSet).getName();
    }

    @Test
    @DisplayName("getName() is repeatable and does not touch the accessor cache")
    void testGetNameIsIdempotentAndCacheIsNotUsed() {
        // given
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("Dolor sit amet");

        // when
        final Optional<String> first = this.accessor.getName();
        final Optional<String> second = this.accessor.getName();

        // then
        assertThat(first).contains("Dolor sit amet");
        assertThat(second).contains("Dolor sit amet");
        verifyNoInteractions(this.cache);
    }
}