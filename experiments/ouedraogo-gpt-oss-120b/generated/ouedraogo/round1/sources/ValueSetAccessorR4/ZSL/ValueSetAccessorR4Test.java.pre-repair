package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ValueSetAccessorR4Test {

    /** Helper to create a ValueSetAccessorR4 with a given cache and ValueSet instance. */
    private ValueSetAccessorR4 createAccessor(IAccessorCache cache, ValueSet valueSet) {
        return new ValueSetAccessorR4(cache, valueSet);
    }

    /* ---------- getName() tests ---------- */

    @Test
    public void getName_ShouldReturnName_WhenValueSetHasName() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setName("TestName");
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getName();

        // assert
        assertTrue("Name should be present", result.isPresent());
        assertEquals("TestName", result.get());
    }

    @Test
    public void getName_ShouldReturnEmpty_WhenValueSetHasNoName() {
        // arrange
        ValueSet vs = new ValueSet(); // no name set
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getName();

        // assert
        assertFalse("Name should be empty", result.isPresent());
    }

    /* ---------- getUrl() tests ---------- */

    @Test
    public void getUrl_ShouldReturnUrl_WhenValueSetHasUrl() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/valueset");
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getUrl();

        // assert
        assertTrue(result.isPresent());
        assertEquals("http://example.org/valueset", result.get());
    }

    @Test
    public void getUrl_ShouldReturnEmpty_WhenValueSetHasNoUrl() {
        // arrange
        ValueSet vs = new ValueSet(); // no URL
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getUrl();

        // assert
        assertFalse(result.isPresent());
    }

    /* ---------- getDescription() tests ---------- */

    @Test
    public void getDescription_ShouldReturnDescription_WhenValueSetHasDescription() {
        // arrange
        ValueSet vs = new ValueSet();
        vs.setDescription("A test value set");
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getDescription();

        // assert
        assertTrue(result.isPresent());
        assertEquals("A test value set", result.get());
    }

    @Test
    public void getDescription_ShouldReturnEmpty_WhenValueSetHasNoDescription() {
        // arrange
        ValueSet vs = new ValueSet(); // no description
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<String> result = accessor.getDescription();

        // assert
        assertFalse(result.isPresent());
    }

    /* ---------- getCompose() tests ---------- */

    @Test
    public void getCompose_ShouldReturnAccessor_WhenComposeIsPresent() {
        // arrange
        ValueSet vs = new ValueSet();
        ValueSet.ComposeComponent compose = new ValueSet.ComposeComponent();
        vs.setCompose(compose);

        IAccessorCache cache = mock(IAccessorCache.class);
        IValueSetComposeComponentAccessor mockComposeAccessor = mock(IValueSetComposeComponentAccessor.class);
        // configure cache to return the mock accessor for the compose component
        when(cache.getAccessor(compose, IValueSetComposeComponentAccessor.class)).thenReturn(mockComposeAccessor);

        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // assert
        assertTrue("Compose accessor should be present", result.isPresent());
        assertSame("Returned accessor must be the one supplied by cache", mockComposeAccessor, result.get());

        // verify that cache was invoked exactly once with the correct arguments
        verify(cache, times(1)).getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void getCompose_ShouldReturnEmpty_WhenComposeIsAbsent() {
        // arrange
        ValueSet vs = new ValueSet(); // no compose set
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // act
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // assert
        assertFalse("Compose accessor should be empty when no compose present", result.isPresent());

        // ensure cache was never called because hasCompose() is false
        verify(cache, never()).getAccessor(any(), eq(IValueSetComposeComponentAccessor.class));
    }

    /* ---------- Additional sanity check: constructor wiring ---------- */

    @Test
    public void constructor_ShouldWireSuperclassCorrectly() {
        // This test ensures that the accessor can be instantiated without throwing and that
        // the underlying ValueSet instance is stored correctly (indirectly via the public methods).
        ValueSet vs = new ValueSet();
        vs.setName("WireTest");
        vs.setUrl("http://example.org/wire");
        vs.setDescription("Wire test description");
        IAccessorCache cache = mock(IAccessorCache.class);
        ValueSetAccessorR4 accessor = createAccessor(cache, vs);

        // Use the public API to confirm wiring
        assertThat(accessor.getName(), is(Optional.of("WireTest")));
        assertThat(accessor.getUrl(), is(Optional.of("http://example.org/wire")));
        assertThat(accessor.getDescription(), is(Optional.of("Wire test description")));
    }
}
