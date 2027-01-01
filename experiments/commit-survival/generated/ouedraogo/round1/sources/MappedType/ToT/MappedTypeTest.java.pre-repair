package de.fhlintstone.accessors.implementations;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.MappedType;
import java.net.URI;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;

/**
 * Test suite for {@link MappedType}, the default {@link IMappedType} implementation.
 *
 * <p>The class is an immutable value object that is created exclusively through the
 * Lombok generated builder ({@code @Builder(setterPrefix = "with")}). Every property is an
 * {@link Optional} that defaults to {@code Optional.empty()} through {@code @Builder.Default},
 * so the interesting behaviour is:
 * <ul>
 *   <li>defaults are empty (and never {@code null} Optionals),</li>
 *   <li>each getter returns exactly what was supplied,</li>
 *   <li>{@link MappedType#getType()} prefers the preferred type and falls back to the
 *       framework type,</li>
 *   <li>{@code @EqualsAndHashCode} takes all six properties into account.</li>
 * </ul>
 */
public class MappedTypeTest {

    private static final String PROFILE = "https://fhlintstone.de/StructureDefinition/Patient";
    private static final String TYPE_CODE = "Patient";

    private static final URI PROFILE_URI =
            URI.create("https://fhlintstone.de/StructureDefinition/Patient");
    private static final URI TYPE_CODE_URI =
            URI.create("http://hl7.org/fhir/R4/types.html#Patient");

    private static final TypeName STRING_TYPE = TypeName.get(String.class);
    private static final TypeName URI_TYPE = TypeName.get(URI.class);

    // ------------------------------------------------------------------
    // Builder defaults
    // ------------------------------------------------------------------

    @Test
    public void builderWithoutArgumentsYieldsEmptyOptionalsForEveryProperty() {
        MappedType mappedType = MappedType.builder().build();

        // never a null Optional, always an empty one
        assertNotNull(mappedType.getProfile());
        assertNotNull(mappedType.getProfileURI());
        assertNotNull(mappedType.getTypeCode());
        assertNotNull(mappedType.getTypeCodeURI());
        assertNotNull(mappedType.getPreferredType());
        assertNotNull(mappedType.getFrameworkType());

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());

        assertFalse(mappedType.getProfile().isPresent());
        assertFalse(mappedType.getType().isPresent());
    }

    @Test
    public void builderStoresExactlyTheOptionalsThatWereSupplied() {
        Optional<String> profile = Optional.of(PROFILE);
        Optional<URI> profileUri = Optional.of(PROFILE_URI);
        Optional<String> typeCode = Optional.of(TYPE_CODE);
        Optional<URI> typeCodeUri = Optional.of(TYPE_CODE_URI);
        Optional<TypeName> preferredType = Optional.of(STRING_TYPE);
        Optional<TypeName> frameworkType = Optional.of(URI_TYPE);

        MappedType mappedType = MappedType.builder()
                .withProfile(profile)
                .withProfileURI(profileUri)
                .withTypeCode(typeCode)
                .withTypeCodeURI(typeCodeUri)
                .withPreferredType(preferredType)
                .withFrameworkType(frameworkType)
                .build();

        assertSame(profile, mappedType.getProfile());
        assertSame(profileUri, mappedType.getProfileURI());
        assertSame(typeCode, mappedType.getTypeCode());
        assertSame(typeCodeUri, mappedType.getTypeCodeURI());
        assertSame(preferredType, mappedType.getPreferredType());
        assertSame(frameworkType, mappedType.getFrameworkType());
    }

    @Test
    public void builderAppliesTheLastValueSetForAProperty() {
        MappedType mappedType = MappedType.builder()
                .withTypeCode(Optional.of("Patient"))
                .withTypeCode(Optional.<String>empty())
                .build();

        assertFalse(mappedType.getTypeCode().isPresent());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
    }

    // ------------------------------------------------------------------
    // Simple property accessors
    // ------------------------------------------------------------------

    @Test
    public void getProfileReturnsTheConfiguredProfile() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .build();

        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.of(PROFILE)));
        assertThat(mappedType.getProfile(), Matchers.is(Matchers.equalTo(Optional.of(PROFILE))));

        // untouched properties keep their builder default
        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.<URI>empty()));
        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void getProfileURIReturnsTheConfiguredUri() {
        MappedType mappedType = MappedType.builder()
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        assertThat(mappedType.getProfileURI(), Matchers.equalTo(Optional.of(PROFILE_URI)));
        // guards against a getter that would return the wrong URI property
        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(TYPE_CODE_URI)));
        assertNotEquals(mappedType.getProfileURI(), mappedType.getTypeCodeURI());
    }

    @Test
    public void getTypeCodeReturnsTheConfiguredTypeCode() {
        MappedType mappedType = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .build();

        assertThat(mappedType.getTypeCode(), Matchers.equalTo(Optional.of(TYPE_CODE)));
        assertThat(mappedType.getProfile(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void getTypeCodeURIReturnsTheConfiguredUri() {
        MappedType mappedType = MappedType.builder()
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        assertThat(mappedType.getTypeCodeURI(), Matchers.equalTo(Optional.of(TYPE_CODE_URI)));
        assertFalse(mappedType.getProfileURI().isPresent());
    }

    @Test
    public void getPreferredTypeReturnsTheConfiguredTypeName() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(STRING_TYPE))
                .build();

        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.of(STRING_TYPE)));
        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.<TypeName>empty()));
    }

    @Test
    public void getFrameworkTypeReturnsTheConfiguredTypeName() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(URI_TYPE))
                .build();

        assertThat(mappedType.getFrameworkType(), Matchers.equalTo(Optional.of(URI_TYPE)));
        assertThat(mappedType.getPreferredType(), Matchers.equalTo(Optional.<TypeName>empty()));
        // the two TypeName flavours are distinguishable
        assertNotEquals(STRING_TYPE, URI_TYPE);
    }

    // ------------------------------------------------------------------
    // getType() - the only derived property
    // ------------------------------------------------------------------

    @Test
    public void getTypePrefersThePreferredTypeOverTheFrameworkType() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(STRING_TYPE))
                .withFrameworkType(Optional.of(URI_TYPE))
                .build();

        assertThat(mappedType.getType(), Matchers.equalTo(Optional.of(STRING_TYPE)));
        assertSame(mappedType.getPreferredType(), mappedType.getType());
    }

    @Test
    public void getTypeFallsBackToTheFrameworkTypeWhenNoPreferredTypeIsSet() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(URI_TYPE))
                .build();

        assertThat(mappedType.getType(), Matchers.equalTo(Optional.of(URI_TYPE)));
        assertSame(mappedType.getFrameworkType(), mappedType.getType());
        assertFalse(mappedType.getPreferredType().isPresent());
    }

    @Test
    public void getTypeIsEmptyWhenNeitherPreferredNorFrameworkTypeIsSet() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.<TypeName>empty())
                .withFrameworkType(Optional.<TypeName>empty())
                .build();

        // no exception is thrown, an empty Optional is returned instead
        assertNotNull(mappedType.getType());
        assertFalse(mappedType.getType().isPresent());
        assertEquals(Optional.empty(), mappedType.getType());
    }

    @Test
    public void getTypeIgnoresAllPropertiesThatAreNotTypeRelated() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        assertFalse(mappedType.getType().isPresent());
        assertEquals(Optional.empty(), mappedType.getType());
    }

    // ------------------------------------------------------------------
    // equals / hashCode
    // ------------------------------------------------------------------

    @Test
    public void equalInstancesAreEqualAndShareTheSameHashCode() {
        MappedType first = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .withFrameworkType(Optional.of(URI_TYPE))
                .build();
        MappedType second = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .withFrameworkType(Optional.of(URI_TYPE))
                .build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void instancesDifferingInASinglePropertyAreNotEqual() {
        MappedType base = MappedType.builder().build();

        assertNotEquals(base, MappedType.builder().withProfile(Optional.of(PROFILE)).build());
        assertNotEquals(base, MappedType.builder().withProfileURI(Optional.of(PROFILE_URI)).build());
        assertNotEquals(base, MappedType.builder().withTypeCode(Optional.of(TYPE_CODE)).build());
        assertNotEquals(base,
                MappedType.builder().withTypeCodeURI(Optional.of(TYPE_CODE_URI)).build());
        assertNotEquals(base, MappedType.builder().withPreferredType(Optional.of(STRING_TYPE)).build());
        assertNotEquals(base, MappedType.builder().withFrameworkType(Optional.of(URI_TYPE)).build());

        // ... and the same holds the other way round
        assertNotEquals(MappedType.builder().withFrameworkType(Optional.of(URI_TYPE)).build(), base);
    }

    @Test
    public void equalsIsReflexiveAndRejectsForeignObjects() {
        MappedType mappedType = MappedType.builder().build();

        assertTrue(mappedType.equals(mappedType));
        assertTrue(mappedType.equals(MappedType.builder().build()));
        assertFalse(mappedType.equals(null));
        assertNotEquals(mappedType, PROFILE);
        assertNotEquals(mappedType, Optional.empty());
    }

    // ------------------------------------------------------------------
    // Interface contract
    // ------------------------------------------------------------------

    @Test
    public void mappedTypeSatisfiesTheMappedTypeContract() {
        IMappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withFrameworkType(Optional.of(TypeName.get(URI.class)))
                .build();

        assertEquals(Optional.of(PROFILE), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertFalse(mappedType.getPreferredType().isPresent());
        assertThat(mappedType.getFrameworkType(),
                Matchers.equalTo(Optional.of(TypeName.get(URI.class))));
        assertThat(mappedType.getType(),
                Matchers.equalTo(Optional.of(TypeName.get(URI.class))));
    }
}
