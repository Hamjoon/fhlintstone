package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class FrameworkTypeLocatorBase_determineModelTypes_5_STest {

    /**
     * Delivers the appropriate empty value for the given return type.
     *
     * Mockito's default answer only covers the JDK collection interfaces (List, Set, Map, ...).
     * The accessors of this framework, however, declare their collection returning methods with
     * the Guava types (ImmutableList, ImmutableCollection, ImmutableSet, ...). For those return
     * types Mockito returns null, which results in
     * "Cannot invoke ImmutableList.isEmpty() because types is null".
     */
    private static Object emptyValueFor(Class<?> type) {
        if (type == null || type == void.class) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == char.class) {
            return Character.valueOf('\u0000');
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Optional.class.equals(type)) {
            return Optional.empty();
        }
        // The Guava types have to be checked before the JDK interfaces, because they are
        // implementations of them (ImmutableList is a List, ImmutableMap is a Map, ...).
        if (ImmutableList.class.isAssignableFrom(type)) {
            return ImmutableList.of();
        }
        if (ImmutableSet.class.isAssignableFrom(type)) {
            return ImmutableSet.of();
        }
        if (ImmutableMap.class.isAssignableFrom(type)) {
            return ImmutableMap.of();
        }
        if (ImmutableCollection.class.isAssignableFrom(type)) {
            return ImmutableCollection.of();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (Iterable.class.isAssignableFrom(type)) {
            return Collections.emptyList();
        }
        if (Map.class.isAssignableFrom(type)) {
            return Collections.emptyMap();
        }
        return null;
    }

    /** Answers every unstubbed call with an empty value instead of null. */
    private static final Answer<Object> EMPTY_VALUES = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            return emptyValueFor(invocation.getMethod().getReturnType());
        }
    };

    /**
     * Delegates to the real implementation of all concrete methods of the abstract base class
     * (this is what Mockito.CALLS_REAL_METHODS would do) and answers the not implemented
     * abstract methods with empty values instead of null.
     */
    private static final Answer<Object> REAL_METHODS_WITH_EMPTY_FALLBACK = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            if (!Modifier.isAbstract(method.getModifiers())) {
                return invocation.callRealMethod();
            }
            return emptyValueFor(method.getReturnType());
        }
    };

    @Test
    public void testDetermineModelTypes() throws Exception {
        // FrameworkTypeLocatorBase is an abstract base class, therefore a partial mock is
        // created which delegates the call to the real implementation of determineModelTypes(..).
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, REAL_METHODS_WITH_EMPTY_FALLBACK);

        // A plain element definition accessor: every collection returning accessor method
        // (e.g. the type reference components) answers with an empty collection, so the element
        // definition carries no type reference at all.
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, EMPTY_VALUES);

        // The preferred type mapper does not know any type, i.e. every requested URI would
        // stay unmapped. Since the element has no type reference component, the mapper is
        // never consulted and no model type can be determined.
        int numberOfModelTypes =
                locator.determineModelTypes(element, uri -> Optional.empty()).size();

        assertThat("An element definition without type references has no model types.",
                numberOfModelTypes, Matchers.is(0));
    }
}
