package com.franciszek.shop;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

@AnalyzeClasses(packages = "com.franciszek.shop", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule layers = onionArchitecture()
            .domainModels("..domain.model..", "..domain.event..")
            .domainServices("..domain.policy..")
            .applicationServices("..application..")
            .adapter("web", "..adapter.in.web..")
            .adapter("jpa", "..adapter.out.persistence.jpa..")
            .adapter("inmemory", "..adapter.out.persistence.inmemory..")
            .adapter("events", "..adapter.out.events..")
            .ignoreDependency(resideInAPackage("..configuration.."), alwaysTrue())
            .withOptionalLayers(true);

    @ArchTest
    static final ArchRule coreIsFrameworkFree = noClasses()
            .that()
            .resideInAnyPackage("..domain..", "..application..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("org.springframework..", "jakarta..");

    @ArchTest
    static final ArchRule controllersUseOnlyInputPorts = noClasses()
            .that()
            .resideInAPackage("..adapter.in..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..application.service..", "..application.port.out..");
}
