# BVA Analysis for GAME

## Method 1: ```private boolean isValidCardIndex(Player p, int idx)
### Step 1-3 Results
| Step | Input                                                                       | (More info)                      | Output                |
| ---- | --------------------------------------------------------------------------- | -------------------------------- | --------------------- |
| 1    | `Player p`, `int idx`                                                       | `p.getHandSize()` may vary       | Boolean (true/false)  |
| 2    | Integer domain for `idx`                                                    | Valid index ∈ \[0, handSize - 1] | true if within bounds |
| 3    | Edge values:<br>idx = -1<br>idx = 0<br>idx = handSize - 1<br>idx = handSize | Covers all limits                | false when invalid    |


### Step 4:
##### each-choice

| Test Case ID | System Under Test (`p.handSize = 1`) | Input `idx` | Expected Output | Implemented? |
|-----------| ------------------------------------ | ----------- | --------------- |--------------|
| TC1       | Player has 1 card                    | 1           | false           |              |




## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
