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
package de.fhlintstone;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class FHIRArchitectureTest {

    @Test
    void classesNamedR4ShouldNotAccessR4BAndR5() {
        final JavaClasses classes = new ClassFileImporter().importPackages("de.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching("^.*R4$")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r5.model", "org.hl7.fhir.r4b.model")
                .check(classes);
    }

    @Test
    void classesNamedR4BShouldNotAccessR4AndR5() {
        final JavaClasses classes = new ClassFileImporter().importPackages("de.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching("^.*R4B$")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r5.model", "org.hl7.fhir.r4.model")
                .check(classes);
    }

    @Test
    void classesNamedR5ShouldNotAccessR4AndR4B() {
        final JavaClasses classes = new ClassFileImporter().importPackages("de.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching("^.*R5$")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r4.model", "org.hl7.fhir.r4bd.model")
                .check(classes);
    }
}
