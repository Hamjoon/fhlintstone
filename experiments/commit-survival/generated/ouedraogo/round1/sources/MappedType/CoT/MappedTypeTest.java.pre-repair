/*
 * Unit tests for MappedType
 */
package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for the default {@link IMappedType} implementation {@link MappedType}.
 */
public class MappedTypeTest {

    private static final String PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/Patient";
    private static final String OTHER_PROFILE_URL = "http://hl7.org/fhir/StructureDefinition/Observation";
    private static final String TYPE_CODE = "Patient";
    private static final String OTHER_TYPE_CODE = "Observation";

    private static final URI PROFILE_URI = URI.create(PROFILE_URL);
    private static final URI TYPE_CODE_URI = URI.create("http://hl7.org/fhir/ValueSet/resource-types#Patient");

    private static final TypeName PREFERRED_TYPE_NAME = TypeName.get(String.class);
    private static final TypeName FRAMEWORK_TYPE_NAME = TypeName.get(Integer.class);

    private static MappedType.MappedTypeBuilder fullyPopulated() {
        return MappedType.builder()
                .withProfile(Optional.of(PROFILE_URL))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(PREFERRED_TYPE_NAME))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME));
    }

    // ------------------------------------------------------------------
    // Basic functionality of the generated builder / getters
    // ------------------------------------------------------------------

    @Test
    public void defaultBuilderLeavesEveryOptionalEmpty() {
        MappedType mappedType = MappedType.builder().build();

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
    }

    @Test
    public void gettersNeverReturnNullForADefaultInstance() {
        MappedType mappedType = MappedType.builder().build();

        assertNotNull(mappedType.getProfile());
        assertNotNull(mappedType.getProfileURI());
        assertNotNull(mappedType.getTypeCode());
        assertNotNull(mappedType.getTypeCodeURI());
        assertNotNull(mappedType.getPreferredType());
        assertNotNull(mappedType.getFrameworkType());
        assertNotNull(mappedType.getType());
    }

    @Test
    public void getProfileReturnsConfiguredProfile() {
        MappedType mappedType = MappedType.builder().withProfile(Optional.of(PROFILE_URL)).build();

        assertEquals(Optional.of(PROFILE_URL), mappedType.getProfile());
        assertTrue(mappedType.getProfile().isPresent());
        assertEquals(PROFILE_URL, mappedType.getProfile().get());
    }

    @Test
    public void getProfileURIReturnsConfiguredUri() {
        MappedType mappedType = MappedType.builder().withProfileURI(Optional.of(PROFILE_URI)).build();

        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(PROFILE_URI, mappedType.getProfileURI().get());
    }

    @Test
    public void getTypeCodeReturnsConfiguredTypeCode() {
        MappedType mappedType = MappedType.builder().withTypeCode(Optional.of(TYPE_CODE)).build();

        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(TYPE_CODE, mappedType.getTypeCode().get());
    }

    @Test
    public void getTypeCodeURIReturnsConfiguredUri() {
        MappedType mappedType = MappedType.builder().withTypeCodeURI(Optional.of(TYPE_CODE_URI)).build();

        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(TYPE_CODE_URI, mappedType.getTypeCodeURI().get());
    }

    @Test
    public void getPreferredTypeReturnsConfiguredTypeName() {
        MappedType mappedType = MappedType.builder().withPreferredType(Optional.of(PREFERRED_TYPE_NAME)).build();

        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getPreferredType());
        assertSame(PREFERRED_TYPE_NAME, mappedType.getPreferredType().get());
    }

    @Test
    public void getFrameworkTypeReturnsConfiguredTypeName() {
        MappedType mappedType = MappedType.builder().withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME)).build();

        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getFrameworkType());
        assertSame(FRAMEWORK_TYPE_NAME, mappedType.getFrameworkType().get());
    }

    @Test
    public void fullyPopulatedMappedTypeExposesEveryValueIndependently() {
        MappedType mappedType = fullyPopulated().build();

        assertEquals(Optional.of(PROFILE_URL), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getPreferredType());
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getFrameworkType());
    }

    @Test
    public void mappedTypeIsUsableThroughItsInterface() {
        IMappedType mappedType = fullyPopulated().build();

        assertTrue(mappedType instanceof MappedType);
        assertEquals(Optional.of(PROFILE_URL), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getPreferredType());
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getFrameworkType());
        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getType());
    }

    // ------------------------------------------------------------------
    // getType() resolution rules
    // ------------------------------------------------------------------

    @Test
    public void getTypeReturnsPreferredTypeWhenBothTypesArePresent() {
        MappedType mappedType = fullyPopulated().build();

        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getType());
        assertEquals(PREFERRED_TYPE_NAME, mappedType.getType().get());
        // the framework type must remain untouched
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getFrameworkType());
    }

    @Test
    public void getTypeFallsBackToFrameworkTypeWhenPreferredTypeIsEmpty() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();

        assertFalse(mappedType.getPreferredType().isPresent());
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getType());
    }

    @Test
    public void getTypeIsEmptyWhenNoTypeIsConfigured() {
        MappedType mappedType = MappedType.builder().build();

        Optional<TypeName> type = mappedType.getType();
        assertNotNull(type);
        assertFalse(type.isPresent());
        assertEquals(Optional.empty(), type);
    }

    @Test
    public void getTypePrefersPreferredTypeEvenWhenItIsTheSameInstanceAsFrameworkType() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(FRAMEWORK_TYPE_NAME))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();

        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getType());
        assertEquals(mappedType.getFrameworkType(), mappedType.getType());
    }

    @Test
    public void getTypeReusesTheStoredOptionalInstance() {
        MappedType mappedType = fullyPopulated().build();

        // getType() returns the field itself when the preferred type is present
        assertSame(mappedType.getPreferredType(), mappedType.getType());
    }

    @Test
    public void getTypeIsNotAffectedByProfileOrTypeCodeValues() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE_URL))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();

        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getType());
    }

    // ------------------------------------------------------------------
    // Builder semantics / immutability
    // ------------------------------------------------------------------

    @Test
    public void builderSettersOverwriteEarlierValues() {
        MappedType mappedType = MappedType.builder()
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCode(Optional.of(OTHER_TYPE_CODE))
                .build();

        assertEquals(Optional.of(OTHER_TYPE_CODE), mappedType.getTypeCode());
    }

    @Test
    public void builderCanResetAValueBackToEmpty() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE_URL))
                .withProfile(Optional.empty())
                .build();

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertFalse(mappedType.getProfile().isPresent());
    }

    @Test
    public void repeatedBuildsFromSameBuilderAreEqualAndIndependent() {
        MappedType.MappedTypeBuilder builder = fullyPopulated();

        MappedType first = builder.build();
        MappedType second = builder.withTypeCode(Optional.of(OTHER_TYPE_CODE)).build();

        assertEquals(fullyPopulated().build(), first);
        assertNotEquals(first, second);
        assertEquals(Optional.of(TYPE_CODE), first.getTypeCode());
        assertEquals(Optional.of(OTHER_TYPE_CODE), second.getTypeCode());
    }

    @Test
    public void unsetFieldsAndExplicitEmptyOptionalsAreEquivalent() {
        MappedType unset = MappedType.builder().build();
        MappedType explicit = MappedType.builder()
                .withProfile(Optional.empty())
                .withProfileURI(Optional.empty())
                .withTypeCode(Optional.empty())
                .withTypeCodeURI(Optional.empty())
                .withPreferredType(Optional.empty())
                .withFrameworkType(Optional.empty())
                .build();

        assertEquals(unset, explicit);
        assertEquals(explicit, unset);
        assertEquals(unset.hashCode(), explicit.hashCode());
        assertEquals(unset.getType(), explicit.getType());
    }

    // ------------------------------------------------------------------
    // equals / hashCode / toString
    // ------------------------------------------------------------------

    @Test
    public void equalInstancesShareAHashCode() {
        MappedType first = fullyPopulated().build();
        MappedType second = fullyPopulated().build();

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void equalsIsReflexiveAndTransitive() {
        MappedType first = fullyPopulated().build();
        MappedType second = fullyPopulated().build();
        MappedType third = fullyPopulated().build();

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(first, third);
    }

    @Test
    public void isNotEqualToNull() {
        assertNotEquals(null, fullyPopulated().build());
    }

    @Test
    public void isNotEqualToAnObjectOfAnotherType() {
        assertNotEquals(fullyPopulated().build(), new Object());
        assertFalse(fullyPopulated().build().equals(new Object()));
    }

    @Test
    public void equalityIsSensitiveToProfile() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withProfile(Optional.of(OTHER_PROFILE_URL)).build());
        assertNotEquals(base, fullyPopulated().withProfile(Optional.empty()).build());
    }

    @Test
    public void equalityIsSensitiveToProfileURI() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withProfileURI(Optional.empty()).build());
        assertNotEquals(base, fullyPopulated().withProfileURI(Optional.of(TYPE_CODE_URI)).build());
    }

    @Test
    public void equalityIsSensitiveToTypeCode() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withTypeCode(Optional.of(OTHER_TYPE_CODE)).build());
        assertNotEquals(base, fullyPopulated().withTypeCode(Optional.empty()).build());
    }

    @Test
    public void equalityIsSensitiveToTypeCodeURI() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withTypeCodeURI(Optional.empty()).build());
        assertNotEquals(base, fullyPopulated().withTypeCodeURI(Optional.of(PROFILE_URI)).build());
    }

    @Test
    public void equalityIsSensitiveToPreferredType() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withPreferredType(Optional.of(FRAMEWORK_TYPE_NAME)).build());
        assertNotEquals(base, fullyPopulated().withPreferredType(Optional.empty()).build());
    }

    @Test
    public void equalityIsSensitiveToFrameworkType() {
        MappedType base = fullyPopulated().build();

        assertNotEquals(base, fullyPopulated().withFrameworkType(Optional.of(PREFERRED_TYPE_NAME)).build());
        assertNotEquals(base, fullyPopulated().withFrameworkType(Optional.empty()).build());
    }

    @Test
    public void urisAreComparedByValueNotByIdentity() {
        URI profileUriCopy = URI.create(PROFILE_URL);
        URI typeCodeUriCopy = URI.create("http://hl7.org/fhir/ValueSet/resource-types#Patient");

        assertEquals(PROFILE_URI, profileUriCopy);
        assertEquals(PROFILE_URI.hashCode(), profileUriCopy.hashCode());
        assertEquals(TYPE_CODE_URI, typeCodeUriCopy);

        MappedType rebuilt = MappedType.builder()
                .withProfile(Optional.of(PROFILE_URL))
                .withProfileURI(Optional.of(profileUriCopy))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(typeCodeUriCopy))
                .withPreferredType(Optional.of(PREFERRED_TYPE_NAME))
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();

        assertEquals(fullyPopulated().build(), rebuilt);
        assertEquals(fullyPopulated().build().hashCode(), rebuilt.hashCode());
    }

    @Test
    public void toStringIsReadableAndNamesTheType() {
        String representation = fullyPopulated().build().toString();

        assertNotNull(representation);
        assertTrue(representation.contains("MappedType"));
        assertTrue(representation.contains(TYPE_CODE));
    }

    // ------------------------------------------------------------------
    // Exception / null handling scenarios
    // ------------------------------------------------------------------

    @Test
    public void nullPushedIntoTheBuilderKeepsTheEqualityContract() {
        MappedType first = MappedType.builder().withPreferredType(null).build();
        MappedType second = MappedType.builder().withPreferredType(null).build();

        // either the null is stored verbatim or Lombok substitutes the @Builder.Default value
        assertTrue(first.getPreferredType() == null || !first.getPreferredType().isPresent());

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, fullyPopulated().build());
    }

    @Test
    public void getTypeEitherResolvesFrameworkTypeOrRaisesOnExplicitlyNullPreferredType() {
        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .withPreferredType(null)
                .build();

        if (mappedType.getPreferredType() == null) {
            // null is stored -> isPresent() on a null reference blows up
            try {
                mappedType.getType();
                fail("expected a NullPointerException for an explicitly null preferredType");
            } catch (NullPointerException expected) {
                assertNotNull(expected);
            }
        } else {
            // null was replaced by the default -> normal fallback semantics apply
            assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getType());
        }
    }

    @Test
    public void emptyOptionalFallbackStillWorksAfterAReset() {
        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(PREFERRED_TYPE_NAME))
                .withPreferredType(Optional.empty())
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();

        assertFalse(mappedType.getPreferredType().isPresent());
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), mappedType.getType());
    }

    @Test
    public void typeResolutionStaysStableAcrossRepeatedCalls() {
        MappedType mappedType = fullyPopulated().build();

        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getType());
        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getType());
        assertEquals(Optional.of(PREFERRED_TYPE_NAME), mappedType.getType());

        MappedType fallbackOnly = MappedType.builder()
                .withFrameworkType(Optional.of(FRAMEWORK_TYPE_NAME))
                .build();
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), fallbackOnly.getType());
        assertEquals(Optional.of(FRAMEWORK_TYPE_NAME), fallbackOnly.getType());
    }
}
