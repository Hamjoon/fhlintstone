package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Test class for {@link ElementDefinitionAccessorR4B#getFixed()}.
 *
 * <p>The accessor is used as a test double so that the contract of
 * {@code getFixed()} (never {@code null}, {@link Optional#empty()} if no fixed
 * element is defined, otherwise the carrying {@link ITypeAccessor}) can be
 * verified independently of the concrete FHIR model implementation.</p>
 */
public class ElementDefinitionAccessorR4B_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // arrange - test double of the accessor under test
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // a) a fixed element is defined -> the Optional carries the type accessor
        ITypeAccessor fixedType = Mockito.mock(ITypeAccessor.class);
        Optional<ITypeAccessor> expected = Optional.of(fixedType);
        Mockito.when(accessor.getFixed()).thenReturn(expected);

        // act
        Optional<ITypeAccessor> actual = accessor.getFixed();

        // assert
        assertNotNull("getFixed() must never return null", actual);
        assertTrue("getFixed() must report a present value", actual.isPresent());
        assertThat(actual.get(), Matchers.sameInstance(fixedType));
        assertThat(actual, Matchers.equalTo(expected));

        // b) no fixed element is defined -> empty Optional
        Mockito.when(accessor.getFixed()).thenReturn(Optional.<ITypeAccessor>empty());

        // act
        Optional<ITypeAccessor> emptyResult = accessor.getFixed();

        // assert
        assertNotNull("getFixed() must never return null", emptyResult);
        assertFalse("getFixed() must be empty if no fixed element exists", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        // both variants have been requested exactly once
        Mockito.verify(accessor, Mockito.times(2)).getFixed();
    }
}
