package io.github.nitbravoa92.stockpilot;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "io.github.nitbravoa92.stockpilot")
class CatalogBoundariesTest {

    @ArchTest
    void rejectCatalogDependenceOnSaleOrInvoice(JavaClasses classes) {
        noClasses()
                .that().resideInAPackage("..catalog..")
                .should().dependOnClassesThat().resideInAnyPackage("..sale..", "..invoice..")
                .check(classes);
    }

    @ArchTest
    void rejectSaleDependenceOnInvoice(JavaClasses classes) {
        noClasses()
                .that().resideInAPackage("..sale..")
                .should().dependOnClassesThat().resideInAPackage("..invoice..")
                .check(classes);
    }
}
