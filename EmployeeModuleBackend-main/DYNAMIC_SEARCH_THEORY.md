# Dynamic Employee Search - Theoretical Implementation Guide

## 📋 Overview

This document explains the theoretical approach for implementing a dynamic employee search functionality with hierarchical filtering based on State → District → City → Campus → Employee, along with master dropdowns (Employee Type, Department) and a text field (Payroll ID).

---

## 🏗️ Database Hierarchy Structure

### Entity Relationships

```
State (sce_state)
  └── District (sce_district) [has state_id]
        └── City (sce_city) [has district_id]
              └── Campus (sce_cmps) [has city_id]
                    └── Employee (sce_emp) [has cmps_id]
                          ├── Employee Type (sce_emp_type) [master - emp_type_id]
                          └── Department (sce_department) [master - department_id]
```

### Key Points:
- **District** is NOT a dropdown in the UI - it's only used internally for validation
- **State → District → City** relationship is used to filter cities when state is selected
- **City → Campus** relationship is used to filter campuses when city is selected
- **Employee Type** and **Department** are **MASTER** dropdowns (not dependent on any other field)
- **Payroll ID** is a text field that searches in both `temp_payroll_id` and `payroll_id` columns

---

## 🎯 Dropdown Behavior Summary

### City Dropdown:
- **IF State is selected**: Shows ONLY cities in that State (FILTERED)
- **IF State is NOT selected**: Shows ALL cities (MASTER dropdown - can be selected independently)
- **Validation**: Only validates when BOTH State and City are selected

### Campus Dropdown:
- **IF City is selected**: Shows ONLY campuses in that City (FILTERED by City)
- **IF only State is selected (no City)**: Shows ALL campuses in that State (FILTERED by State)
  - Finds all Districts in State → all Cities in those Districts → all Campuses in those Cities
- **IF neither State nor City selected**: Shows ALL campuses (MASTER dropdown - can be selected independently)
- **Validation**: 
  - Validates City → Campus when both City and Campus are selected
  - Validates State → Campus when State + Campus selected (but no City)
  - NO validation when Campus is selected independently (master dropdown)

### Employee Type & Department Dropdowns:
- **Always**: Show ALL active options (MASTER dropdowns)
- **Never filtered** by State, City, or Campus
- **Independent** - can be selected without any other filters

### Payroll ID:
- **Text field** - can be entered independently
- Searches in both `temp_payroll_id` and `payroll_id` columns
- Works with any combination of other filters

---

## 📊 Filter Structure

### Request DTO Structure

```java
SearchEmployeeDTO {
    Integer stateId;        // Optional - from Location section (State dropdown)
    Integer cityId;         // Optional - from Location section (City dropdown)
    Integer campusId;       // Optional - dropdown (filtered by City)
    Integer employeeTypeId; // Optional - master dropdown (not dependent)
    Integer departmentId;   // Optional - master dropdown (not dependent)
    String payrollId;       // Optional - text field
}
```

### UI Structure

```
Location (Sub-heading - not a filter)
  ├── State (Dropdown)
  └── City (Dropdown)
Campus (Dropdown - filtered by City)
Employee Type (Master Dropdown)
Department (Master Dropdown)
Payroll ID (Text Field)
```

---

## 🔄 Flow Logic

### Phase 1: State Selection → City Dropdown Population

**When User Selects State:**

```
Step 1: User selects State (stateId = 5)
  ↓
Step 2: Backend Logic:
  a. Find all Districts where district.state.stateId = 5
     Query: SELECT d FROM District d WHERE d.state.stateId = 5
  b. Get list of districtIds: [10, 11, 12]
  ↓
Step 3: Find all Cities where city.district.districtId IN [10, 11, 12]
     Query: SELECT c FROM City c WHERE c.district.districtId IN (10, 11, 12)
  ↓
Step 4: Return Cities to Frontend
     Response: [
       {cityId: 20, cityName: "Hyderabad"},
       {cityId: 21, cityName: "Warangal"},
       {cityId: 22, cityName: "Karimnagar"}
     ]
  ↓
Step 5: Frontend displays Cities in dropdown
```

**Important Notes:**
- District is NOT shown to the user - it's only used internally
- **IF State is selected**: City dropdown shows ONLY cities in that State (FILTERED)
- **IF State is NOT selected**: City dropdown shows ALL cities (MASTER dropdown)
- If State is changed, City dropdown must be reset and repopulated
- City can be selected independently without State (master dropdown behavior)

---

### Phase 2: City Selection → Campus Dropdown Population

**When User Selects City:**

**Case A: State was already selected**

```
Step 1: User selects City (cityId = 20) after selecting State (stateId = 5)
  ↓
Step 2: Backend Logic:
  a. Validate: City 20 belongs to a District in State 5?
     Query: SELECT c FROM City c 
            WHERE c.cityId = 20 
            AND c.district.state.stateId = 5
  b. If NO: Return error "City does not belong to selected State"
  c. If YES: Continue
  ↓
Step 3: Find all Campuses where campus.city.cityId = 20 AND campus.isActive = 1
     Query: SELECT c FROM Campus c 
            WHERE c.city.cityId = 20 
            AND c.isActive = 1
  ↓
Step 4: Return Campuses to Frontend
     Response: [
       {campusId: 100, campusName: "Hyderabad Main Campus"},
       {campusId: 101, campusName: "Hyderabad Branch Campus"}
     ]
  ↓
Step 5: Frontend displays Campuses in dropdown (FILTERED by City)
```

**Case B: State was NOT selected (City selected independently)**

```
Step 1: User selects City (cityId = 20) WITHOUT selecting State
  ↓
Step 2: Backend Logic:
  a. NO VALIDATION needed - City is a master dropdown
  b. City can be selected independently
  ↓
Step 3: Find all Campuses where campus.city.cityId = 20 AND campus.isActive = 1
     Query: SELECT c FROM Campus c 
            WHERE c.city.cityId = 20 
            AND c.isActive = 1
  ↓
Step 4: Return Campuses to Frontend
     Response: [
       {campusId: 100, campusName: "Hyderabad Main Campus"},
       {campusId: 101, campusName: "Hyderabad Branch Campus"}
     ]
  ↓
Step 5: Frontend displays Campuses in dropdown (FILTERED by City)
```

**Case C: Only State selected (No City selected yet)**

```
Step 1: User selects State (stateId = 5) but does NOT select City
  ↓
Step 2: User wants to see Campus dropdown
  ↓
Step 3: Backend Logic:
  a. Find all Districts in State 5: [10, 11, 12]
  b. Find all Cities in those Districts: [20, 21, 22, 23]
  c. Find all Campuses in those Cities AND campus.isActive = 1
     Query: SELECT c FROM Campus c 
            WHERE c.city.cityId IN (20, 21, 22, 23)
            AND c.isActive = 1
  ↓
Step 4: Return ALL Campuses in State 5 to Frontend
     Response: [
       {campusId: 100, campusName: "Hyderabad Main Campus"},
       {campusId: 101, campusName: "Hyderabad Branch Campus"},
       {campusId: 200, campusName: "Warangal Main Campus"},
       {campusId: 201, campusName: "Karimnagar Main Campus"}
     ]
  ↓
Step 5: Frontend displays ALL Campuses in State (FILTERED by State, not City)
```

**Important Notes:**
- **IF State + City both selected**: Validate City belongs to State, then show campuses in that City
- **IF only City selected (no State)**: No validation needed, show campuses in that City
- **IF only State selected (no City)**: Show ALL campuses in that State
- **IF neither State nor City selected**: Show ALL campuses (master dropdown)
- Campus dropdown is populated based on City (if selected) OR State (if only State selected)
- Only active campuses (isActive = 1) are shown

---

### Phase 3: Campus Selection → Employee Type & Department Dropdowns

**When User Selects Campus:**

```
Step 1: User selects Campus (campusId = 100)
  ↓
Step 2: Backend Logic:
  a. Validate: Campus 100 belongs to City 20?
     Query: SELECT c FROM Campus c 
            WHERE c.campusId = 100 
            AND c.city.cityId = 20
  b. If NO: Return error "Campus does not belong to selected City"
  c. If YES: Continue
  ↓
Step 3: Load Master Dropdowns (not dependent on Campus):
  a. Employee Type: SELECT et FROM EmployeeType et WHERE et.isActive = 1
  b. Department: SELECT d FROM Department d WHERE d.isActive = 1
  ↓
Step 4: Return both dropdowns to Frontend
     Response: {
       employeeTypes: [
         {empTypeId: 1, empType: "Permanent"},
         {empTypeId: 2, empType: "Contract"}
       ],
       departments: [
         {departmentId: 1, departmentName: "IT"},
         {departmentId: 2, departmentName: "HR"}
       ]
     }
  ↓
Step 5: Frontend displays both dropdowns (independent of Campus)
```

**Important Notes:**
- Employee Type and Department are MASTER dropdowns
- They are NOT filtered by Campus, State, or City
- They are only filtered by isActive = 1
- User can select any combination

---

### Phase 4: Search Execution

**When User Clicks Search Button:**

```
Step 1: Collect all selected filters:
  - stateId: 5 (optional)
  - cityId: 20 (optional)
  - campusId: 100 (optional)
  - employeeTypeId: 1 (optional)
  - departmentId: 2 (optional)
  - payrollId: "HYD1111780" (optional)
  ↓
Step 2: Validate ALL hierarchical relationships (if applicable)
  - IF State + City: Validate City belongs to State
  - IF City + Campus: Validate Campus belongs to City
  - IF State + Campus (no City): Validate Campus belongs to State
  - IF EmployeeType: Validate exists and isActive = 1
  - IF Department: Validate exists and isActive = 1
  - IF ANY validation fails: Return error and STOP
  ↓
Step 3: Build Dynamic Query (AND logic for ALL provided filters)
  - ALL filters are combined with AND (not OR)
  - Employee must match ALL selected criteria
  - If ANY filter doesn't match → No results returned
  ↓
Step 4: Execute Query
  ↓
Step 5: Return Results
  - Only employees matching ALL conditions are returned
  - If no employee matches ALL conditions → Empty result set
```

**Critical Rule: AND Logic**
- **ALL selected filters use AND logic** - ALL conditions must be true
- Employee must satisfy **EVERY** selected filter to appear in results
- If State + City + Campus + Employee Type + Department + Payroll ID are all selected:
  - Employee must be in that State AND City AND Campus
  - Employee must have that Employee Type AND Department
  - Employee must have that Payroll ID
  - Employee must be active
  - **ALL conditions must pass** - otherwise, no data returned

---

## 🔍 Search Query Building Logic

### Query Construction Rules

**Rule 1: State Filter**
```
IF stateId is provided:
  a. Find all Districts in State
     districts = DistrictRepository.findByStateStateId(stateId)
  b. Get districtIds: [10, 11, 12]
  c. Find all Cities in those Districts
     cities = CityRepository.findByDistrictDistrictIdIn(districtIds)
  d. Get cityIds: [20, 21, 22]
  e. Add filter: employee.campus_id.city.cityId IN (20, 21, 22)
```

**Rule 2: City Filter**
```
IF cityId is provided:
  a. IF stateId was also provided:
     - Validate: city.district.state.stateId = stateId
     - If NO: Return error "City does not belong to selected State"
     - If YES: Continue (City is valid for this State)
  b. IF stateId was NOT provided:
     - City can be selected independently (City is a master dropdown)
     - No validation needed - City is valid on its own
  c. Add filter: employee.campus_id.city.cityId = cityId
  d. City filter OVERRIDES State filter if both provided
```

**Rule 3: Campus Filter**
```
IF campusId is provided:
  a. IF cityId was also provided:
     - Validate: campus.city.cityId = cityId
     - If NO: Return error "Campus does not belong to selected City"
     - If YES: Continue (Campus is valid for this City)
  b. ELSE IF stateId was provided (but no cityId):
     - Validate: campus.city.district.state.stateId = stateId
     - If NO: Return error "Campus does not belong to selected State"
     - If YES: Continue (Campus is valid for this State)
  c. ELSE (neither cityId nor stateId provided):
     - Campus can be selected independently (Campus is a master dropdown)
     - No validation needed - Campus is valid on its own
  d. Add filter: employee.campus_id.campusId = campusId
```

**Rule 4: Employee Type Filter**
```
IF employeeTypeId is provided:
  a. Validate: EmployeeType exists and isActive = 1
  b. Add filter: employee.employee_type_id.emp_type_id = employeeTypeId
```

**Rule 5: Department Filter**
```
IF departmentId is provided:
  a. Validate: Department exists and isActive = 1
  b. Add filter: employee.department.departmentId = departmentId
```

**Rule 6: Payroll ID Filter**
```
IF payrollId is provided:
  a. Add filter: (employee.tempPayrollId = payrollId OR employee.payRollId = payrollId)
  b. Use LIKE for partial match: 
     (employee.tempPayrollId LIKE '%payrollId%' OR employee.payRollId LIKE '%payrollId%')
```

**Rule 7: Active Employee Filter**
```
ALWAYS add: employee.is_active = 1
(Only show active employees in search results)
```

---

## 📝 Example Scenarios

### Scenario 1: Only State Selected

**Input:**
```json
{
  "stateId": 5,
  "cityId": null,
  "campusId": null,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. Find Districts in State 5: [10, 11, 12]
2. Find Cities in those Districts: [20, 21, 22, 23]
3. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.city.cityId IN (20, 21, 22, 23)
   AND e.is_active = 1
```

**Result:** All active employees in State 5

---

### Scenario 2: State + City Selected

**Input:**
```json
{
  "stateId": 5,
  "cityId": 20,
  "campusId": null,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. Validate: City 20 belongs to State 5?
   - Check: city.district.state.stateId = 5
   - If NO: Return error
   - If YES: Continue
2. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.city.cityId = 20
   AND e.is_active = 1
```

**Result:** All active employees in City 20 (must be in State 5)

---

### Scenario 3: Only City Selected (No State)

**Input:**
```json
{
  "stateId": null,
  "cityId": 20,
  "campusId": null,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. NO VALIDATION needed - City is a master dropdown
2. City can be selected independently without State
3. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.city.cityId = 20
   AND e.is_active = 1
```

**Result:** All active employees in City 20 (regardless of State)

**Important Notes:**
- City can be selected independently (master dropdown behavior)
- No validation error - City is valid on its own
- This is useful when user knows the City but not the State

---

### Scenario 4: State + City + Campus Selected

**Input:**
```json
{
  "stateId": 5,
  "cityId": 20,
  "campusId": 100,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. Validate: City 20 belongs to State 5? ✓
2. Validate: Campus 100 belongs to City 20?
   - Check: campus.city.cityId = 20
   - If NO: Return error "Campus does not belong to selected City"
   - If YES: Continue
3. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.campusId = 100
   AND e.is_active = 1
```

**Result:** All active employees in Campus 100 (must be in City 20, State 5)

---

### Scenario 5: State + Campus (No City)

**Input:**
```json
{
  "stateId": 5,
  "cityId": null,
  "campusId": 100,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. Validate: Campus 100 belongs to State 5?
   - Check: campus.city.district.state.stateId = 5
   - If NO: Return error "Campus does not belong to selected State"
   - If YES: Continue
2. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.campusId = 100
   AND e.is_active = 1
```

**Result:** All active employees in Campus 100 (must be in State 5)

---

### Scenario 6: Only Campus Selected (No State, No City)

**Input:**
```json
{
  "stateId": null,
  "cityId": null,
  "campusId": 100,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": null
}
```

**Backend Logic:**
```
1. NO VALIDATION needed - Campus is a master dropdown
2. Campus can be selected independently without State or City
3. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.campusId = 100
   AND e.is_active = 1
```

**Result:** All active employees in Campus 100 (regardless of State or City)

**Important Notes:**
- Campus can be selected independently (master dropdown behavior)
- No validation error - Campus is valid on its own
- This is useful when user knows the Campus but not the State or City

---

### Scenario 7: All Filters Selected (State + City + Campus + Employee Type + Department + Payroll ID)

**Input:**
```json
{
  "stateId": 5,
  "cityId": 20,
  "campusId": 100,
  "employeeTypeId": 1,
  "departmentId": 2,
  "payrollId": "HYD1111780"
}
```

**Backend Logic:**
```
Step 1: Validate ALL hierarchical relationships
  a. Validate: City 20 belongs to State 5?
     - Check: city.district.state.stateId = 5
     - If NO: Return error "City does not belong to selected State" → STOP
     - If YES: ✓ Continue
  
  b. Validate: Campus 100 belongs to City 20?
     - Check: campus.city.cityId = 20
     - If NO: Return error "Campus does not belong to selected City" → STOP
     - If YES: ✓ Continue
  
  c. Validate: EmployeeType 1 exists and isActive = 1?
     - Check: EmployeeType exists AND isActive = 1
     - If NO: Return error "Employee Type not found or inactive" → STOP
     - If YES: ✓ Continue
  
  d. Validate: Department 2 exists and isActive = 1?
     - Check: Department exists AND isActive = 1
     - If NO: Return error "Department not found or inactive" → STOP
     - If YES: ✓ Continue

Step 2: Build Query with ALL filters (AND logic)
   SELECT e FROM Employee e
   WHERE e.campus_id.city.district.state.stateId = 5        -- State filter
   AND e.campus_id.city.cityId = 20                          -- City filter
   AND e.campus_id.campusId = 100                           -- Campus filter
   AND e.employee_type_id.emp_type_id = 1                   -- Employee Type filter
   AND e.department.departmentId = 2                       -- Department filter
   AND (e.tempPayrollId = 'HYD1111780' OR e.payRollId = 'HYD1111780')  -- Payroll ID filter
   AND e.is_active = 1                                      -- Active filter (always applied)

Step 3: Execute Query
Step 4: Return Results
```

**Result:** 
- **ONLY** employees that match **ALL** the following conditions:
  1. ✅ Campus belongs to City 20 (which belongs to State 5)
  2. ✅ Employee Type = 1
  3. ✅ Department = 2
  4. ✅ Payroll ID = "HYD1111780" (matches either temp_payroll_id OR payroll_id)
  5. ✅ Employee is active (is_active = 1)

**Important Notes:**
- **ALL filters use AND logic** - ALL conditions must be true
- If ANY validation fails → Return error (no data returned)
- If ANY filter doesn't match → No results returned
- Employee must satisfy **ALL** selected criteria to appear in results
- This is the most restrictive search - returns only employees matching every single filter

**Example Cases:**

**Case 1: Employee Found (All Conditions Match)**
```
Employee Details:
- Payroll ID: "HYD1111780" ✓
- Campus: Campus 100 (Hyderabad Main Campus) ✓
- City: City 20 (Hyderabad) ✓
- State: State 5 (Telangana) ✓
- Employee Type: 1 (Permanent) ✓
- Department: 2 (IT) ✓
- is_active: 1 ✓

Result: ✅ Employee found and returned
```

**Case 2: Employee Not Found (Wrong Payroll ID)**
```
Employee Details:
- Payroll ID: "HYD1111799" ✗ (Different from "HYD1111780")
- Campus: Campus 100 ✓
- City: City 20 ✓
- State: State 5 ✓
- Employee Type: 1 ✓
- Department: 2 ✓
- is_active: 1 ✓

Result: ❌ No results (Payroll ID doesn't match)
```

**Case 3: Employee Not Found (Wrong Department)**
```
Employee Details:
- Payroll ID: "HYD1111780" ✓
- Campus: Campus 100 ✓
- City: City 20 ✓
- State: State 5 ✓
- Employee Type: 1 ✓
- Department: 3 (HR) ✗ (Different from Department 2)
- is_active: 1 ✓

Result: ❌ No results (Department doesn't match)
```

**Case 4: Employee Not Found (Wrong Campus)**
```
Employee Details:
- Payroll ID: "HYD1111780" ✓
- Campus: Campus 200 (Different Campus) ✗
- City: City 20 ✓
- State: State 5 ✓
- Employee Type: 1 ✓
- Department: 2 ✓
- is_active: 1 ✓

Result: ❌ No results (Campus doesn't match)
```

**Case 5: Employee Not Found (Inactive)**
```
Employee Details:
- Payroll ID: "HYD1111780" ✓
- Campus: Campus 100 ✓
- City: City 20 ✓
- State: State 5 ✓
- Employee Type: 1 ✓
- Department: 2 ✓
- is_active: 0 ✗ (Inactive)

Result: ❌ No results (Employee is inactive)
```

---

### Scenario 8: Only Payroll ID

**Input:**
```json
{
  "stateId": null,
  "cityId": null,
  "campusId": null,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": "HYD1111780"
}
```

**Backend Logic:**
```
1. Build Query:
   SELECT e FROM Employee e
   WHERE (e.tempPayrollId = 'HYD1111780' OR e.payRollId = 'HYD1111780')
   AND e.is_active = 1
```

**Result:** Employee with matching Payroll ID (if exists and active)

---

### Scenario 9: State + Payroll ID Selected

**Input:**
```json
{
  "stateId": 5,
  "cityId": null,
  "campusId": null,
  "employeeTypeId": null,
  "departmentId": null,
  "payrollId": "HYD1111780"
}
```

**Backend Logic:**
```
1. Find Districts in State 5: [10, 11, 12]
2. Find Cities in those Districts: [20, 21, 22, 23]
3. Get cityIds: [20, 21, 22, 23]
4. Build Query:
   SELECT e FROM Employee e
   WHERE e.campus_id.city.cityId IN (20, 21, 22, 23)
   AND (e.tempPayrollId = 'HYD1111780' OR e.payRollId = 'HYD1111780')
   AND e.is_active = 1
```

**Result:** 
- Employee with Payroll ID "HYD1111780" **ONLY IF** that employee's campus belongs to a city in State 5
- If the employee with that Payroll ID is in a different state, **NO RESULTS** will be returned
- This ensures the search is scoped to the selected state

**Example Cases:**

**Case 1: Employee Found**
```
Employee Details:
- Payroll ID: "HYD1111780"
- Campus: Campus 100 (Hyderabad Main Campus)
- City: City 20 (Hyderabad)
- District: District 10 (Hyderabad District)
- State: State 5 (Telangana)

Result: ✅ Employee found and returned
```

**Case 2: Employee Not Found (Wrong State)**
```
Employee Details:
- Payroll ID: "HYD1111780"
- Campus: Campus 200 (Mumbai Main Campus)
- City: City 50 (Mumbai)
- District: District 30 (Mumbai District)
- State: State 8 (Maharashtra) ← Different State!

Result: ❌ No results (employee is in Maharashtra, but search is for Telangana)
```

**Case 3: Employee Not Found (No Campus)**
```
Employee Details:
- Payroll ID: "HYD1111780"
- Campus: NULL (employee has no campus assigned)

Result: ❌ No results (cannot determine state without campus)
```

**Important Notes:**
- The State filter acts as a **geographic constraint** on the Payroll ID search
- This is useful when you want to find an employee by Payroll ID but only within a specific state
- If the employee's campus is NULL, they won't appear in results (because we can't determine their state)
- The AND logic ensures BOTH conditions must be true: Payroll ID matches AND employee is in the selected state

---

## ✅ Validation Rules Summary

### 1. State → City Validation
```
IF stateId AND cityId both provided:
  → Check: city.district.state.stateId = stateId
  → If NO: Error "City does not belong to selected State"
  → If YES: Continue (validation passed)

IF cityId provided BUT stateId NOT provided:
  → City is valid independently (master dropdown)
  → No validation needed - City can be selected without State
```

### 2. City → Campus Validation
```
IF cityId AND campusId both provided:
  → Check: campus.city.cityId = cityId
  → If NO: Error "Campus does not belong to selected City"
  → If YES: Continue (validation passed)

IF campusId provided BUT cityId NOT provided (and no stateId):
  → Campus is valid independently (master dropdown)
  → No validation needed - Campus can be selected without City or State
```

### 3. State → Campus Validation
```
IF stateId AND campusId both provided (but no cityId):
  → Check: campus.city.district.state.stateId = stateId
  → If NO: Error "Campus does not belong to selected State"
  → If YES: Continue (validation passed)

IF campusId provided BUT stateId NOT provided (and no cityId):
  → Campus is valid independently (master dropdown)
  → No validation needed - Campus can be selected without State or City
```

### 4. Employee Type Validation
```
IF employeeTypeId provided:
  → Check: EmployeeType exists
  → Check: EmployeeType.isActive = 1
  → If NO: Error "Employee Type not found or inactive"
```

### 5. Department Validation
```
IF departmentId provided:
  → Check: Department exists
  → Check: Department.isActive = 1
  → If NO: Error "Department not found or inactive"
```

### 6. Active Employee Filter
```
ALWAYS: employee.is_active = 1
(Only active employees are returned)
```

---

## 🎯 Implementation Steps

### Step 1: Create Search DTO
```java
public class SearchEmployeeDTO {
    private Integer stateId;
    private Integer cityId;
    private Integer campusId;
    private Integer employeeTypeId;
    private Integer departmentId;
    private String payrollId;
}
```

### Step 2: Create Dropdown DTOs
```java
// For City dropdown (filtered by State)
public class CityDropdownDTO {
    private Integer cityId;
    private String cityName;
}

// For Campus dropdown (filtered by City)
public class CampusDropdownDTO {
    private Integer campusId;
    private String campusName;
}

// For Employee Type dropdown (master)
public class EmployeeTypeDropdownDTO {
    private Integer empTypeId;
    private String empType;
}

// For Department dropdown (master)
public class DepartmentDropdownDTO {
    private Integer departmentId;
    private String departmentName;
}
```

### Step 3: Create Repository Methods

**DistrictRepository:**
```java
List<District> findByStateStateId(Integer stateId);
```

**CityRepository:**
```java
List<City> findByDistrictDistrictIdIn(List<Integer> districtIds);
List<City> findByDistrictStateStateId(Integer stateId);
```

**CampusRepository:**
```java
List<Campus> findByCityCityIdAndIsActive(Integer cityId, Integer isActive);
```

**EmployeeRepository:**
```java
// Dynamic query using Specification or @Query
List<Employee> searchEmployees(SearchEmployeeDTO searchDTO);
```

### Step 4: Service Layer Methods

**Method 1: Get Cities (Filtered by State OR All Cities)**
```java
public List<CityDropdownDTO> getCities(Integer stateId) {
    // IF stateId is provided (FILTERED):
    //   1. Find Districts in State
    //   2. Find Cities in those Districts
    //   3. Return filtered CityDropdownDTO list
    // IF stateId is NULL (MASTER):
    //   1. Find ALL Cities
    //   2. Return all CityDropdownDTO list
}
```

**Method 2: Get Campuses (Filtered by City, State, OR All Campuses)**
```java
public List<CampusDropdownDTO> getCampuses(Integer cityId, Integer stateId) {
    // IF cityId is provided (FILTERED by City - City takes priority):
    //   1. Find active Campuses in that City
    //   2. Return filtered CampusDropdownDTO list
    // ELSE IF stateId is provided (FILTERED by State):
    //   1. Find Districts in State
    //   2. Find Cities in those Districts
    //   3. Find all active Campuses in those Cities
    //   4. Return filtered CampusDropdownDTO list
    // ELSE (MASTER):
    //   1. Find ALL active Campuses
    //   2. Return all CampusDropdownDTO list
}
```

**Method 3: Get Master Dropdowns**
```java
public Map<String, List<?>> getMasterDropdowns() {
    // 1. Get all active Employee Types
    // 2. Get all active Departments
    // 3. Return both as Map
}
```

**Method 4: Search Employees**
```java
public List<Employee> searchEmployees(SearchEmployeeDTO searchDTO) {
    // 1. Validate all provided filters
    // 2. Build dynamic query
    // 3. Execute query
    // 4. Return results
}
```

### Step 5: Controller Endpoints

**Endpoint 1: Get Cities (Filtered by State OR All Cities)**
```
GET /api/employee/search/cities?stateId=5  (IF stateId provided - FILTERED)
GET /api/employee/search/cities            (IF stateId NOT provided - ALL cities, MASTER)
Response: List<CityDropdownDTO>
```

**Logic:**
- **IF stateId parameter provided**: Return ONLY cities in that State (FILTERED)
- **IF stateId parameter NOT provided**: Return ALL cities (MASTER dropdown)

**Endpoint 2: Get Campuses (Filtered by City, State, OR All Campuses)**
```
GET /api/employee/search/campuses?cityId=20        (IF cityId provided - FILTERED by City)
GET /api/employee/search/campuses?stateId=5         (IF stateId provided, no cityId - FILTERED by State)
GET /api/employee/search/campuses                   (IF neither provided - ALL campuses, MASTER)
Response: List<CampusDropdownDTO>
```

**Logic:**
- **IF cityId parameter provided**: Return ONLY campuses in that City (FILTERED by City) - City takes priority
- **IF stateId parameter provided (but no cityId)**: Return ALL campuses in that State (FILTERED by State)
  - Finds Districts in State → Cities in those Districts → Campuses in those Cities
- **IF neither cityId nor stateId provided**: Return ALL active campuses (MASTER dropdown)

**Endpoint 3: Get Master Dropdowns**
```
GET /api/employee/search/master-dropdowns
Response: {
  "employeeTypes": List<EmployeeTypeDropdownDTO>,
  "departments": List<DepartmentDropdownDTO>
}
```

**Endpoint 4: Search Employees**
```
POST /api/employee/search
Request: SearchEmployeeDTO
Response: List<EmployeeDTO>
```

---

## 🔧 Query Building Strategy

### Option 1: Using JPA Specification (Recommended)

```java
public Specification<Employee> buildSearchSpecification(SearchEmployeeDTO searchDTO) {
    return Specification.where(
        // State filter
        searchDTO.getStateId() != null ? 
            (root, query, cb) -> {
                // Join to Campus -> City -> District -> State
                Join<Employee, Campus> campusJoin = root.join("campus_id");
                Join<Campus, City> cityJoin = campusJoin.join("city");
                Join<City, District> districtJoin = cityJoin.join("district");
                Join<District, State> stateJoin = districtJoin.join("state");
                return cb.equal(stateJoin.get("stateId"), searchDTO.getStateId());
            } : null
    )
    .and(searchDTO.getCityId() != null ? 
        (root, query, cb) -> {
            Join<Employee, Campus> campusJoin = root.join("campus_id");
            Join<Campus, City> cityJoin = campusJoin.join("city");
            return cb.equal(cityJoin.get("cityId"), searchDTO.getCityId());
        } : null
    )
    .and(searchDTO.getCampusId() != null ? 
        (root, query, cb) -> {
            Join<Employee, Campus> campusJoin = root.join("campus_id");
            return cb.equal(campusJoin.get("campusId"), searchDTO.getCampusId());
        } : null
    )
    .and(searchDTO.getEmployeeTypeId() != null ? 
        (root, query, cb) -> {
            Join<Employee, EmployeeType> empTypeJoin = root.join("employee_type_id");
            return cb.equal(empTypeJoin.get("emp_type_id"), searchDTO.getEmployeeTypeId());
        } : null
    )
    .and(searchDTO.getDepartmentId() != null ? 
        (root, query, cb) -> {
            Join<Employee, Department> deptJoin = root.join("department");
            return cb.equal(deptJoin.get("departmentId"), searchDTO.getDepartmentId());
        } : null
    )
    .and(searchDTO.getPayrollId() != null ? 
        (root, query, cb) -> {
            return cb.or(
                cb.equal(root.get("tempPayrollId"), searchDTO.getPayrollId()),
                cb.equal(root.get("payRollId"), searchDTO.getPayrollId())
            );
        } : null
    )
    .and((root, query, cb) -> cb.equal(root.get("is_active"), 1)); // Always active
}
```

### Option 2: Using Native Query with Dynamic WHERE Clause

```java
@Query(value = """
    SELECT e.* FROM sce_employee.sce_emp e
    LEFT JOIN sce_campus.sce_cmps c ON e.cmps_id = c.cmps_id
    LEFT JOIN sce_locations.sce_city ci ON c.city_id = ci.city_id
    LEFT JOIN sce_locations.sce_district d ON ci.district_id = d.district_id
    LEFT JOIN sce_locations.sce_state s ON d.state_id = s.state_id
    WHERE e.is_active = 1
    AND (:stateId IS NULL OR s.state_id = :stateId)
    AND (:cityId IS NULL OR ci.city_id = :cityId)
    AND (:campusId IS NULL OR c.cmps_id = :campusId)
    AND (:employeeTypeId IS NULL OR e.emp_type_id = :employeeTypeId)
    AND (:departmentId IS NULL OR e.department_id = :departmentId)
    AND (:payrollId IS NULL OR e.temp_payroll_id = :payrollId OR e.payroll_id = :payrollId)
    """, nativeQuery = true)
List<Employee> searchEmployees(
    @Param("stateId") Integer stateId,
    @Param("cityId") Integer cityId,
    @Param("campusId") Integer campusId,
    @Param("employeeTypeId") Integer employeeTypeId,
    @Param("departmentId") Integer departmentId,
    @Param("payrollId") String payrollId
);
```

---

## 📋 Summary

### Key Points:
1. **Location Section**: State and City dropdowns
   - **State selected**: City dropdown is FILTERED (only cities in that state)
   - **State NOT selected**: City dropdown is MASTER (all cities, can be selected independently)
2. **District**: Internal validation only, NOT shown to user
3. **Campus Dropdown**: 
   - **City selected**: Filtered by City (only campuses in that city)
   - **Only State selected (no City)**: Filtered by State (all campuses in that state)
     - Finds Districts in State → Cities in those Districts → Campuses in those Cities
   - **Neither State nor City selected**: MASTER dropdown (all campuses, can be selected independently)
4. **Employee Type & Department**: Master dropdowns (independent, never filtered)
5. **Payroll ID**: Text field (searches both temp_payroll_id and payroll_id)
6. **All Filters**: Optional, combined with **AND logic** (ALL conditions must pass)
   - If State + City + Campus + Employee Type + Department + Payroll ID are all selected:
     - Employee must match **ALL** selected criteria
     - If **ANY** filter doesn't match → **NO results returned**
     - **ALL conditions must pass** - otherwise, no data returned
7. **Active Filter**: Always applied (is_active = 1)
8. **Validation**: 
   - **State → City**: Only validates when BOTH are selected
   - **City → Campus**: Validates when both City and Campus are selected
   - **State → Campus**: Validates when State + Campus selected (but no City)
   - **Independent selections**: No validation needed (master dropdown behavior)

### Flow:
```
State Selected → Get Districts → Get Cities → Show City Dropdown (FILTERED)
OR
No State → Show All Cities → City Dropdown (MASTER)

City Selected → Validate (if State selected) → Get Campuses → Show Campus Dropdown (FILTERED by City)
OR
Only State Selected (no City) → Get Districts → Get Cities → Get Campuses → Show Campus Dropdown (FILTERED by State)
OR
No State, No City → Show All Campuses → Campus Dropdown (MASTER)

Campus Selected → Validate (if City or State selected) → Show Master Dropdowns (Employee Type, Department)
OR
Campus Selected Independently → No Validation → Show Master Dropdowns

Search Clicked → Validate All (only when parent filters selected) → Build Query → Execute → Return Results
```

---

## 🎯 Next Steps

1. Create DTOs (SearchEmployeeDTO, DropdownDTOs)
2. Add Repository methods (findByState, findByCity, etc.)
3. Implement Service methods (validation, query building)
4. Create Controller endpoints
5. Test with various filter combinations
6. Handle edge cases (null values, invalid IDs, etc.)

---

**End of Document**

