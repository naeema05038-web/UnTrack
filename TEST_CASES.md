# Test Cases and Results: Admin & Academic module (Member 2)

The Student module test cases are in docs/student-module/TEST_CASES_STUDENT_MODULE.md.

Execution: IntelliJ IDEA > Run 'All Tests' (JUnit 5 + Mockito), 2026-12-01.
Reported result: **58 tests passed, 0 failed** (58 of 58).

Grade-related expectations (TC-GR-01, TC-RES-11) follow the standard 4.00 scale in `GradeScale.java` (A+ = 80-100 = 4.00, A = 75-79 = 3.75, ... F below 40). If the scale changes, update those tests.

| ID | Class | Scenario | Input | Expected | Actual | Status |
|---|---|---|---|---|---|---|
| TC-ADM-01 | AdminServiceTest.validLogin | Valid credentials | admin / secret123 | Admin returned | As expected | Pass |
| TC-ADM-02 | AdminServiceTest.invalidUsername | Invalid username | wrong / secret123 | BusinessException | As expected | Pass |
| TC-ADM-03 | AdminServiceTest.invalidPassword | Invalid password | admin / wrong-password | BusinessException | As expected | Pass |
| TC-ADM-04 | AdminServiceTest.emptyFieldsAreRejected (4 cases) | Empty fields | ""/""; admin/""; ""/secret123; " "/secret123 | BusinessException, no DB call | As expected (4/4) | Pass |
| TC-ADM-05 | AdminServiceTest.passwordIsHashed | Password stored hashed | secret123 | hash differs from text, matches() true | As expected | Pass |
| TC-CRS-01 | CourseServiceTest.addValidCourse | Add valid course | cse101, Intro, 3.0, 40 | Saved, code CSE101 | As expected | Pass |
| TC-CRS-02 | CourseServiceTest.emptyCourseNameIsRejected | Empty course name | name "  " | BusinessException, no save | As expected | Pass |
| TC-CRS-03 | CourseServiceTest.emptyCourseCodeIsRejected | Empty course code | code "" | BusinessException, no save | As expected | Pass |
| TC-CRS-04 | CourseServiceTest.duplicateCourseCodeIsRejected | Duplicate course code | existing CSE101 | BusinessException (409) | As expected | Pass |
| TC-CRS-05 | CourseServiceTest.nonPositiveCreditIsRejected (3 cases) | Zero / negative credit | 0, -1, -0.5 | BusinessException | As expected (3/3) | Pass |
| TC-CRS-07 | CourseServiceTest.nonPositiveCapacityIsRejected (3 cases) | Zero / negative capacity | 0, -1, -40 | BusinessException | As expected (3/3) | Pass |
| TC-CRS-09 | CourseServiceTest.updateExistingCourse | Update existing course | id 1, new data | Fields updated | As expected | Pass |
| TC-CRS-10 | CourseServiceTest.updateMissingCourseIsNotFound | Update missing course | id 5 | BusinessException (404) | As expected | Pass |
| TC-CRS-11 | CourseServiceTest.deleteExistingCourse | Delete existing course | id 1 | deleteById(1) called | As expected | Pass |
| TC-CRS-12 | CourseServiceTest.courseWithResultsCannotBeDeleted | Delete course that has results | id 1 | BusinessException (409) | As expected | Pass |
| TC-MK-01..04 | ResultServiceTest.validBoundaryMarksAreSaved (4 cases) | BVA valid marks | 0, 1, 99, 100 | Saved with grade | As expected (4/4) | Pass |
| TC-MK-05..06 | ResultServiceTest.invalidMarksAreRejected (4 cases) | BVA invalid marks | -1, -0.01, 100.01, 101 | BusinessException, no save | As expected (4/4) | Pass |
| TC-RES-07 | ResultServiceTest.missingMarksAreRejected | Missing marks | null | BusinessException | As expected | Pass |
| TC-RES-08 | ResultServiceTest.duplicateResultIsRejected | Duplicate result | same student + course | BusinessException (409) | As expected | Pass |
| TC-RES-09 | ResultServiceTest.unknownStudentIsRejected | Unknown student | studentId 9 | BusinessException (404) | As expected | Pass |
| TC-RES-10 | ResultServiceTest.unknownCourseIsRejected | Unknown course | courseId 7 | BusinessException (404) | As expected | Pass |
| TC-RES-11 | ResultServiceTest.updateMarksRecalculatesGrade | Update marks | 30 -> 85 | Grade A+, point 4.0 | As expected | Pass |
| TC-RES-12 | ResultServiceTest.updateMissingResultIsNotFound | Update missing result | id 5 | BusinessException (404) | As expected | Pass |
| TC-GR-01 | GradeScaleTest.validMarksGiveExpectedGrade (8 cases) | Boundary marks to grade | 0, 1, 39.99, 40, 79.99, 80, 99, 100 | F, F, F, D, A, A+, A+, A+ | As expected (8/8) | Pass |
| TC-GR-02 | GradeScaleTest.invalidMarksAreRejected (4 cases) | Marks outside 0-100 | -1, -0.01, 100.01, 101 | IllegalArgumentException | As expected (4/4) | Pass |
| TC-GR-03 | GradeScaleTest.nanIsRejected | NaN marks | NaN | IllegalArgumentException | As expected | Pass |
| TC-GPA-01 | GpaCalculatorTest.weightedGpaUsesCredits | Weighted GPA | (4.0, 3cr), (3.0, 1cr) | 3.75 | As expected | Pass |
| TC-GPA-02 | GpaCalculatorTest.multipleCoursesDifferentCredits | Different credits | (4,3), (2,1.5), (3,3) | 3.20 | As expected | Pass |
| TC-GPA-03 | GpaCalculatorTest.emptyListGivesZero | Empty list | [] | 0.0 | As expected | Pass |
| TC-GPA-04 | GpaCalculatorTest.zeroTotalCreditsGivesZero | Zero total credits | (4.0, 0cr) | 0.0 | As expected | Pass |
| TC-GPA-05 | GpaCalculatorTest.negativeCreditOrPointIsRejected | Negative credit / point | (4,-1), (-1,3) | IllegalArgumentException | As expected | Pass |
| TC-GPA-06 | GpaCalculatorTest.resultIsRoundedToTwoDecimals | Rounding | (3.25,3), (3.5,2) | 3.35 | As expected | Pass |
| TC-GPA-07 | GpaServiceTest.gpaCountsAllResultsAndCgpaCountsOnlyPassed | GPA vs CGPA with a failed course | points 4.0 and 0.0, 3cr each | GPA 2.0, CGPA 4.0 | As expected | Pass |
| TC-GPA-08 | GpaServiceTest.noResultsGivesZero | Student without results | [] | 0.0 | As expected | Pass |
| TC-GPA-09 | GpaServiceTest.unknownStudentIsNotFound | Unknown student | id 99 | BusinessException (404) | As expected | Pass |

Total: 58 test executions (including parameterized cases), 58 passed, 0 failed.

Manual browser check (done by the developer, 2026-12-01): admin login, course add/edit/delete, result entry, GPA/CGPA page and logout worked as expected.

| TC-CRS-13 | CourseServiceTest.courseWithEnrollmentsCannotBeDeleted | Delete course that has enrolled students (added at merge) | id 1 | BusinessException (409) | As expected (run 2026-12-04) | Pass |

| TC-CSV-01 | GradeScaleCsvTest.gradeAndPointMatchCsv (22 rows from CSV file) | Marks at every grade band edge and just below it (data-driven, @CsvFileSource) | 0, 1, 39.99, 40, ... 79.99, 80, 99, 100 | Grade and point as in the CSV | As expected (run 2026-12-04) | Pass |
| TC-VAL-01 | CourseRequestValidationTest | Valid request (Bean Validation) | CSE101, Intro, 3.0, 40 | No violations | As expected (run 2026-12-04) | Pass |
| TC-VAL-02 | CourseRequestValidationTest | Blank course code | null, "", " ", "   " | Violation on courseCode | As expected (run 2026-12-04) | Pass |
| TC-VAL-03 | CourseRequestValidationTest | Blank course name | null, "", " ", "   " | Violation on courseName | As expected (run 2026-12-04) | Pass |
| TC-VAL-04 | CourseRequestValidationTest | Credit zero / negative | 0, -1, -0.5 | One violation: "Credit must be greater than zero" | As expected (run 2026-12-04) | Pass |
| TC-VAL-05 | CourseRequestValidationTest | Credit missing | null | Violation on credit | As expected (run 2026-12-04) | Pass |
| TC-VAL-06 | CourseRequestValidationTest | Capacity zero / negative | 0, -1, -40 | Violation on capacity | As expected (run 2026-12-04) | Pass |
| TC-VAL-07 | CourseRequestValidationTest | Capacity missing | null | Violation on capacity | As expected (run 2026-12-04) | Pass |
| TC-VAL-08 | CourseRequestValidationTest | Course code length boundary | 30 chars / 31 chars | valid / violation | As expected (run 2026-12-04) | Pass |
| TC-VAL-09 | CourseRequestValidationTest | Course name length boundary | 100 chars / 101 chars | valid / violation | As expected (run 2026-12-04) | Pass |

## Final totals (merged project, IntelliJ > Run All Tests, 2026-12-04)
**127 tests passed, 0 failed** (process finished with exit code 0).
- Admin & Academic module: 100 (the original 58, plus TC-CRS-13, plus 22 CSV rows, plus 19 Bean Validation cases)
- Student module (Member 1): 27 (see docs/student-module/TEST_CASES_STUDENT_MODULE.md)

Techniques used in the Admin module: JUnit 5 assertions, Boundary Value Analysis, Equivalence Class testing, Mockito (@Mock, @InjectMocks, when/thenReturn, verify), @ParameterizedTest (@ValueSource, @CsvSource, @CsvFileSource, @NullAndEmptySource), @BeforeEach, @AfterEach, @BeforeAll, @AfterAll, Bean Validation testing.
