Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with some complex extensions"
* ^url = "http://the.name.space/fhlintstone/test/pkg0011/test-patient"

* extension contains
    TestSingleExtension   named singleExt   0..1 and
    TestMultipleExtension named multipleExt 0..*
