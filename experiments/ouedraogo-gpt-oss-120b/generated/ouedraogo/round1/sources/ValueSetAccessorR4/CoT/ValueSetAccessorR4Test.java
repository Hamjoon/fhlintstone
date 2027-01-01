package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * JUnit‑4 test suite for {@link ValueSetAccessorR4}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods declared in {@code ValueSetAccessorR4}</li>
 *   <li>Typical (happy‑path) usage</li>
 *   <li>Edge cases where the wrapped {@link ValueSet} does not contain the queried element</li>
 *   <li>Constructor argument validation (null checks)</li>
 *   <li>Interaction with {@link IAccessorCache} when a compose component is present</li>
 * </ul>
 */
public class ValueSetAccessorR4Test {

    private IAccessorCache mockCache;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // A simple Mockito mock is sufficient – the production code only calls the generic
        // getAccessor(Object, Class) method when a compose component exists.
        mockCache = mock(IAccessorCache.class);
    }

    /*** ----------------------------------------------------------------------
     *  Public method signatures of ValueSetAccessorR4
     *  ---------------------------------------------------------------------- */
    // Constructor
    // public ValueSetAccessorR4(IAccessorCache cache, ValueSet valueSet)

    // Optional<String> getName()
    // Optional<String> getUrl()
    // Optional<String> getDescription()
    // Optional<IValueSetComposeComponentAccessor> getCompose()

    /*** ----------------------------------------------------------------------
     *  Basic “happy‑path” tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void testGetName_present() {
        ValueSet vs = new ValueSet();
        vs.setName("TestName");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> name = accessor.getName();

        assertTrue("Name should be present", name.isPresent());
        assertEquals("TestName", name.get());
    }

    @Test
    public void testGetName_absent() {
        ValueSet vs = new ValueSet(); // no name set

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> name = accessor.getName();

        assertFalse("Name should be absent", name.isPresent());
    }

    @Test
    public void testGetUrl_present() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/fhir/ValueSet/Test");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("http://example.org/fhir/ValueSet/Test", url.get());
    }

    @Test
    public void testGetUrl_absent() {
        ValueSet vs = new ValueSet(); // no URL set

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> url = accessor.getUrl();

        assertFalse(url.isPresent());
    }

    @Test
    public void testGetDescription_present() {
        ValueSet vs = new ValueSet();
        vs.setDescription("A description for the test value set");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals("A description for the test value set", description.get());
    }

    @Test
    public void testGetDescription_absent() {
        ValueSet vs = new ValueSet(); // no description

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> description = accessor.getDescription();

        assertFalse(description.isPresent());
    }

    /*** ----------------------------------------------------------------------
     *  Compose component handling
     *  ---------------------------------------------------------------------- */

    @Test
    public void testGetCompose_present() {
        // Build a ValueSet with a compose component
        ValueSet vs = new ValueSet();
        ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();
        vs.setCompose(compose);

        // Prepare a mock accessor that the cache will return
        IValueSetComposeComponentAccessor mockComposeAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(mockCache.getAccessor(compose, IValueSetComposeComponentAccessor.class))
                .thenReturn(mockComposeAccessor);

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        // Verify that the accessor is present and that it is exactly the instance supplied by the cache
        assertTrue(result.isPresent());
        assertSame(mockComposeAccessor, result.get());

        // Verify interaction with the cache – it should be called once with the correct arguments
        verify(mockCache, times(1))
                .getAccessor(compose, IValueSetComposeComponentAccessor.class);
    }

    @Test
    public void testGetCompose_absent() {
        // ValueSet without a compose component
        ValueSet vs = new ValueSet();

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();

        assertFalse("Compose should be absent when the wrapped ValueSet has none", result.isPresent());

        // No interaction with the cache is expected because the method returns early
        verifyNoInteractions(mockCache);
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void testConstructor_nullCache_throwsNPE() {
        ValueSet vs = new ValueSet();

        thrown.expect(NullPointerException.class);
        new ValueSetAccessorR4(null, vs);
    }

    @Test
    public void testConstructor_nullValueSet_throwsNPE() {
        thrown.expect(NullPointerException.class);
        new ValueSetAccessorR4(mockCache, null);
    }

    @Test
    public void testGetName_emptyString_isConsideredPresent() {
        ValueSet vs = new ValueSet();
        // According to the HL7 model, an empty string still counts as “hasName” == true.
        vs.setName("");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> name = accessor.getName();

        assertTrue("Empty string name should still be wrapped in Optional", name.isPresent());
        assertEquals("", name.get());
    }

    @Test
    public void testGetUrl_emptyString_isConsideredPresent() {
        ValueSet vs = new ValueSet();
        vs.setUrl("");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> url = accessor.getUrl();

        assertTrue(url.isPresent());
        assertEquals("", url.get());
    }

    @Test
    public void testGetDescription_emptyString_isConsideredPresent() {
        ValueSet vs = new ValueSet();
        vs.setDescription("");

        ValueSetAccessorR4 accessor = new ValueSetAccessorR4(mockCache, vs);
        Optional<String> description = accessor.getDescription();

        assertTrue(description.isPresent());
        assertEquals("", description.get());
    }

    /*** ----------------------------------------------------------------------
     *  Helper methods (none required for this test suite)
     *  ---------------------------------------------------------------------- */
}
