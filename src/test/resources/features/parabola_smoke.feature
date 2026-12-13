@faq @quotes
Feature: Parabola FAQ ve Sitatlar modullari

  @faq @smoke
  Scenario: FAQ modulunun yoxlanilmasi
    Given FAQ modulu hazirdir
    Then FAQ neticesi ugurlu olur

  @quotes @smoke
  Scenario: Sitatlar modulunun yoxlanilmasi
    Given Sitatlar modulu hazirdir
    Then Sitatlar neticesi ugurlu olur