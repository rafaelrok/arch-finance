package org.archfinance.shared.test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

public final class HexagonalRules {
    private HexagonalRules() {}

    public static void check(String servicePackage) {
        var classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(servicePackage);
        noClasses().that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "dev.langchain4j..", "jakarta.persistence..",
                        "jakarta.servlet..", "com.fasterxml.jackson..", "tools.jackson..",
                        "io.modelcontextprotocol..", "..adapter..", "..config..").check(classes);
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("..application..").check(classes);
        noClasses().that().resideInAnyPackage("..application.port.in..", "..application.port.out..")
                .should().dependOnClassesThat().resideInAPackage("..application.service..").check(classes);
        noClasses().that().resideInAPackage("..adapter.in..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..adapter.out..", "..config..", "..application.port.out..", "..application.service..")
                .check(classes);
        noClasses().that().resideInAPackage("..adapter.out..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..adapter.in..", "..config..", "..application.port.in..", "..application.service..")
                .check(classes);
    }
}
