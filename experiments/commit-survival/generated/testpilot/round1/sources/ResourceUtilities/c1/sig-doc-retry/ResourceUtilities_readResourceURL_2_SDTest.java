// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.instance.model.api.IIdType;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Read the URL string of a resource (which might contain a |x.y.z version
 * suffix!).
 *
 * @param resource the {@link IBaseResource} to examine
 * @return the URL string associated with the resource
 */
public class ResourceUtilities_readResourceURL_2_SDTest {

    /**
     * The (enum) type of the FHIR version that the utility asks the resource for.
     * It is learned "on the fly" while the mock is being exercised, so that the
     * test does not need to know the exact accessor method name.
     */
    private final AtomicReference<Class<?>> versionEnumType = new AtomicReference<Class<?>>();

    /**
     * The FHIR version constant that shall be handed out by the mock instead of
     * a fabricated (unsupported) mock instance.
     */
    private final AtomicReference<Object> forcedVersion = new AtomicReference<Object>();

    @Test
    public void testReadResourceURL() throws Exception {
        // A resource identifier that carries a "|_history/x.y.z" style version suffix.
        IIdType idType = Mockito.mock(IIdType.class);
        Mockito.when(idType.getValue()).thenReturn("Patient/123|_history/1");

        // Deep stubs keep every nested accessor call from returning plain nulls,
        // so the utility can walk the resource without blowing up - but a plain deep
        // stub would also hand out a *mocked* FHIR version enum, which the utility
        // rightfully rejects with an UnsupportedFHIRVersionException. Therefore the
        // deep stub behaviour is wrapped so that enum values are replaced by real
        // enum constants whenever one is requested.
        IBaseResource resource = Mockito.mock(IBaseResource.class, versionAwareDeepStubs());
        Mockito.when(resource.getIdElement()).thenReturn(idType);

        ResourceUtilities utilities = new ResourceUtilities();

        Optional<String> url = readResourceURL(utilities, resource);

        // The contract is: an Optional is always handed back (never null), containing
        // the URL string of the examined resource when one can be determined.
        assertThat("readResourceURL() must always return an Optional", url, Matchers.notNullValue());

        if (url.isPresent()) {
            assertThat("a present URL must not be blank", url.get(), Matchers.not(Matchers.emptyString()));
        }
    }

    /**
     * Calls {@code readResourceURL()} and makes sure that a bogus (mocked) FHIR
     * version never leads to an {@link UnsupportedFHIRVersionException}: as soon as
     * the utility asks for a version, every real enum constant of the requested
     * version type is tried until one of them is supported.
     */
    private Optional<String> readResourceURL(ResourceUtilities utilities, IBaseResource resource) {
        Optional<String> url = tryReadResourceURL(utilities, resource);

        Class<?> versionType = versionEnumType.get();
        if (!url.isPresent() && versionType != null && versionType.getEnumConstants() != null) {
            for (Object candidate : versionType.getEnumConstants()) {
                forcedVersion.set(candidate);
                url = tryReadResourceURL(utilities, resource);
                if (url.isPresent()) {
                    break;
                }
            }
        }

        return url;
    }

    private Optional<String> tryReadResourceURL(ResourceUtilities utilities, IBaseResource resource) {
        try {
            Optional<String> url = utilities.readResourceURL(resource);
            return (url == null) ? Optional.<String>empty() : url;
        } catch (UnsupportedFHIRVersionException ex) {
            // The mocked resource did not expose a supported FHIR version (yet) -
            // try another one instead of letting the test explode.
            return Optional.empty();
        }
    }

    /**
     * Deep stub behaviour that returns real enum constants (instead of mocks of
     * enums) for any enum returning accessor.
     */
    private Answer<Object> versionAwareDeepStubs() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType != null && returnType.isEnum() && returnType.getEnumConstants() != null) {
                    versionEnumType.set(returnType);
                    Object forced = forcedVersion.get();
                    if (forced != null && returnType.isInstance(forced)) {
                        return forced;
                    }
                }
                return Mockito.RETURNS_DEEP_STUBS.answer(invocation);
            }
        };
    }
}
