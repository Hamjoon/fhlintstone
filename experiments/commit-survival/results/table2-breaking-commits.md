# Table 2. Breaking and recovering commits

Broken: methods that passed at the previous evaluated commit and do not pass here, with their failure kinds. Recovered: methods that did not pass at the previous evaluated commit and pass here.

| Index | Dev broken | Dev recovered | Ouédraogo broken | Ouédraogo recovered | KTester broken | KTester recovered | TestPilot broken | TestPilot recovered |
|---:|---|---:|---|---:|---|---:|---|---:|
| 1 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 1 (fail: 1) | 0 |
| 4 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 5 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 7 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 1 |
| 8 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 9 | 38 (compile-fail: 38) | 0 | 13 (compile-fail: 13) | 0 | 9 (compile-fail: 8, fail: 1) | 0 | 6 (compile-fail: 6) | 0 |
| 10 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 11 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 12 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 1 | 0 | 0 |
| 13 | 0 | 0 | 52 (compile-fail: 52) | 0 | 21 (compile-fail: 21) | 1 | 5 (compile-fail: 1, fail: 4) | 0 |
| 15 | 10 (compile-fail: 10) | 0 | 36 (compile-fail: 36) | 0 | 0 | 1 | 0 | 0 |
| 17 | 0 | 0 | 59 (compile-fail: 59) | 0 | 0 | 1 | 3 (compile-fail: 2, fail: 1) | 0 |
| 18 | 0 | 0 | 65 (compile-fail: 65) | 0 | 0 | 0 | 0 | 2 |
| 19 | 3 (compile-fail: 3) | 0 | 89 (compile-fail: 86, fail: 3) | 0 | 83 (compile-fail: 83) | 0 | 2 (compile-fail: 2) | 0 |
| 20 | 25 (compile-fail: 25) | 0 | 165 (compile-fail: 165) | 0 | 26 (compile-fail: 26) | 0 | 4 (compile-fail: 4) | 0 |
| 22 | 17 (compile-fail: 17) | 0 | 99 (compile-fail: 99) | 0 | 172 (compile-fail: 170, fail: 2) | 0 | 7 (compile-fail: 7) | 0 |
| 23 | 0 | 0 | 303 (compile-fail: 303) | 0 | 46 (compile-fail: 45, fail: 1) | 2 | 9 (compile-fail: 9) | 0 |
| 24 | 4 (compile-fail: 4) | 0 | 81 (compile-fail: 81) | 0 | 67 (compile-fail: 66, fail: 1) | 1 | 11 (compile-fail: 10, fail: 1) | 0 |
| 25 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 |
| 26 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 |
| 27 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 28 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 29 | 4 (fail: 4) | 0 | 2 (fail: 2) | 0 | 60 (compile-fail: 25, fail: 35) | 2 | 0 | 0 |
| 30 | 0 | 0 | 0 | 0 | 121 (fail: 121) | 0 | 5 (fail: 5) | 0 |
| 31 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 |
| 32 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 34 | 0 | 0 | 1 (fail: 1) | 0 | 6 (compile-fail: 3, fail: 3) | 0 | 4 (compile-fail: 3, fail: 1) | 0 |
| 35 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 36 | 0 | 0 | 0 | 0 | 0 | 2 | 1 (fail: 1) | 4 |
| 37 | 0 | 0 | 5 (fail: 5) | 0 | 8 (fail: 8) | 0 | 1 (fail: 1) | 1 |
| 38 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 39 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 1 | 2 (fail: 2) | 0 |
| 42 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 1 |
| 43 | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| 46 | 0 | 0 | 24 (compile-fail: 24) | 0 | 0 | 0 | 0 | 0 |
| 47 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 48 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 49 | 3 (compile-fail: 3) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 55 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 57 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 59 | 1 (fail: 1) | 0 | 18 (compile-fail: 18) | 0 | 16 (compile-fail: 15, fail: 1) | 0 | 5 (compile-fail: 4, fail: 1) | 0 |
| 60 | 14 (fail: 14) | 0 | 0 | 0 | 39 (fail: 39) | 1 | 3 (fail: 3) | 1 |
| 67 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 68 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 1 | 0 | 0 |
| 69 | 6 (compile-fail: 6) | 0 | 14 (compile-fail: 14) | 0 | 75 (compile-fail: 75) | 0 | 13 (compile-fail: 13) | 0 |
| 73 | 0 | 0 | 0 | 0 | 8 (fail: 8) | 0 | 0 | 0 |
| 78 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 79 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
