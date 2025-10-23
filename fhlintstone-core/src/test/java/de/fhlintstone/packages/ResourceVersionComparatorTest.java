/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.packages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
class ResourceVersionComparatorTest {

    @ParameterizedTest
    @CsvSource(
            value = {
                "1.0.0,2.0.0",
                "1.9.0,1.10.0",
                "1.0.0-alpha1,1.0.0",
                "1.0.0.1,1.0.1.0",
                "(none),0.1.0-alpha1",
                "2024-12-12,2025-01-05",
                "20241212,20250105",
                "1.0.0-alpha1,1.0.0-rc1",
                "1.08,1.10"
            },
            nullValues = {"(none)"})
    void testCompareDifferent(String lowerVersion, String higherVersion) throws URISyntaxException {
        final PackageRegistry.ResourceInformation resource1 = createResourceInformationWithVersion(lowerVersion);
        final PackageRegistry.ResourceInformation resource2 = createResourceInformationWithVersion(higherVersion);
        assertThat(PackageRegistry.ResourceVersionComparator.compare(resource1, resource2))
                .isNegative();
        assertThat(PackageRegistry.ResourceVersionComparator.compare(resource2, resource1))
                .isPositive();
    }

    @ParameterizedTest
    @CsvSource(
            value = {"1.0.0,1.0.0", "20241212,20241212", "(none),(none)"},
            nullValues = {"(none)"})
    void testCompareEqual(String version1, String version2) throws URISyntaxException {
        final PackageRegistry.ResourceInformation resource1 = createResourceInformationWithVersion(version1);
        final PackageRegistry.ResourceInformation resource2 = createResourceInformationWithVersion(version2);
        assertThat(PackageRegistry.ResourceVersionComparator.compare(resource1, resource2))
                .isZero();
    }

    PackageRegistry.ResourceInformation createResourceInformationWithVersion(String version) throws URISyntaxException {
        return new PackageRegistry.ResourceInformation(
                FhirResourceType.STRUCTURE_DEFINITION,
                new URI("http://foo.com/bar"),
                version != null ? Optional.of(version) : Optional.empty(),
                mock(FhirPackage.class),
                mock(IBaseResource.class));
    }
}
