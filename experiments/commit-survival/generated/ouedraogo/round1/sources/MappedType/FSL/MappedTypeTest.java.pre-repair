package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link MappedType}.
 */
public class MappedTypeTest {

    private static final URI PROFILE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI TYPE_CODE_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/resource#1");

    private static final String PROFILE = "de.fhir.Patient";
    private static final String TYPE_CODE = "pa-1";

    private static TypeName mockTypeName() {
        return Mockito.mock(TypeName.class);
    }

    @Test
    public void testBuilderDefaultsAreEmptyOptionals() {
        MappedType mappedType = MappedType.builder().build();

        assertNotNull(mappedType);
        assertTrue(mappedType instanceof IMappedType);

        assertEquals(Optional.empty(), mappedType.getProfile());
        assertEquals(Optional.empty(), mappedType.getProfileURI());
        assertEquals(Optional.empty(), mappedType.getTypeCode());
        assertEquals(Optional.empty(), mappedType.getTypeCodeURI());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getType());

        assertTrue(mappedType.getProfile().isEmpty());
        assertTrue(mappedType.getProfileURI().isEmpty());
        assertTrue(mappedType.getTypeCode().isEmpty());
        assertTrue(mappedType.getTypeCodeURI().isEmpty());
        assertTrue(mappedType.getPreferredType().isEmpty());
        assertTrue(mappedType.getFrameworkType().isEmpty());
        assertTrue(mappedType.getType().isEmpty());
    }

    @Test
    public void testGettersReturnProvidedValues() {
        TypeName frameworkType = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(Optional.of(PROFILE), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(Optional.of(frameworkType), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getPreferredType());

        assertEquals(PROFILE, mappedType.getProfile().get());
        assertEquals(PROFILE_URI, mappedType.getProfileURI().get());
        assertEquals(TYPE_CODE, mappedType.getTypeCode().get());
        assertEquals(TYPE_CODE_URI, mappedType.getTypeCodeURI().get());
        assertSame(frameworkType, mappedType.getFrameworkType().get());
    }

    @Test
    public void testGettersReturnTheSameOptionalInstancesThatWereSupplied() {
        Optional<String> profile = Optional.of(PROFILE);
        Optional<URI> profileUri = Optional.of(PROFILE_URI);
        Optional<String> typeCode = Optional.of(TYPE_CODE);
        Optional<URI> typeCodeUri = Optional.of(TYPE_CODE_URI);

        MappedType mappedType = MappedType.builder()
                .withProfile(profile)
                .withProfileURI(profileUri)
                .withTypeCode(typeCode)
                .withTypeCodeURI(typeCodeUri)
                .build();

        assertSame(profile, mappedType.getProfile());
        assertSame(profileUri, mappedType.getProfileURI());
        assertSame(typeCode, mappedType.getTypeCode());
        assertSame(typeCodeUri, mappedType.getTypeCodeURI());
    }

    @Test
    public void testInterfaceAccessorsReturnSameValuesAsImplementation() {
        TypeName frameworkType = mockTypeName();

        IMappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(Optional.of(PROFILE), mappedType.getProfile());
        assertEquals(Optional.of(PROFILE_URI), mappedType.getProfileURI());
        assertEquals(Optional.of(TYPE_CODE), mappedType.getTypeCode());
        assertEquals(Optional.of(TYPE_CODE_URI), mappedType.getTypeCodeURI());
        assertEquals(Optional.of(frameworkType), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.of(frameworkType), mappedType.getType());
    }

    @Test
    public void testGetTypeReturnsPreferredTypeWhenPresent() {
        TypeName preferredType = mockTypeName();
        TypeName frameworkType = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(preferredType))
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertTrue(mappedType.getPreferredType().isPresent());
        assertTrue(mappedType.getFrameworkType().isPresent());
        assertEquals(Optional.of(preferredType), mappedType.getType());
        assertSame(preferredType, mappedType.getType().get());
        assertNotSame(frameworkType, mappedType.getType().get());
    }

    @Test
    public void testGetTypeReturnsPreferredTypeEvenWhenFrameworkTypeIsMissing() {
        TypeName preferredType = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.of(preferredType))
                .build();

        assertEquals(Optional.of(preferredType), mappedType.getType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
    }

    @Test
    public void testGetTypeFallsBackToFrameworkTypeWhenPreferredTypeIsMissing() {
        TypeName frameworkType = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withFrameworkType(Optional.of(frameworkType))
                .build();

        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.of(frameworkType), mappedType.getType());
        assertSame(frameworkType, mappedType.getType().get());
    }

    @Test
    public void testGetTypeIsEmptyWhenNoTypeIsConfigured() {
        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .build();

        assertEquals(Optional.empty(), mappedType.getType());
    }

    @Test
    public void testExplicitlyEmptyOptionalOverridesNothingAndStaysEmpty() {
        TypeName typeName = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withPreferredType(Optional.empty())
                .withFrameworkType(Optional.empty())
                .build();

        assertEquals(Optional.empty(), mappedType.getPreferredType());
        assertEquals(Optional.empty(), mappedType.getFrameworkType());
        assertEquals(Optional.empty(), mappedType.getType());
        assertFalseHasValue(mappedType);
    }

    private static void assertFalseHasValue(MappedType mappedType) {
        assertTrue(mappedType.getType().isEmpty());
    }

    @Test
    public void testRepeatedSetterUsesLastSuppliedValue() {
        TypeName first = mockTypeName();
        TypeName second = mockTypeName();

        MappedType mappedType = MappedType.builder()
                .withProfile(Optional.of("first"))
                .withProfile(Optional.of("second"))
                .withPreferredType(Optional.of(first))
                .withPreferredType(Optional.of(second))
                .build();

        assertEquals(Optional.of("second"), mappedType.getProfile());
        assertEquals(Optional.of(second), mappedType.getPreferredType());
        assertEquals(Optional.of(second), mappedType.getType());
    }

    @Test
    public void testEqualsAndHashCode() {
        TypeName typeName = mockTypeName();

        MappedType left = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(typeName))
                .withFrameworkType(Optional.of(typeName))
                .build();

        MappedType right = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of(TYPE_CODE))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(typeName))
                .withFrameworkType(Optional.of(typeName))
                .build();

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left, left);
        assertEquals(left.hashCode(), right.hashCode());

        MappedType other = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .withProfileURI(Optional.of(PROFILE_URI))
                .withTypeCode(Optional.of("other-type-code"))
                .withTypeCodeURI(Optional.of(TYPE_CODE_URI))
                .withPreferredType(Optional.of(typeName))
                .withFrameworkType(Optional.of(typeName))
                .build();

        assertNotEquals(left, other);
        assertNotEquals(other, left);
        assertNotEquals(left, MappedType.builder().build());
        assertNotEquals(left, null);
        assertNotEquals(left, "not a mapped type");

        MappedType emptyLeft = MappedType.builder().build();
        MappedType emptyRight = MappedType.builder().build();
        assertEquals(emptyLeft, emptyRight);
        assertEquals(emptyLeft.hashCode(), emptyRight.hashCode());
    }

    @Test
    public void testDifferentInstancesAreNotIdentical() {
        MappedType first = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .build();
        MappedType second = MappedType.builder()
                .withProfile(Optional.of(PROFILE))
                .build();

        assertNotSame(first, second);
        assertEquals(first, second);
    }
}
