// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept()
public class ConceptDefinitionComponentAccessorR4_getChildConcept_4_SBTest {

    @Test
    public void testGetChildConcept() throws Exception {
        // given: the wrapped concept holds two components ...
        final List<CodeSystem.ConceptDefinitionComponent> components =
                Arrays.asList(new CodeSystem.ConceptDefinitionComponent(),
                        new CodeSystem.ConceptDefinitionComponent());

        // ... and the cache resolves every component to its own accessor
        final List<Object> resolvedAccessors = Arrays.asList(
                (Object) Mockito.mock(childAccessorType()),
                (Object) Mockito.mock(childAccessorType()));
        final AtomicInteger lookups = new AtomicInteger();

        final Object cache = Mockito.mock(cacheType(), new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if (!"getAccessor".equals(invocation.getMethod().getName())) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
                final int index = lookups.getAndIncrement();
                return index < resolvedAccessors.size() ? resolvedAccessors.get(index) : null;
            }
        });

        final ConceptDefinitionComponentAccessorR4 accessor = accessorFor(components, cache);

        // when
        final List<?> childConcepts = accessor.getChildConcept();

        // then: one accessor per component, in the original order
        assertThat(childConcepts.size(), Matchers.is(2));
        assertThat(childConcepts.get(0), Matchers.sameInstance(resolvedAccessors.get(0)));
        assertThat(childConcepts.get(1), Matchers.sameInstance(resolvedAccessors.get(1)));
        assertThat(lookups.get(), Matchers.is(2));

        // and: a concept without components yields an empty list
        final ConceptDefinitionComponentAccessorR4 emptyAccessor =
                accessorFor(Collections.<CodeSystem.ConceptDefinitionComponent>emptyList(), cache);
        assertThat(emptyAccessor.getChildConcept().size(), Matchers.is(0));
    }

    /**
     * Builds an accessor whose wrapped concept returns {@code components} and whose cache is
     * {@code cache}; everything else runs the real implementation.
     */
    private static ConceptDefinitionComponentAccessorR4 accessorFor(
            final List<? extends CodeSystem.ConceptDefinitionComponent> components,
            final Object cache) throws Exception {
        final ConceptDefinitionComponentAccessorR4 accessor =
                Mockito.mock(ConceptDefinitionComponentAccessorR4.class, new Answer<Object>() {
                    @Override
                    public Object answer(final InvocationOnMock invocation) throws Throwable {
                        if ("getCache".equals(invocation.getMethod().getName())) {
                            return cache;
                        }
                        return invocation.callRealMethod();
                    }
                });

        final Field conceptField = ConceptDefinitionComponentAccessorR4.class.getDeclaredField("concept");
        conceptField.setAccessible(true);
        conceptField.set(accessor, Mockito.mock(conceptField.getType(), new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if ("getConcept".equals(invocation.getMethod().getName())) {
                    return components;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        }));

        return accessor;
    }

    /** The type of the cache the accessor resolves its child accessors through. */
    private static Class<?> cacheType() throws NoSuchMethodException {
        return findMethod("getCache").getReturnType();
    }

    /** The accessor type handed out by {@code getChildConcept()}. */
    private static Class<?> childAccessorType() throws Exception {
        final Type returnType = ConceptDefinitionComponentAccessorR4.class
                .getMethod("getChildConcept").getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            final Type element = ((ParameterizedType) returnType).getActualTypeArguments()[0];
            if (element instanceof Class) {
                return (Class<?>) element;
            }
        }
        throw new IllegalStateException("Unexpected return type of getChildConcept(): " + returnType);
    }

    private static Method findMethod(final String name) throws NoSuchMethodException {
        for (Class<?> type = ConceptDefinitionComponentAccessorR4.class;
                type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                return type.getDeclaredMethod(name);
            } catch (final NoSuchMethodException notDeclaredHere) {
                // keep searching up the hierarchy
            }
        }
        throw new NoSuchMethodException(name);
    }
}
