Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with some simple extensions"
* ^url = "http://fhlintstone.org/test/pkg0010/test-patient"

* extension contains
    TestExtensionString  named stringExt  0..* and
    TestExtensionDate    named dateExt    0..1 and
    TestExtensionInteger named integerExt 1..* and
    TestExtensionBoolean named booleanExt 1..1

* extension[TestExtensionString]
  * ^definition = "The formal definition of the String Extension."
  * ^short = "Short: String"
  * ^comment = "A comment on a String Extension."

* extension[TestExtensionDate]
  * ^definition = "The formal definition of the Date Extension."
  * ^short = "Short: Date"
  * ^comment = "A comment on a Date Extension."

* extension[TestExtensionInteger]
  * ^definition = "The formal definition of the Integer Extension."
  * ^short = "Short: Integer"
  * ^comment = "A comment on a Integer Extension."

* extension[TestExtensionBoolean]
  * ^definition = "The formal definition of the Boolean Extension."
  * ^short = "Short: Boolean"
  * ^comment = "A comment on a Boolean Extension."
