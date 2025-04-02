Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient (first level of derivation)"
* ^url = "http://fhlintstone.org/test/pkg0016/test-patient"

Profile: TestSubPatient
Id: test-sub-patient
Parent: TestPatient
Title: "Test Sub-Patient"
Description: "Test Sub-Patient (second level of derivation)"
* ^url = "http://fhlintstone.org/test/pkg0016/test-sub-patient"

