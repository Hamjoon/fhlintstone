Instance: Patient01
InstanceOf: SpecializedPatient
Title: "Demo Patient 01"
Usage: #example
Description: "Demo Patient"

* id = "3ca1884d-d3f0-495d-8ac6-87c71f8fff7e"

* identifier
  * use    = #official
  * system = "http://fhir.de/sid/gkv/kvid-10"
  * value  = "T024791905"

* active = true

* name 
  * use    = #official
  * text   = "Diplo Docus"
  * family = "Docus"
  * given  = "Diplo"

* telecom[phone].value = "+491631737743" // https://digitalcourage.de/frank-geht-ran

* birthDate = 1980-07-06

* deceasedBoolean = false

* address
  * line[0]                                    = "1 Stone Road"
  * line[=].extension[street].valueString      = "Stone Road"
  * line[=].extension[houseNumber].valueString = "1"
  * line[+]                                    = "Lower Cave"
  * city       = "Lost Place"
  * postalCode = "973156"
  * country    = "Land Before Our Time"
  
* communication[preferred].language = #en-NZ

* extension[phonetic].valueString = #S

* extension[color]
  * extension[basicColor].valueCoding.code = #Lime
  * extension[fullColor].valueCoding.code  = #Lime_Green
  * extension[colorAbsent].valueBoolean    = false
  * extension[validity].valuePeriod.start  = 1979-01-01
  * extension[validity].valuePeriod.end    = 2034-12-31
