# BVA Analysis for GAME

## Method 1: ```public void resetNopeStack()```
### Step 1-3 Results
| Step | Input                                           | (More info)                          | Output                    |
| ---- | ----------------------------------------------- | ------------------------------------ | ------------------------- |
| 1    | Internal `nopeStack` list                       | Initially contains 0 or more `NOPE`s | Internal list reset       |
| 2    | List data type, size ∈ \[0, ∞)                  | Mutation target: `clear()` call      | Void method, but stateful |
| 3    | Edge cases:<br>size = 0<br>size = 1<br>size = N | Effects not visible unless queried   | Post-state: list size = 0 |

### Step 4:
##### All-combination or each-choice: each-choice
| Test Case ID | System Under Test                       | Expected Output / State   | Implemented? |
|--------------|-----------------------------------------|---------------------------|--------------|
| TC1          | `nopeStack` has one NOPE card           | Cleared → size = 0        | ✅            |





## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
