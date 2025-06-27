// ===== structures ===============================================================================

Logical: FhlintstoneLogicalSubModel
Id: fhlintstone-logical-submodel
Parent: Element
Title: "A Sub-Structure of a Logical Model"
Description: "A Sub-Structure to be included in a Logical Model"
* ^url = "http://fhlintstone.de/test/pkg0024/test-logical-submodel"
* FieldNine 0..* string "any number of strings"
* FieldTen 0..1 date "an optional date"

Logical: FhlintstoneLogicalModel
Id: fhlintstone-logical-model
Parent: Element
Title: "A Logical Model"
Description: "A Logical Model For Testing With Some Fields"
* ^url = "http://fhlintstone.de/test/pkg0024/test-logical-model"
* FieldOne 0..* string "any number of strings"
* FieldTwo 0..1 date "an optional date"
* FieldThree 1..* integer "one or multiple integers"
* FieldFour 1..1 boolean "exactly one boolean"
* FieldFive 0..1 BackboneElement "an optional structure"
  * FieldSix 0..1 date "with an an optional date"
  * FieldSeven 0..* string "and any number of strings"
* FieldEight 0..* FhlintstoneLogicalSubModel "with complex sub-structure"

// ===== instances ================================================================================

// Fhlintstone is (as of now) unable to serialize/deserialize logical model instances
// (see issue #153).
// For this reason, the instance is currently not in active use.

// Instance: FhlintstoneLogicalModel-Test01
// InstanceOf: FhlintstoneLogicalModel
// Description: "Completely filled Logical Model"
// * FieldOne[+] = "first string"
// * FieldOne[+] = "second string"
// * FieldTwo = 2024-01-02
// * FieldThree[+] = 1
// * FieldThree[+] = 2
// * FieldThree[+] = 4
// * FieldFour = true
// * FieldFive
//   * FieldSix = 2024-03-04
//   * FieldSeven[+] = "third string"
//   * FieldSeven[+] = "fourth string"
// * FieldEight[+]
//   * FieldNine[+] = "fifth string"
//   * FieldNine[+] = "sixth string"
//   * FieldTen = 2024-05-06
