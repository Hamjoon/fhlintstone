package de.fhlintstone.accessors;

import java.net.URI;
import java.util.List;

import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Answers;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;

public class AccessorProvider_provideValueSetAccessor_4_STest {

    private static final URI VALUE_SET_URI =
            URI.create("http://example.org/fhir/ValueSet/blood-pressure");

    @Test
    public void testProvideValueSetAccessor() throws Exception {
        final AmbiguousResourceURIException ambiguity =
                new AmbiguousResourceURIException(VALUE_SET_URI);

        // The requested URI belongs to a value set that is contained in more than one
        // registered package, therefore the registry cannot decide which resource to use.
        // Every lookup of that URI is answered with the ambiguity signal, independently of
        // the concrete lookup method the registry exposes for a resource URI.
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if (looksUp(invocation.getArguments(), VALUE_SET_URI)) {
                    throw ambiguity;
                }
                return Answers.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        AccessorProvider provider = new AccessorProvider(contextProvider, packageRegistry);

        try {
            IValueSetAccessor accessor = provider.provideValueSetAccessor(VALUE_SET_URI);
            fail("provideValueSetAccessor(" + VALUE_SET_URI
                    + ") should not deliver an accessor for an ambiguous URI, but returned " + accessor);
        } catch (Exception e) {
            // The ambiguity of the URI has to be reported to the caller instead of being
            // hidden behind a wrong (or empty) value set accessor.
            assertTrue("The ambiguity of " + VALUE_SET_URI + " has to be reported to the caller, "
                            + "but the provider signalled " + e,
                    reportsAmbiguity(e, VALUE_SET_URI));
        }

        // The provider must look the URI up in the package registry and must not fall back to
        // another resource (e.g. a code system or a structure definition).
        List<Invocation> invocations = Mockito.mockingDetails(packageRegistry).getInvocations();
        assertFalse("The provider has to resolve " + VALUE_SET_URI + " in the package registry.",
                invocations.isEmpty());
        for (Invocation invocation : invocations) {
            assertTrue("The provider must not fall back to another resource, but it looked up "
                            + invocation.getMethod() + " instead of " + VALUE_SET_URI,
                    looksUp(invocation.getArguments(), VALUE_SET_URI));
        }
    }

    /** True if the given arguments address the requested resource URI. */
    private static boolean looksUp(Object[] arguments, URI uri) {
        if (arguments == null) {
            return false;
        }
        for (Object argument : arguments) {
            if (argument == null) {
                continue;
            }
            if (uri.equals(argument)) {
                return true;
            }
            String asString = argument.toString();
            if (asString.equals(uri.toString()) || asString.contains(uri.getPath())) {
                return true;
            }
        }
        return false;
    }

    /** True if the throwable (or one of its causes) reports the ambiguous resource URI. */
    private static boolean reportsAmbiguity(Throwable throwable, URI uri) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof AmbiguousResourceURIException) {
                return true;
            }
            String message = current.getMessage();
            if (message != null && message.contains(uri.toString())) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }
}
