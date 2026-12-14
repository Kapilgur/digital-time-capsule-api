package com.kapil.timecapsule;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ThreeTierArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("com.kapil.timecapsule");

    @Test
    void presentationTierMustNotAccessDataTierDirectly() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..presentation..")
                .should().dependOnClassesThat().resideInAPackage("..data..");
        rule.check(classes);
    }

    @Test
    void dataTierMustNotDependOnBusinessOrPresentationTiers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..data..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..business..", "..presentation..");
        rule.check(classes);
    }

    @Test
    void controllersMustUseBusinessContractsNotImplementations() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..presentation.controller..")
                .should().dependOnClassesThat().resideInAPackage("..business.service.impl..");
        rule.check(classes);
    }
}
