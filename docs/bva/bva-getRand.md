# BVA Analysis for Game

## Method 1: ```public Random getRand()```

### Step 1–3 Results

|        | Input                  | (if more to consider for input)          | Output             |
|--------|------------------------|------------------------------------------|--------------------|
| Step 1 | Initialized `Game`     | Includes valid `Deck`, `Player[]`, `rand`| A `Random` object  |
| Step 2 | Object reference       | Output must be a non-null Random object  | Object (class)     |
| Step 3 | Null vs Non-null check | New Random instance validity             | Should return valid Random |

### Step 4:
##### All-combination or each-choice: **Each-Choice**

|              | System under test              | Expected output                          | Implemented? |
|--------------|--------------------------------|------------------------------------------|--------------|
| Test Case 1  | Game created with 1 player     | getRand() returns non-null               | ✅ Yes       |
| Test Case 2  | Game created with empty deck   | getRand() still returns valid Random     | ✅ Yes       |

## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
