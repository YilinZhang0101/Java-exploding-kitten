# BVA Analysis for Game

## Method 1: ```public boolean playNope(int playerIndex)```

### Step 1-3 Results

|        | Input1: playerIndex          | Global: initial nopeStack (class)   | Output                                                                     |
|--------|------------------------------|-------------------------------------|----------------------------------------------------------------------------|
| Step 1 | An index for playerIndex     | List of CardType (NOPE stack)       | true if action is noped (odd size), false if not (even size), or Exception |
| Step 2 | Interval [0, numOfPlayers-1] | List size [0, 3] (managed by class) | action canceled (true), not canceled (false), or Exception                 |
| Step 3 | [0, 3]: -1, 0, 3, 4          | [0, 1, 2, 3]: even or odd           | true (odd), false (even), or UnsupportedOperationException                 |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|             | System under test                         | Expected output                                             | Implemented?       |
|-------------|-------------------------------------------|-------------------------------------------------------------|--------------------|
| Test Case 1 | Input1: -1, has NOPE, stack size 0 (even) | UnsupportedOperationException (invalid player index)        | :white_check_mark: |
| Test Case 2 | Input1: 4, has NOPE, stack size 1 (odd)   | UnsupportedOperationException (invalid player index)        | :white_check_mark: |
| Test Case 3 | Input1: 0, no NOPE, stack size 0 (even)   | UnsupportedOperationException (player 0 does not have NOPE) | :white_check_mark: |
| Test Case 4 | Input1: 0, has NOPE, stack size 1 (odd)   | Return false                                                | :white_check_mark: |
| Test Case 5 | Input1: 3, has NOPE, stack size 2 (even)  | Return true                                                 | :white_check_mark: |

## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
