@regression
Feature: Parabola Sitat və FAQ modullarının hibrid BDD ssenariləri

  @smoke @quotes
  Scenario: Sitat validasiya qaydalarının yoxlanılması
    Given test mühiti və loglama sistemi başladılır
    When "Müəllif adı 200 simvoldan uzun olduqda" ssenarisi işlədilir
    Then nəticə "PASSED" kimi qeyd olunur ve log faylına yazılır

  @faq @validation
  Scenario Outline: FAQ sahələrinin uzunluq və boşluq validasiyası
    Given test mühiti və loglama sistemi başladılır
    When "<case_name>" ssenarisi işlədilir
    Then nəticə "PASSED" kimi qeyd olunur ve log faylına yazılır

    Examples:
      | case_name                             |
      | Sual və ya cavab yalnız boşluq olduqda |
      | Sual 600 simvoldan uzun olduqda       |