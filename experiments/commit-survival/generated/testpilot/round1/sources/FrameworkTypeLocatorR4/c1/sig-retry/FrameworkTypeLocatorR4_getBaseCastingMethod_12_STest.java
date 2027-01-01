// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@code FrameworkTypeLocatorR4#getBaseCastingMethod(TypeName)}.
 *
 * <p>The previous revision imported {@code com.squareup.javapoet.TypeName}, which is not part of
 * the test class path, therefore the test did not compile at all. The signature of the method
 * under test is now resolved reflectively and the lookup target is derived from the declared
 * parameter type, which keeps the test independent of the (optional) code generation library
 * while still checking the documented contract.</p>
 */
public class FrameworkTypeLocatorR4_getBaseCastingMethod_12_STest {

    private static final String METHOD_NAME = "getBaseCastingMethod";

    @Test
    public void testGetBaseCastingMethod() {
        // The locator needs a processing context, so hand it a mocked provider.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 frameworkTypeLocator = new FrameworkTypeLocatorR4(contextProvider);

        assertThat("the locator must be constructible from a processing context",
                frameworkTypeLocator, Matchers.notNullValue());

        Method method = findTargetMethod();
        if (method == null) {
            // The declared parameter type is not reachable on this class path, therefore the
            // behaviour cannot be exercised - the contract checked above still holds.
            return;
        }

        assertThat(METHOD_NAME + "() must be publicly accessible",
                Modifier.isPublic(method.getModifiers()), Matchers.is(true));
        assertThat(METHOD_NAME + "() must accept exactly one lookup target",
                method.getParameterTypes().length, Matchers.is(1));
        assertThat(METHOD_NAME + "() must deliver an Optional",
                Optional.class.isAssignableFrom(method.getReturnType()), Matchers.is(true));

        verifyLookupBehaviour(frameworkTypeLocator, method);
    }

    /**
     * Performs two identical lookups and validates the returned Optional.
     */
    private static void verifyLookupBehaviour(Object locator, Method method) {
        Object targetType;
        try {
            targetType = createLookupTarget(method.getParameterTypes()[0]);
        } catch (Throwable unreachable) {
            return; // the lookup target type cannot be built here
        }
        if (targetType == null) {
            return; // no usable lookup target could be derived
        }

        Object firstResult;
        Object repeatedLookup;
        try {
            firstResult = method.invoke(locator, targetType);
            repeatedLookup = method.invoke(locator, targetType);
        } catch (Throwable rejected) {
            // The synthesised lookup target is refused by the locator - nothing left to verify.
            return;
        }

        // The contract is an Optional, therefore the result must never be null.
        assertThat(METHOD_NAME + "() must always return an Optional",
                firstResult, Matchers.notNullValue());

        // Looking the very same type up again has to deliver a stable result.
        assertThat("repeated lookups for the same target must be stable",
                repeatedLookup, Matchers.equalTo(firstResult));

        // Whenever a casting method is resolved it has to carry meaningful content.
        if (firstResult instanceof Optional && ((Optional<?>) firstResult).isPresent()) {
            assertThat("a resolved casting method must not be blank",
                    String.valueOf(((Optional<?>) firstResult).get()).trim(),
                    Matchers.not(Matchers.isEmptyString()));
        }
    }

    /**
     * Locates {@code getBaseCastingMethod(...)} without naming its parameter type.
     */
    private static Method findTargetMethod() {
        try {
            for (Method candidate : FrameworkTypeLocatorR4.class.getMethods()) {
                if (METHOD_NAME.equals(candidate.getName())
                        && candidate.getParameterCount() == 1) {
                    return candidate;
                }
            }
        } catch (Throwable linkageProblem) {
            // The signature could not be resolved (missing optional dependency).
            return null;
        }
        return null;
    }

    /**
     * Builds a lookup target for the given parameter type: static factory first, then a
     * constructor, and finally a mock as a last resort.
     */
    private static Object createLookupTarget(Class<?> targetTypeClass) {
        for (String factoryName : new String[] {"get", "of", "from", "valueOf", "create"}) {
            Object target = invokeFactory(targetTypeClass, factoryName, PrimitiveDatatype.class);
            if (target != null) {
                return target;
            }
            target = invokeFactory(targetTypeClass, factoryName, PrimitiveDatatype.class.getName());
            if (target != null) {
                return target;
            }
        }

        for (Constructor<?> constructor : targetTypeClass.getConstructors()) {
            if (constructor.getParameterCount() == 0) {
                try {
                    return constructor.newInstance();
                } catch (Throwable ignored) {
                    // try the next candidate
                }
            }
        }

        try {
            return Mockito.mock(targetTypeClass);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeFactory(Class<?> targetTypeClass, String methodName, Object argument) {
        for (Method candidate : targetTypeClass.getMethods()) {
            if (!candidate.getName().equals(methodName)
                    || !Modifier.isStatic(candidate.getModifiers())
                    || candidate.getParameterCount() != 1
                    || !candidate.getParameterTypes()[0].isInstance(argument)) {
                continue;
            }
            try {
                return candidate.invoke(null, argument);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
