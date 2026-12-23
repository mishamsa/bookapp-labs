package sumdu.edu.ua.arch;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.stereotype.Controller;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "sumdu.edu.ua", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule web_does_not_depend_on_persistence = noClasses()
            .that().resideInAPackage("..web..")
            .should().dependOnClassesThat().resideInAPackage("..persistence..");

    @ArchTest
    static final ArchRule core_does_not_depend_on_servlet_jpa_or_jdbc = noClasses()
            .that().resideInAPackage("..core..")
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.servlet..", "jakarta.persistence..", "java.sql..", "javax.sql..");

    @ArchTest
    static final ArchRule core_does_not_depend_on_other_modules = noClasses()
            .that().resideInAPackage("..core..")
            .should().dependOnClassesThat().resideInAnyPackage("..web..", "..persistence..");

    @ArchTest
    static final ArchRule controllers_live_only_in_web = classes()
            .that().areMetaAnnotatedWith(Controller.class)
            .should().resideInAPackage("..web..");

    @ArchTest
    static final ArchRule repositories_live_only_in_persistence = classes()
            .that().implement(CatalogRepositoryPort.class)
            .or().implement(CommentRepositoryPort.class)
            .should().resideInAPackage("..persistence..");

    @ArchTest
    static final ArchRule nobody_uses_jdbc_directly = noClasses()
            .should().dependOnClassesThat().resideInAnyPackage("java.sql..", "javax.sql..", "org.springframework.jdbc..");

    @ArchTest
    static final ArchRule core_constructors_are_public = constructors()
            .that().areDeclaredInClassesThat().resideInAPackage("..core..")
            .should().bePublic();
}
