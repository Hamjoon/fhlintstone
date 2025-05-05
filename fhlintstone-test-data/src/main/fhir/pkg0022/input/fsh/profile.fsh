Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with nested extensions"
* ^url = "http://fhlintstone.org/test/pkg0022/test-patient"
* extension contains
    LevelOneExtension named levelOne 0..*
* extension[LevelOneExtension]
  * ^definition = "The formal definition of the Level One Extension."
  * ^short = "Short: Level One"
  * ^comment = "A comment on the Level One Extension."
