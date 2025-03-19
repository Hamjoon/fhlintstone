package org.fhlintstone;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class FHIRArchitectureTest {

    @Test
    void classesNamedR4ShouldNotAccessR4BAndR5() {
        JavaClasses classes = new ClassFileImporter().importPackages("org.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching(".*R4")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r5.model", "org.hl7.fhir.r4b.model")
                .check(classes);
    }

    @Test
    void classesNamedR4BShouldNotAccessR4AndR5() {
        JavaClasses classes = new ClassFileImporter().importPackages("org.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching(".*R4B")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r5.model", "org.hl7.fhir.r4.model")
                .check(classes);
    }

    @Test
    void classesNamedR5ShouldNotAccessR4AndR4B() {
        JavaClasses classes = new ClassFileImporter().importPackages("org.fhlintstone");

        noClasses()
                .that()
                .haveNameMatching(".*R5")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("org.hl7.fhir.r4.model", "org.hl7.fhir.r4bd.model")
                .check(classes);
    }

}
