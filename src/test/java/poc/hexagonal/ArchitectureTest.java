package poc.hexagonal;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Transforma a regra de dependência do hexágono (.cursor/rules/hexagonal-architecture.mdc)
 * em teste: se alguém quebrar a fronteira, o build quebra.
 */
@AnalyzeClasses(packages = "poc.hexagonal", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule coreDoesNotDependOnFrameworksOrAdapters =
      noClasses().that().resideInAPackage("poc.hexagonal.core..")
                 .should().dependOnClassesThat().resideInAnyPackage(
                     "org.springframework..",
                     "jakarta..",
                     "org.hibernate..",
                     "feign..",
                     "..adapters..",
                     "..infrastructure..")
                 .because("o núcleo só conhece o JDK e as próprias portas");

  @ArchTest
  static final ArchRule domainDoesNotDependOnApplication =
      noClasses().that().resideInAPackage("poc.hexagonal.core.domains.*.domain..")
                 .should().dependOnClassesThat().resideInAPackage("poc.hexagonal.core.domains.*.application..")
                 .because("em cada contexto (customer, sales...), o modelo não sabe quem o orquestra");

  @ArchTest
  static final ArchRule drivingAdaptersDoNotTalkToDrivenAdapters =
      noClasses().that().resideInAPackage("..adapters.in..")
                 .should().dependOnClassesThat().resideInAPackage("..adapters.out..")
                 .because("entrada e saída só se encontram através do núcleo");
}
