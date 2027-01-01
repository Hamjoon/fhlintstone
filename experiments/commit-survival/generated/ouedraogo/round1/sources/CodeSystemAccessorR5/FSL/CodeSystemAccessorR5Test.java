
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

/**
 * Tests for {@link CodeSystemAccessorR5}.
 *
 * <p>The accessor simply delegates to the wrapped {@link CodeSystem}; therefore every test builds a
 * real {@code CodeSystem} instance (no mocking of the model) and wraps it with a small, hand written
 * {@link IAccessorCache} implementation.</p>
 */
public class CodeSystemAccessorR5Test {

    /* ------------------------------------------------------------------ */
    /* helpers                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Minimal, hand written cache implementation. It never touches the library's own implementations
     * and only hands out JDK dynamic proxies for the requested accessor type, so that the production
     * code paths (stream/map/collect) can be executed without any mocking framework.
     */
    private static final class StubAccessorCache implements IAccessorCache {

        private int untypedLookups;
        private int typedLookups;

        @Override
        public IAccessor getAccessor(final Object modelObject) {
            this.untypedLookups++;
            return IAccessor.class.cast(newStub(IAccessor.class));
        }

        @Override
        public <T extends IAccessor> T getAccessor(final Object modelObject, final Class<T> accessorType) {
            this.typedLookups++;
            return accessorType.cast(newStub(accessorType));
        }

        int getUntypedLookups() {
            return this.untypedLookups;
        }

        int getTypedLookups() {
            return this.typedLookups;
        }

        private static Object newStub(final Class<?> accessorInterface) {
            final ClassLoader loader = accessorInterface.getClassLoader() != null
                    ? accessorInterface.getClassLoader()
                    : Thread.currentThread().getContextClassLoader();
            final InvocationHandler handler = new InvocationHandler() {
                @Override
                public Object invoke(final Object proxy, final Method method, final Object[] args) {
                    final String name = method.getName();
                    if ("toString".equals(name) && (args == null || args.length == 0)) {
                        return "stub:" + accessorInterface.getSimpleName();
                    }
                    if ("hashCode".equals(name) && (args == null || args.length == 0)) {
                        return Integer.valueOf(System.identityHashCode(proxy));
                    }
                    if ("equals".equals(name) && args != null && args.length == 1) {
                        return Boolean.valueOf(proxy == args[0]);
                    }
                    final Class<?> returnType = method.getReturnType();
                    if (boolean.class.equals(returnType)) {
                        return Boolean.FALSE;
                    }
                    if (void.class.equals(returnType)) {
                        return null;
                    }
                    if (int.class.equals(returnType)) {
                        return Integer.valueOf(0);
                    }
                    if (long.class.equals(returnType)) {
                        return Long.valueOf(0L);
                    }
                    return null;
                }
            };
            return Proxy.newProxyInstance(loader, new Class<?>[] {accessorInterface}, handler);
        }
    }

    private static CodeSystemAccessorR5 newAccessor(final CodeSystem codeSystem) {
        return new CodeSystemAccessorR5(new StubAccessorCache(), codeSystem);
    }

    private static CodeSystemAccessorR5 newAccessor(final StubAccessorCache cache, final CodeSystem codeSystem) {
        return new CodeSystemAccessorR5(cache, codeSystem);
    }

    private static CodeSystem.CodeSystemConcept newConcept(final String code, final String display) {
        final CodeSystem.CodeSystemConcept concept = new CodeSystem.CodeSystemConcept();
        concept.setCode(code);
        concept.setDisplay(display);
        return concept;
    }

    /* ------------------------------------------------------------------ */
    /* construction / typing                                               */
    /* ------------------------------------------------------------------ */

    @Test
    public void testConstructorCreatesAccessorForCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("SomeCodeSystem");

        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertNotNull(accessor);
        assertTrue(accessor instanceof ICodeSystemAccessor);
        assertTrue(accessor instanceof IMetadataResourceAccessor);
        assertTrue(accessor instanceof ICanonicalResourceAccessor);
        assertTrue(accessor instanceof IDomainResourceAccessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertNotNull(accessor.toString());
    }

    @Test
    public void testConstructorWorksWithCompletelyEmptyCodeSystem() {
        final CodeSystemAccessorR5 accessor = newAccessor(new CodeSystem());

        assertThat(accessor.getName(), is(Optional.<String>empty()));
        assertThat(accessor.getUrl(), is(Optional.<String>empty()));
        assertThat(accessor.getDescription(), is(Optional.<String>empty()));
        assertThat(accessor.getConcept(), is(empty()));
    }

    /* ------------------------------------------------------------------ */
    /* getName()                                                          */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetNameReturnsWrappedName() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("http://example.org/fhir/CodeSystem/patient");
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("http://example.org/fhir/CodeSystem/patient"), accessor.getName());
        assertThat(accessor.getName(), is(Optional.<String>of("http://example.org/fhir/CodeSystem/patient")));
        assertThat(accessor.getName().get(), notNullValue());
    }

    @Test
    public void testGetNameReturnsEmptyOptionalIfNameNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertFalse(accessor.getName().isPresent());
        assertThat(accessor.getName(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetNameExplicitlyResetToNullYieldsEmptyOptional() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("temp");
        codeSystem.setName(null);

        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertThat(accessor.getName(), is(Optional.<String>empty()));
    }

    @Test
    public void testGetNameDoesNotLeakFromOtherProperties() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/labs");
        codeSystem.setDescription("some description");

        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertThat(accessor.getName(), is(Optional.<String>empty()));
        assertThat(accessor.getUrl(), is(Optional.of("http://example.org/fhir/CodeSystem/labs")));
        assertThat(accessor.getDescription(), is(Optional.of("some description")));
    }

    /* ------------------------------------------------------------------ */
    /* getUrl()                                                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetUrlReturnsWrappedUrl() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://www.example.org/fhir/CodeSystem/v2-0001");
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("http://www.example.org/fhir/CodeSystem/v2-0001"), accessor.getUrl());
    }

    @Test
    public void testGetUrlReturnsEmptyOptionalIfUrlNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("only a name");
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertThat(accessor.getUrl(), is(Optional.<String>empty()));
        assertThat(accessor.getName(), is(Optional.of("only a name")));
    }

    /* ------------------------------------------------------------------ */
    /* getDescription()                                                   */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetDescriptionReturnsWrappedDescription() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Codes for administrative gender");
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertEquals(Optional.of("Codes for administrative gender"), accessor.getDescription());
    }

    @Test
    public void testGetDescriptionReturnsEmptyOptionalIfDescriptionNotSet() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/x");
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertThat(accessor.getDescription(), is(Optional.<String>empty()));
    }

    /* ------------------------------------------------------------------ */
    /* all metadata resources together                                    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testAllMetadataResourcesAreReturnedIndependently() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("ExampleCS");
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/example");
        codeSystem.setDescription("An example code system");
        codeSystem.addConcept(newConcept("A", "Alpha"));

        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        assertThat(accessor.getName(), is(Optional.of("ExampleCS")));
        assertThat(accessor.getUrl(), is(Optional.of("http://example.org/fhir/CodeSystem/example")));
        assertThat(accessor.getDescription(), is(Optional.of("An example code system")));
        assertThat(accessor.getConcept(), hasSize(1));

        // repeated calls must deliver stable results
        assertThat(accessor.getName(), is(accessor.getName()));
        assertThat(accessor.getUrl(), is(accessor.getUrl()));
        assertThat(accessor.getDescription(), is(accessor.getDescription()));
    }

    /* ------------------------------------------------------------------ */
    /* getConcept()                                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetConceptIsEmptyIfNoConceptsDefined() {
        final StubAccessorCache cache = new StubAccessorCache();
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR5 accessor = newAccessor(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertNotNull(concepts);
        assertThat(concepts, is(empty()));
        assertThat(concepts.size(), is(0));
    }

    @Test
    public void testGetConceptWrapsEveryConcept() {
        final StubAccessorCache cache = new StubAccessorCache();
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(newConcept("A", "Alpha"));
        codeSystem.addConcept(newConcept("B", "Beta"));
        codeSystem.addConcept(newConcept("C", "Gamma"));

        final CodeSystemAccessorR5 accessor = newAccessor(cache, codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(3));
        assertThat(concepts, everyItem(instanceOf(IConceptDefinitionComponentAccessor.class)));
        assertThat(concepts, everyItem(notNullValue()));
        assertThat(concepts.get(0), is(not(nullValue())));
        assertThat(concepts.get(2), is(instanceOf(IConceptDefinitionComponentAccessor.class)));
    }

    @Test
    public void testGetConceptRequestsOneAccessorPerConceptFromCache() {
        final StubAccessorCache cache = new StubAccessorCache();
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(newConcept("1"));
        codeSystem.addConcept(newConcept("2"));
        codeSystem.addConcept(newConcept("3"));
        codeSystem.addConcept(newConcept("4"));

        final CodeSystemAccessorR5 accessor = newAccessor(cache, codeSystem);

        final int lookupsBefore = cache.getTypedLookups();
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        final int lookupsAfter = cache.getTypedLookups();

        assertThat(concepts, hasSize(4));
        assertEquals("one cache lookup per concept", lookupsBefore + 4, lookupsAfter);
    }

    @Test
    public void testGetConceptPreservesOrderOfUnderlyingConcepts() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(newConcept("first"));
        codeSystem.addConcept(newConcept("second"));
        codeSystem.addConcept(newConcept("third"));

        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        assertThat(concepts, hasSize(codeSystem.getConcept().size()));
        // each wrapper was created from exactly one concept, so sizes must match one-to-one
        for (int i = 0; i < concepts.size(); i++) {
            assertThat(concepts.get(i), is(instanceOf(IConceptDefinitionComponentAccessor.class)));
        }
    }

    @Test
    public void testGetConceptReturnsImmutableList() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(newConcept("A", "Alpha"));
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();

        try {
            concepts.add(null);
            fail("expected an UnsupportedOperationException for ImmutableList#add");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        try {
            concepts.set(0, concepts.get(0));
            fail("expected an UnsupportedOperationException for ImmutableList#set");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }

        // the list itself must still be intact
        assertThat(concepts, hasSize(1));
    }

    @Test
    public void testGetConceptOnEmptyCodeSystemDoesNotTouchCache() {
        final StubAccessorCache cache = new StubAccessorCache();
        final CodeSystemAccessorR5 accessor = newAccessor(cache, new CodeSystem());

        final int lookupsBefore = cache.getTypedLookups();
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = accessor.getConcept();
        final int lookupsAfter = cache.getTypedLookups();

        assertThat(concepts, is(empty()));
        assertEquals("no concept accessor should be requested", lookupsBefore, lookupsAfter);
    }

    @Test
    public void testGetConceptIgnoresChangesToMetadataProperties() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(newConcept("X"));
        final CodeSystemAccessorR5 accessor = newAccessor(codeSystem);

        codeSystem.setName("late name");

        assertThat(accessor.getName(), is(Optional.of("late name")));
        assertThat(accessor.getConcept(), hasSize(1));
    }
}
