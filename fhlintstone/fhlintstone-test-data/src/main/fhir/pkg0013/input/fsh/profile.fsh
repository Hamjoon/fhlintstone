Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with sliced name"
* ^url = "http://the.name.space/fhlintstone/test/pkg0013/test-patient"

* name 
  * ^slicing.discriminator.type = #value
  * ^slicing.discriminator.path = "use"
  * ^slicing.rules = #open

* name contains
    OfficialName 0..1 and
    MaidenName 0..1 and
    Pseudonym 0..1

* name[OfficialName].use = #official
* name[OfficialName].family 1..1 MS
* name[OfficialName].given 1..1 MS

* name[MaidenName].use = #maiden
* name[MaidenName].family 1..1 MS
* name[MaidenName].given 0..0

* name[Pseudonym].use = #anonymous
* name[MaidenName].period 1..1
